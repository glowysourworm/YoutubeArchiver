package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.event.LogMessageEvent;
import YoutubeArchiverDatabase.logging.LogLevel;
import YoutubeArchiverDatabase.logging.LogMessage;
import YoutubeArchiverDatabase.logging.LogOutputType;
import YoutubeArchiverDatabase.logging.TerminalLogMessage;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.ui.LogListCell;
import com.youtubearchiver.youtubearchiver.ui.LogTerminalCell;
import com.youtubearchiver.youtubearchiver.utility.FXClipboardHelper;
import com.youtubearchiver.youtubearchiver.utility.FXTooltipFactory;
import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class SystemOutputController implements IYoutubeArchiverController
{
    @FXML private TabPane tabPane;
    @FXML private ListView<LogMessage> output;
    @FXML private ListView<TerminalLogMessage> ytdlpOutput;
    @FXML private ToggleButton traceButton;
    @FXML private ToggleButton infoButton;
    @FXML private ToggleButton warningButton;
    @FXML private ToggleButton errorButton;
    @FXML private ToggleButton criticalButton;
    @FXML private ToggleButton systemButton;
    @FXML private ToggleButton databaseButton;
    @FXML private ToggleButton serviceRunnerButton;
    @FXML private Label logLevelLabel;

    // FX Constants
    @FXML ToggleGroup logLevelGroup;

    // FX Collections
    ObservableList<LogMessage> outputItemSource;
    ObservableList<TerminalLogMessage> ytdlpItemSource;

    LogLevel currentLogLevel;

    @IocConstructor
    public SystemOutputController(YoutubeArchiverConfiguration configuration)
    {
        this.outputItemSource = FXCollections.observableArrayList();
        this.ytdlpItemSource = FXCollections.observableArrayList();

        // Output Log: Append text messages from the log
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(message ->
        {
            // Performance..
            if (!configuration.enableTraceLogging && message.Level == LogLevel.Trace)
                return;

            // o(@.^)@  <-- Java Psycho..  When you "send" a delegate to the main thread it is common
            //                             to add data.. like a real function..! Why is there no parameter
            //                             available?
            Platform.runLater(() ->
            {
                // When was message changed?  There could've been some reference data modified.  Obviously,
                // we can handle that here.. But, why is there no parameter? The Java backend would be
                // dealing with threading issues related to the core.
                //
                // I suspect they did not want to deal with context switching for performance reasons. Both
                // MSFT and Java have never restructured their backends after binding was introduced. They
                // have to learn the hardest part of pri-maddona-ing:
                //
                // Giving up control
                //
                // Let's work together and rebuild C++, using a Java-based compiler toolset, reducing the
                // number of language features, ridding the kernel bugs of the past, and completing an
                // actually modular compiler to perform native compiling.
                //
                // GNU Standards! Meetings are daily at 9am sharp! All in attendance are the team!  ^_^
                //
                AppendLogMessage(message);
            });
        });
    }

    @FXML
    protected void initialize()
    {
        this.output.setItems(this.outputItemSource);
        this.ytdlpOutput.setItems(this.ytdlpItemSource);

        this.output.setCellFactory(_ -> new LogListCell());
        this.ytdlpOutput.setCellFactory(_ -> new LogTerminalCell());

        this.output.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        this.ytdlpOutput.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        var outputMenuItem = new MenuItem("Copy Selected Message(s)");
        var ytdlpMenuItem = new MenuItem("Copy Selected Message(s)");
        var outputContextMenu = new ContextMenu(outputMenuItem);
        var ytdlpContextMenu = new ContextMenu(ytdlpMenuItem);

        outputMenuItem.setOnAction(this::CopyOutputMessages);
        ytdlpMenuItem.setOnAction(this::CopyYoutubeDownloaderMessages);

        this.output.setContextMenu(outputContextMenu);
        this.ytdlpOutput.setContextMenu(ytdlpContextMenu);

        // Log Level (listener)

        // NOTE*** These enums could not be loaded in FXML (class not found). After trying to
        //         "open it to javafx", I gave up and just decided to set them here.
        //
        this.traceButton.setUserData(LogLevel.Trace);
        this.infoButton.setUserData(LogLevel.Info);
        this.warningButton.setUserData(LogLevel.Warning);
        this.errorButton.setUserData(LogLevel.Error);
        this.criticalButton.setUserData(LogLevel.Critical);

        this.traceButton.setTooltip(FXTooltipFactory.CreateTooltip("Trace (most detailed)"));
        this.infoButton.setTooltip(FXTooltipFactory.CreateTooltip("Info (normal detail)"));
        this.warningButton.setTooltip(FXTooltipFactory.CreateTooltip("Warning"));
        this.errorButton.setTooltip(FXTooltipFactory.CreateTooltip("Error"));
        this.criticalButton.setTooltip(FXTooltipFactory.CreateTooltip("Critical (contact administrator)"));

        this.systemButton.setTooltip(FXTooltipFactory.CreateTooltip("System Log"));
        this.databaseButton.setTooltip(FXTooltipFactory.CreateTooltip("Database Log"));
        this.serviceRunnerButton.setTooltip(FXTooltipFactory.CreateTooltip("Service Runner Log"));

        this.logLevelLabel.setText(LogLevel.Info.toString());

        this.logLevelGroup.selectedToggleProperty().addListener(this::OnLogLevelChanged);

        // Initialize Log:  There are already log messages on the output
        LoadLog(LogLevel.Info);
    }

    public void ReInitializeData()
    {
    }
    public void Initialize(Object dataModel)
    {

    }
    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
        switch (event)
        {
            // Focus on the yt-dlp output
            //
            case AddUpdateVideo:
            case AddUpdateChannel:
            {
                this.tabPane.getSelectionModel().select(1);
            }
            break;
            case EntityTreeCount:
            {
            }
            break;
            // Focus on the system output
            //
            case AddUpdateBulk:
            {
                this.tabPane.getSelectionModel().select(0);
            }
            break;
            default:
                throw new IllegalArgumentException("Unhandled Service Event Type: " + event.toString());
        }
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {

    }

    private void OnLogLevelChanged(Observable observable)
    {
        if (this.logLevelGroup.getSelectedToggle() == null)
            return;

        // Set Label
        this.logLevelLabel.setText("(" + this.logLevelGroup.getSelectedToggle().getUserData().toString() + ")");

        LoadLog(GetLogLevel());
    }
    private void LoadLog(LogLevel logLevel)
    {
        this.currentLogLevel = logLevel;

        this.ytdlpItemSource.clear();
        this.outputItemSource.clear();

        ApplicationLog
                .Get(this.currentLogLevel,
                     this.systemButton.isSelected(),
                     this.databaseButton.isSelected(),
                     this.serviceRunnerButton.isSelected(), true)
                .forEach(this::AppendLogMessage);

        this.output.scrollTo(this.outputItemSource.size() - 1);
        this.ytdlpOutput.scrollTo(this.ytdlpItemSource.size() - 1);
    }

    private void AppendLogMessage(LogMessage message)
    {
        if (this.currentLogLevel.getValue() > message.Level.getValue() && message.OutputType != LogOutputType.YoutubeDownloader)
            return;

        var isTerminal = message.OutputType == LogOutputType.YoutubeDownloader;

        if (isTerminal)
        {
            this.ytdlpOutput.scrollTo(this.ytdlpOutput.getItems().size() - 1);

            if (message.IsLogInPlace)
            {
                this.ytdlpOutput.getItems().removeLast();
                this.ytdlpOutput.getItems().add((TerminalLogMessage)message);
            }
            else
            {
                if (this.ytdlpOutput.getItems().size() > 100)
                    this.ytdlpOutput.getItems().remove(0, 0);

                this.ytdlpOutput.getItems().add((TerminalLogMessage)message);
            }
        }
        else
        {
            this.output.scrollTo(this.output.getItems().size() - 1);

            if (message.IsLogInPlace)
            {
                this.output.getItems().removeLast();
                this.output.getItems().add(message);
            }
            else
            {
                if (this.output.getItems().size() > 100)
                    this.output.getItems().remove(0, 0);

                this.output.getItems().add(message);
            }
        }
    }

    private LogLevel GetLogLevel()
    {
        // Selected Toggle
        var toggle = this.logLevelGroup.getSelectedToggle();

        return (LogLevel)toggle.getUserData();
    }

    public void OnLogOutputButtonClicked(ActionEvent actionEvent)
    {
        LoadLog(this.currentLogLevel);
    }
    private void CopyYoutubeDownloaderMessages(ActionEvent actionEvent)
    {
        var selectedItems = this.ytdlpOutput.getSelectionModel().getSelectedItems();

        if (selectedItems == null || selectedItems.isEmpty())
            return;

        CopyImpl(selectedItems);
    }
    private void CopyOutputMessages(ActionEvent actionEvent)
    {
        var selectedItems = this.output.getSelectionModel().getSelectedItems();

        if (selectedItems == null || selectedItems.isEmpty())
            return;

        CopyImpl(selectedItems);
    }

    private <T extends LogMessage> void CopyImpl(List<T> logMessages)
    {
        var clipboardContent = logMessages.stream()
                                          .map(LogMessage::FormatForTerminalOutput)
                                          .reduce((seed, next) ->
                                          {
                                              if (seed.isBlank())
                                                  return "";

                                              return seed + "\r\n" + next;
                                          });

        if (clipboardContent.isPresent() && !clipboardContent.get().isBlank())
            FXClipboardHelper.CopyToClipboard(clipboardContent.get());
    }

    public void Dispose()
    {
        this.outputItemSource.clear();
        this.ytdlpItemSource.clear();
    }

}
