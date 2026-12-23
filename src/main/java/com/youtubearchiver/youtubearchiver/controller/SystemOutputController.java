package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerLog;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import YoutubeArchiverDatabase.Logging.LogLevel;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Logging.LogOutputType;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.utility.FXTooltipFactory;
import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import jfx.incubator.scene.control.richtext.CodeArea;

public class SystemOutputController implements IYoutubeArchiverController<Object>
{
    @FXML private AnchorPane layoutRoot;
    @FXML private Tab outputTab;
    @FXML private CodeArea output;
    @FXML private CodeArea ytdlpOutput;
    @FXML private ListView<ServiceRunnerVideo> serviceRunnerLV;
    @FXML private ListView<ServiceRunnerLog> serviceRunnerLogLV;
    @FXML private ComboBox<LogOutputType> outputTypeCB;
    @FXML private ToggleButton traceButton;
    @FXML private ToggleButton infoButton;
    @FXML private ToggleButton warningButton;
    @FXML private ToggleButton errorButton;
    @FXML private ToggleButton criticalButton;
    @FXML private Label logLevelLabel;

    // FX Constants
    @FXML ToggleGroup logLevelGroup;

    LogOutputType currentLogType;
    LogLevel currentLogLevel;

    public SystemOutputController()
    {
        // Output Log: Append text messages from the log
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(message ->
        {
            if (this.outputTypeCB == null)
                return;

            if (message.OutputType != this.currentLogType)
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
        this.outputTypeCB
            .getItems()
            .addAll(LogOutputType.values());

        this.outputTypeCB.getItems().remove(LogOutputType.YoutubeDownloader);
        this.outputTypeCB.getSelectionModel().select(LogOutputType.System);

        // Log Type (listener)
        this.outputTypeCB
            .getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            LoadLog(newValue, GetLogLevel());
        });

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

        this.logLevelLabel.setText(LogLevel.Info.toString());

        this.logLevelGroup.selectedToggleProperty().addListener(this::OnLogLevelChanged);

        this.outputTab.onSelectionChangedProperty().addListener((observable, oldValue, newValue) ->
        {
            LoadLog(outputTypeCB.getValue(), GetLogLevel());
        });

        // Initialize Log:  There are already log messages on the output
        LoadLog(LogOutputType.System, LogLevel.Info);
    }

    private void OnLogLevelChanged(Observable observable)
    {
        if (this.logLevelGroup.getSelectedToggle() == null)
            return;

        // Set Label
        this.logLevelLabel.setText("(" + this.logLevelGroup.getSelectedToggle().getUserData().toString() + ")");

        LoadLog(this.outputTypeCB.getValue(), GetLogLevel());
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    private void LoadLog(LogOutputType outputType, LogLevel logLevel)
    {
        if (this.currentLogType == outputType &&
            this.currentLogLevel == logLevel)
            return;

        this.currentLogType = outputType;
        this.currentLogLevel = logLevel;

        var log = SelectLog(outputType);

        log.clear();

        ApplicationLog
                .Get(outputType)
                .GetMessages(logLevel)
                .forEach(this::AppendLogMessage);

        log.moveDocumentEnd();
    }

    private void AppendLogMessage(LogMessage message)
    {
        if (this.currentLogType != message.OutputType ||
            this.currentLogLevel.getValue() > message.Level.getValue())
            return;

        var log = SelectLog(message.OutputType);

        log.moveDocumentEnd();

        if (message.IsLogInPlace)
        {
            log.selectToLineStart();
            log.delete();
            log.moveDocumentEnd();
        }

        log.appendText(message.FormatForTerminalOutput() + "\r\n");
    }

    private CodeArea SelectLog(LogOutputType outputType)
    {
        return outputType == LogOutputType.YoutubeDownloader ? this.ytdlpOutput : this.output;
    }

    private LogLevel GetLogLevel()
    {
        // Selected Toggle
        var toggle = this.logLevelGroup.getSelectedToggle();

        return (LogLevel)toggle.getUserData();
    }

    public void Dispose()
    {

    }
}
