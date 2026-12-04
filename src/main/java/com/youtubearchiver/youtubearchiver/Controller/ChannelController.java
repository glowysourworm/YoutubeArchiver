package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Model.YoutubeVideo;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class ChannelController implements IYoutubeArchiverController
{
    @FXML ListView<YoutubeVideo> videoListView;

    ObservableList<YoutubeVideo> videoListSource;

    private YoutubeVideo selectedVideo;

    public ChannelController()
    {

    }

    @FXML
    private void initialize()
    {
        // Data Sources
        this.selectedVideo = null;
        this.videoListSource = FXCollections.observableArrayList();

        // UI Listeners
        this.videoListView
            .getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            this.selectedVideo = newValue;
        });
    }
}
