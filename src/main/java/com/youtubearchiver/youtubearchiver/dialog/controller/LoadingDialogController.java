package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogLoadingModel;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class LoadingDialogController extends DialogControllerBase<DialogLoadingModel>
{
    @FXML Label logMessage;

    public LoadingDialogController()
    {
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(payload ->
        {
            Platform.runLater(() -> UpdateStatusMessage(payload.FormatForTerminalOutput()));
        });
    }

    @FXML
    public void initialize()
    {
        super.initialize();
    }

    private void UpdateStatusMessage(String message)
    {
        this.logMessage.setText(message);
    }
}
