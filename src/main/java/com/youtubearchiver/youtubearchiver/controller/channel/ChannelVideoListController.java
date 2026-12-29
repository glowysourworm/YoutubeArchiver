package com.youtubearchiver.youtubearchiver.controller.channel;

import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.event.EventAggregator;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.event.LoadChannelVideoDetailsRequestEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.ChannelSelectedVideoModel;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.ui.VideoListCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class ChannelVideoListController implements IYoutubeArchiverController
{
    @FXML private ListView<VideoView> videoListView;

    ObservableList<VideoView> videoListSource;

    private ChannelModel channelModel;

    public ChannelVideoListController()
    {
        this.videoListSource = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize()
    {
        // Video List View
        this.videoListView.setCellFactory(data -> new VideoListCell());

        // UI Listeners
        this.videoListView
                .getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
        {
            // Event Aggregator:  Publishes to VideoDetailsController via MainUIService
            EventAggregator.GetEvent(LoadChannelVideoDetailsRequestEvent.class)
                           .Publish(new ChannelSelectedVideoModel(newValue, this.channelModel.id));
        });

        this.videoListView.setItems(this.videoListSource);
    }

    private void SetSelectedVideo(VideoView video)
    {

    }

    public void Initialize(Object model)
    {
        this.channelModel = (ChannelModel) model;

        this.videoListSource.clear();
        this.videoListSource.addAll(this.channelModel.videos);
    }
    public void ReInitializeData()
    {

    }
    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {
    }
    public void Dispose()
    {

    }
}
