package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerLog;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import YoutubeArchiverDatabase.Logging.LogLevel;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Logging.LogOutputType;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.layout.AnchorPane;
import jfx.incubator.scene.control.richtext.CodeArea;

public class SystemOutputController implements IYoutubeArchiverController<Object>
{
    @FXML private AnchorPane layoutRoot;
    @FXML private Tab outputTab;
    @FXML private CodeArea output;
    @FXML private CodeArea ytdlpOutput;
    @FXML private ListView<ServiceRunner> serviceRunnerLV;
    @FXML private ListView<ServiceRunnerLog> serviceRunnerLogLV;
    @FXML private ComboBox<LogOutputType> outputTypeCB;
    @FXML private ComboBox<LogLevel> outputLevelCB;

    public SystemOutputController()
    {
        // Output Log: Append text messages from the log
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(message ->
        {
            if (this.outputTypeCB == null)
                return;

            if (message.OutputType != LogOutputType.YoutubeDownloader &&
                message.OutputType != this.outputTypeCB.getSelectionModel().getSelectedItem())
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

        this.outputLevelCB.getItems().addAll(LogLevel.values());
        this.outputLevelCB.getSelectionModel().select(LogLevel.Info);

        this.outputTypeCB
            .getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            LoadLog(newValue);
        });

        this.outputLevelCB
            .getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            LoadLog(outputTypeCB.getValue());
        });

        this.outputTab.onSelectionChangedProperty().addListener((observable, oldValue, newValue) ->
        {
            LoadLog(outputTypeCB.getValue());
        });

        // Initialize Log:  There are already log messages on the output
        LoadLog(LogOutputType.System);
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    private void LoadLog(LogOutputType outputType)
    {
        var log = SelectLog(outputType);

        log.clear();

        ApplicationLog
                .Get(outputType)
                .GetMessages(this.outputLevelCB.getValue())
                .forEach(this::AppendLogMessage);

        log.moveDocumentEnd();
    }

    private void AppendLogMessage(LogMessage message)
    {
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

    public void Dispose()
    {

    }
}
