package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeChannelIdCompleteEvent;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.Service.YoutubeDownloaderService;
import YoutubeArchiverDatabase.Service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Service.YoutubeGoogleService;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.MainUIService;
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
import com.youtubearchiver.youtubearchiver.ui.EntityTreeType;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.MouseButton;

public class EntityController implements IYoutubeArchiverController<Object>
{
    // Components: Configuration, UI Services
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeArchiverService youtubeArchiverService;
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeGoogleService youtubeGoogleService;
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final DialogService dialogService;
    private final DialogSequenceService dialogSequenceService;
    private final MainUIService mainUIService;

    // UI Elements
    @FXML TreeView<EntityTreeCellData> entityTreeView;

    // Event Aggregator
    String videoCompleteToken;
    String channelCompleteToken;

    // Entity Tree
    TreeItem<EntityTreeCellData> rootItem = new TreeItem<>(new EntityTreeCellData("Youtube Archiver", EntityTreeType.Root));
    TreeItem<EntityTreeCellData> channelsItem = new TreeItem<>(new EntityTreeCellData("Channels", EntityTreeType.Channels));
    TreeItem<EntityTreeCellData> channelsOwnedItem = new TreeItem<>(new EntityTreeCellData("My Channels (owned)", EntityTreeType.MyChannels));
    TreeItem<EntityTreeCellData> channelsSubscribedItem = new TreeItem<>(new EntityTreeCellData("My Channels (subscribed)", EntityTreeType.SubscribedChannels));
    TreeItem<EntityTreeCellData> channelGroupsItem = new TreeItem<>(new EntityTreeCellData("Channel Groups", EntityTreeType.ChannelGroups));

    TreeItem<EntityTreeCellData> videoItem = new TreeItem<>(new EntityTreeCellData("Videos", EntityTreeType.Videos));
    TreeItem<EntityTreeCellData> videoOwnedItem = new TreeItem<>(new EntityTreeCellData("My Videos (owned)", EntityTreeType.MyVideos));
    TreeItem<EntityTreeCellData> videoSubscribedItem = new TreeItem<>(new EntityTreeCellData("My Video (subscriptions)", EntityTreeType.SubscribedVideos));

    TreeItem<EntityTreeCellData> usersItem = new TreeItem<>(new EntityTreeCellData("Users", EntityTreeType.Users));
    TreeItem<EntityTreeCellData> usersOwnedItem = new TreeItem<>(new EntityTreeCellData("My Users (My Channels)", EntityTreeType.MyUsers));
    TreeItem<EntityTreeCellData> userGroupsItem = new TreeItem<>(new EntityTreeCellData("User Groups", EntityTreeType.UserGroups));
    TreeItem<EntityTreeCellData> liveChatsItem = new TreeItem<>(new EntityTreeCellData("Live Chats", EntityTreeType.LiveChats));
    TreeItem<EntityTreeCellData> commentsItem = new TreeItem<>(new EntityTreeCellData("Comments", EntityTreeType.Comments));
    TreeItem<EntityTreeCellData> commentHistoryItem = new TreeItem<>(new EntityTreeCellData("Comments (history)", EntityTreeType.CommentsHistory));
    TreeItem<EntityTreeCellData> localCommentsItem = new TreeItem<>(new EntityTreeCellData("Comments (local)", EntityTreeType.CommentsLocal));

    @IocConstructor
    public EntityController(YoutubeArchiverConfiguration configuration,
                            DialogService dialogService,
                            DialogSequenceService dialogSequenceService,
                            YoutubeArchiverService youtubeArchiverService,
                            YoutubeGoogleService youtubeGoogleService,
                            YoutubeEntityService youtubeEntityService,
                            YoutubeDownloaderService youtubeDownloaderService,
                            MainUIService mainUIService)
    {
        this.configuration = configuration;
        this.dialogService = dialogService;
        this.dialogSequenceService = dialogSequenceService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeGoogleService = youtubeGoogleService;
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.mainUIService = mainUIService;

        // Hook
        this.youtubeDownloaderService.AddListener_ChannelIdComplete(this::OnChannelIdComplete);

        // Event Aggregator
        this.videoCompleteToken = EventAggregator.GetEvent(ServiceRunnerVideoCompleteEvent.class)
                                                 .Subscribe(result ->
        {
            Platform.runLater(() -> this.OnServiceRunnerVideoComplete(result));
        });
        this.channelCompleteToken = EventAggregator.GetEvent(ServiceRunnerChannelCompleteEvent.class)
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

        // Channels
        this.rootItem.getChildren().add(this.channelsItem);
        this.channelsItem.getChildren().addAll(this.channelsOwnedItem, this.channelsSubscribedItem);

        // Channel Groups
        this.rootItem.getChildren().add(this.channelGroupsItem);

        // Videos
        this.rootItem.getChildren().add(this.videoItem);
        this.videoItem.getChildren().addAll(this.videoOwnedItem, this.videoSubscribedItem);

        // Users
        this.rootItem.getChildren().add(this.usersItem);
        this.usersItem.getChildren().addAll(this.usersOwnedItem);

        // User Groups
        this.rootItem.getChildren().add(this.userGroupsItem);

        // Live Chats, Comments, Comments (History), Comments (local)
        this.rootItem.getChildren().add(this.liveChatsItem);
        this.rootItem.getChildren().add(this.commentsItem);
        this.rootItem.getChildren().add(this.commentHistoryItem);
        this.rootItem.getChildren().add(this.localCommentsItem);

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

        // TODO:  Make this an async service in YoutubeArchiverService

        var channels = this.youtubeGoogleService.GetMyChannels();

        for (var channel : channels)
        {
            var youtubeChannel = YoutubeEntityMapper.CreateNew(channel.id,
                                                               channel.title,
                                                               channel.description,
                                                               channel.thumbnailURL,
                                                               channel.bannerURL,
                                                               channel.subscribed,
                                                               channel.verified,
                                                               channel.followerCount);

            this.youtubeEntityService.AddUpdateEntity(youtubeChannel);
        }

        // -> Re-Initialize
        InitializeEntityData();
    }

