package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeChat;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.ui.LiveChatCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class VideoLiveChatController implements IYoutubeArchiverController<VideoView>
{
    @FXML ListView<YoutubeChat> liveChatListView;

    private ObservableList<YoutubeChat> liveChatListSource;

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
    public void Initialize(DisplayDataModelBase<VideoView> model)
    {
        this.liveChatListSource.clear();
        this.liveChatListSource.addAll(((VideoModel)model).liveChat);
    }

    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {

    }
}
