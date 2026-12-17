package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.Service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Service.YoutubeGoogleService;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogLoadingModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadEntityListEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerChannelCompleteEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerVideoCompleteEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.EntityTreeCell;
import com.youtubearchiver.youtubearchiver.ui.EntityTreeCellData;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.MouseButton;

public class EntityController implements IYoutubeArchiverController<Object>
{
    // Components: Configuration, UI Services
    private final YoutubeArchiverService youtubeArchiverService;
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeGoogleService youtubeGoogleService;
    private final DialogService dialogService;
    private final DialogSequenceService dialogSequenceService;

    // UI Elements
    @FXML TreeView<EntityTreeCellData> entityTreeView;

    // Entity Tree
    TreeItem<EntityTreeCellData> rootItem = new TreeItem<>(new EntityTreeCellData("Youtube Archiver"));
    TreeItem<EntityTreeCellData> channelsItem = new TreeItem<>(new EntityTreeCellData("Channels"));
    TreeItem<EntityTreeCellData> videosItem = new TreeItem<>(new EntityTreeCellData("Videos"));
    TreeItem<EntityTreeCellData> usersItem = new TreeItem<>(new EntityTreeCellData("Users"));
    TreeItem<EntityTreeCellData> userGroupsItem = new TreeItem<>(new EntityTreeCellData("User Groups"));
    TreeItem<EntityTreeCellData> liveChatsItem = new TreeItem<>(new EntityTreeCellData("Live Chats"));
    TreeItem<EntityTreeCellData> commentsItem = new TreeItem<>(new EntityTreeCellData("Comments"));
    TreeItem<EntityTreeCellData> commentHistoryItem = new TreeItem<>(new EntityTreeCellData("Comments (history)"));
    TreeItem<EntityTreeCellData> localCommentsItem = new TreeItem<>(new EntityTreeCellData("Comments (local)"));

    // Entity List
    Class<? extends YoutubeArchiverViewBase> currentEntityType;

    @IocConstructor
    public EntityController(DialogService dialogService,
                            DialogSequenceService dialogSequenceService,
                            YoutubeArchiverService youtubeArchiverService,
                            YoutubeGoogleService youtubeGoogleService,
                            YoutubeEntityService youtubeEntityService)
    {
        this.dialogService = dialogService;
        this.dialogSequenceService = dialogSequenceService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeGoogleService = youtubeGoogleService;
        this.youtubeEntityService = youtubeEntityService;
        this.currentEntityType = null;

        // Event Aggregator
        EventAggregator.GetEvent(ServiceRunnerVideoCompleteEvent.class)
                       .Subscribe(result ->
        {
            Platform.runLater(() -> this.OnServiceRunnerVideoComplete(result));
        });
        EventAggregator.GetEvent(ServiceRunnerChannelCompleteEvent.class)
                       .Subscribe(result ->
        {
            Platform.runLater(() -> this.OnServiceRunnerChannelComplete(result));
        });
    }

    // UI Initialization
    @FXML
    protected void initialize()
    {
        // Cell Factory
        this.entityTreeView.setCellFactory(TreeView -> new EntityTreeCell());

        // Youtube Archiver: Channels, Videos, ...
        //
        this.rootItem.getChildren()
                     .add(this.channelsItem);
        this.rootItem.getChildren()
                     .add(this.videosItem);
        this.rootItem.getChildren()
                     .add(this.usersItem);
        this.rootItem.getChildren()
                     .add(this.userGroupsItem);
        this.rootItem.getChildren()
                     .add(this.liveChatsItem);
        this.rootItem.getChildren()
                     .add(this.commentsItem);
        this.rootItem.getChildren()
                     .add(this.commentHistoryItem);
        this.rootItem.getChildren()
                     .add(this.localCommentsItem);

        // UI Settings
        this.rootItem.setExpanded(true);

        // Tree View UI Interaction
        this.entityTreeView
            .setOnMouseClicked(event ->
        {
            // Single Click:  Open Entity List (sets current entity type)
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1)
                OnTreeViewSingleClick(this.entityTreeView.getSelectionModel()
                                                         .getSelectedItem());
        });

        this.entityTreeView.setRoot(this.rootItem);

        // -> Load Entities (initialize)
        InitializeEntityData();
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    public void getMyChannelsClicked(ActionEvent actionEvent)
    {
        // Google API (check configuration)
        if (!this.youtubeGoogleService.IsInitialized())
        {
            this.dialogService.ShowAlert("Youtube Google API not configured. Please check configuration and that you have a valid API key from Google. (See help for details)");
            return;
        }

        var channels = this.youtubeGoogleService.GetMyChannels();

        for (var channel : channels)
        {
            var youtubeChannel = YoutubeEntityMapper.CreateNew(channel.getId(),
                                                               channel.getTitle(),
                                                               channel.getDescription(),
                                                               channel.getThumbnailURL(),
                                                               channel.getBannerURL(),
                                                               channel.getSubscribed(),
                                                               channel.getVerified(),
                                                               channel.getFollowerCount());

            this.youtubeEntityService.AddUpdateEntity(youtubeChannel);
        }

        // -> Re-Initialize
        InitializeEntityData();
    }