    public void getChannelClicked(ActionEvent actionEvent) throws IllegalStateException
    {
        try
        {
            var dialogResult = this.dialogSequenceService.GetChannelNameDialogSequence();

            // -> Result
            if (dialogResult.result)
            {
                // *** Block UI
                this.mainUIService.DisableUI();

                // We need to fetch the channel ID using the yt-dlp service
                var request = YoutubeDownloaderRequest.ChannelName(YoutubeDownloaderRunType.ChannelId, YoutubeDownloaderBrowserType.Firefox, dialogResult.userData);

                // -> YoutubeChannelIdRunner (sync) (see OnChannelIdComplete)
                this.youtubeDownloaderService.ExecuteRequestAsync(request);
            }
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    public void getVideoClicked(ActionEvent actionEvent) throws Exception
    {
        var dialogResult = this.dialogSequenceService.GetVideoDialogSequence();

        // Confirm Get Video
        if (dialogResult.result)
        {
            // *** Block UI
            this.mainUIService.DisableUI();

            this.dialogService.ShowDialog(new DialogLoadingModel("Executing Service Runner"));
            this.youtubeArchiverService.ExecuteVideoServiceRunner(dialogResult.userData, true);
        }
    }

    // -> Service Runner Channel
    private void OnServiceRunnerChannelComplete(ServiceRunnerResult<ChannelView> result)
    {
        if (this.dialogService.IsShowingDialogAsync())
            this.dialogService.CloseDialog();

        // *** Un-Block UI
        this.mainUIService.EnableUI();

        // -> Re-Initialize
        InitializeEntityData();
    }

    // -> Service Runner Video
    private void OnServiceRunnerVideoComplete(ServiceRunnerResult<VideoView> result)
    {
        if (this.dialogService.IsShowingDialogAsync())
            this.dialogService.CloseDialog();

        // *** Un-Block UI
        this.mainUIService.EnableUI();

        // -> Re-Initialize
        InitializeEntityData();
    }

    private void OnTreeViewSingleClick(TreeItem<EntityTreeCellData> treeItem)
    {
        // Some fidgety clicking will produce a null tree item
        if (treeItem == null)
            return;

        // -> Load Entity List
        EventAggregator.GetEvent(LoadEntityListEvent.class)
                       .Publish(treeItem.getValue().treeType);
    }

    // Runs query for initial data for the entity tree
    private void InitializeEntityData()
    {
        var channelCount = this.youtubeEntityService.GetEntityCount(YoutubeChannel.class);
        var channelOwnedCount = this.youtubeEntityService.GetEntityCountWhere(ChannelView.class, "owned=true");
        var channelSubscribedCount = this.youtubeEntityService.GetEntityCountWhere(ChannelView.class, "subscribed=true");
        var videoCount = this.youtubeEntityService.GetEntityCount(YoutubeVideo.class);
        var videoSubscribedCount = this.youtubeEntityService.GetEntityCountWhere(VideoView.class, "subscribed=true");
        var videoOwnedCount = this.youtubeEntityService.GetEntityCountWhere(VideoView.class,  "owned=true");
        var userCount = this.youtubeEntityService.GetEntityCount(YoutubeUser.class);
        var userGroupCount = this.youtubeEntityService.GetEntityCount(UserGroup.class);
        var liveChatCount = this.youtubeEntityService.GetEntityCount(YoutubeChat.class);
        var commentCount = this.youtubeEntityService.GetEntityCount(YoutubeComment.class);
        var commentHistoricalCount = this.youtubeEntityService.GetEntityCount(YoutubeCommentHistorical.class);
        var commentLocalCount = this.youtubeEntityService.GetEntityCount(LocalComment.class);

        this.channelsItem.getValue().countTotal = channelCount;
        this.channelsOwnedItem.getValue().countTotal = channelOwnedCount;
        this.channelsSubscribedItem.getValue().countTotal = channelSubscribedCount;
        this.videoItem.getValue().countTotal = videoCount;
        this.videoOwnedItem.getValue().countTotal = videoOwnedCount;
        this.videoSubscribedItem.getValue().countTotal = videoSubscribedCount;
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

    // <- YoutubeChannelIdRunner (sync)
    private void OnChannelIdComplete(YoutubeChannelIdCompleteEvent event)
    {
        // Complete:  Get Channel (request)
        //
        if (event.result)
        {
            this.youtubeArchiverService.ExecuteChannelServiceRunner(event.payload, true);
        }
        else
        {
            // *** Un-Block UI
            this.mainUIService.EnableUI();

            ApplicationLog.System().Info("Failed to fetch channel ID - could not continue with channel metadata download").Publish();
        }
    }

    public void Dispose()
    {
        this.youtubeDownloaderService.RemoveListener_ChannelIdComplete(this::OnChannelIdComplete);

        // Event Aggregator
        EventAggregator.GetEvent(ServiceRunnerVideoCompleteEvent.class).UnSubscribe(this.videoCompleteToken);
        EventAggregator.GetEvent(ServiceRunnerChannelCompleteEvent.class).UnSubscribe(this.channelCompleteToken);
    }
}
