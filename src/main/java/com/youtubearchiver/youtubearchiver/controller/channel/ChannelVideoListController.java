package com.youtubearchiver.youtubearchiver.controller.channel;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.ui.VideoListCell;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class ChannelVideoListController implements IYoutubeArchiverController<ChannelView>
{
    @FXML private ListView<VideoView> videoListView;

    ObservableList<VideoView> videoListSource;

    private ChannelModel channelModel;

    public ChannelVideoListController()
    {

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
            Platform.runLater(() -> this.SetSelectedVideo(newValue));
        });

        this.videoListView.setItems(this.videoListSource);
    }

    private void SetSelectedVideo(VideoView video)
    {

    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(DisplayDataModelBase<ChannelView> model)
    {
        this.channelModel = (ChannelModel) model;

        this.videoListSource.clear();
        this.videoListSource.addAll(this.channelModel.videos);
    }
    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {

    }
}