    public void getChannelClicked(ActionEvent actionEvent) throws IllegalStateException
    {
//        try
//        {
//            // Model
//            var model = new TextFieldDialogModel("text-field-dialog-view.fxml",
//                                                 "",
//                                                 "Channel URL",
//                                                 "Add Youtube Channel",
//                                                 "Copy the channel URL from the Youtube channel you wish to import here");
//
//            // Show Modal
//            this.dialogService.ShowModalDialog(model);
//
//            // -> Result
//            if (model.getConfirm())
//            {
//                // -> yt-dlp (get channel video list)
//                var request = new YoutubeDownloaderRequest();
//                request.runType = YoutubeDownloaderRunType.ChannelVideoList;
//                request.channelUrl = model.GetText();
//
//                // -> Async Request -> YoutubeArchiverService (see EventAggregator)
//                this.youtubeDownloaderService.ExecuteRequestAsync(request);
//            }
//        }
//        catch (Exception e)
//        {
//            throw new IllegalStateException("Unable to show modal dialog", e);
//        }
    }

    public void getVideoClicked(ActionEvent actionEvent) throws Exception
    {
        var dialogResult = this.dialogSequenceService.GetVideoDialogSequence();

        // Confirm Get Video
        if (dialogResult.result)
        {
            this.dialogService.ShowDialog(new DialogLoadingModel("Executing Service Runner"));
            this.youtubeArchiverService.ExecuteVideoServiceRunner(dialogResult.userData, true);
        }
    }

    // -> Service Runner Channel
    private void OnServiceRunnerChannelComplete(ServiceRunnerResult<ChannelView> result)
    {
        if (this.dialogService.IsShowingDialogAsync())
            this.dialogService.CloseDialog();

        // -> Re-Initialize
        InitializeEntityData();
    }

    // -> Service Runner Video
    private void OnServiceRunnerVideoComplete(ServiceRunnerResult<VideoView> result)
    {
        if (this.dialogService.IsShowingDialogAsync())
            this.dialogService.CloseDialog();

        // -> Re-Initialize
        InitializeEntityData();
    }

    private void OnTreeViewSingleClick(TreeItem<EntityTreeCellData> treeItem)
    {
        // Reset
        this.currentEntityType = null;

        // Channels
        if (treeItem == this.channelsItem)
            this.currentEntityType = ChannelView.class;

            // Videos
        else if (treeItem == this.videosItem)
            this.currentEntityType = VideoView.class;

            // Users
        else if (treeItem == this.usersItem)
            this.currentEntityType = UserView.class;

            // User Groups
        else if (treeItem == this.userGroupsItem)
            this.currentEntityType = UserGroupView.class;

        else if (treeItem == this.liveChatsItem)
            this.currentEntityType = LiveChatView.class;

            // Comments
        else if (treeItem == this.commentsItem)
            this.currentEntityType = CommentView.class;

            // Local Comments
        else if (treeItem == this.localCommentsItem)
            this.currentEntityType = LocalCommentView.class;

            // Historical Comments
        else if (treeItem == this.commentHistoryItem)
            this.currentEntityType = CommentHistoricalView.class;

        if (this.currentEntityType != null)
        {
            // -> Load Entity List
            EventAggregator.GetEvent(LoadEntityListEvent.class)
                           .Publish(this.currentEntityType);
        }
    }

    // Runs query for initial data for the entity tree
    private void InitializeEntityData()
    {
        var channelCount = this.youtubeEntityService.GetEntityCount(YoutubeChannel.class);
        var videoCount = this.youtubeEntityService.GetEntityCount(YoutubeVideo.class);
        var userCount = this.youtubeEntityService.GetEntityCount(YoutubeUser.class);
        var userGroupCount = this.youtubeEntityService.GetEntityCount(UserGroup.class);
        var liveChatCount = this.youtubeEntityService.GetEntityCount(YoutubeChat.class);
        var commentCount = this.youtubeEntityService.GetEntityCount(YoutubeComment.class);
        var commentHistoricalCount = this.youtubeEntityService.GetEntityCount(YoutubeCommentHistorical.class);
        var commentLocalCount = this.youtubeEntityService.GetEntityCount(LocalComment.class);

        this.channelsItem.getValue().countTotal = channelCount;
        this.videosItem.getValue().countTotal = videoCount;
        this.usersItem.getValue().countTotal = userCount;
        this.userGroupsItem.getValue().countTotal = userGroupCount;
        this.liveChatsItem.getValue().countTotal = liveChatCount;
        this.commentsItem.getValue().countTotal = commentCount;
        this.commentHistoryItem.getValue().countTotal = commentHistoricalCount;
        this.localCommentsItem.getValue().countTotal = commentLocalCount;

        // Total
        this.rootItem.getValue().countTotal = channelCount +
                videoCount +
                userCount +
                userGroupCount +
                liveChatCount +
                commentCount +
                commentHistoricalCount +
                commentLocalCount;

        // JavaFX Refresh:  TODO: Unsure what their model is for "refreshing" since there were not many
        //                  TODO: methods on Scene, or Stage for refreshing...
        this.entityTreeView.refresh();
    }

    public void Dispose()
    {

    }
}
