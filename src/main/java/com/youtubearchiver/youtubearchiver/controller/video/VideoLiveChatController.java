package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.database.model.LiveChatView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.ui.LiveChatCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class VideoLiveChatController implements IYoutubeArchiverController
{
    @FXML ListView<LiveChatView> liveChatListView;

    private ObservableList<LiveChatView> liveChatListSource;

    public VideoLiveChatController()
    {
        this.liveChatListSource = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize()
    {
        // Live Chat
        this.liveChatListView.setItems(this.liveChatListSource);
        this.liveChatListView.setCellFactory(data -> new LiveChatCell());
    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(Object model)
    {
        var videoModel = (VideoModel) model;

        this.liveChatListSource.clear();
        this.liveChatListSource.addAll(videoModel.liveChat);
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

    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {

    }
}
