package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.Service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Service.YoutubeGoogleService;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.MainUIService;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfirmationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogModelBase;
import com.youtubearchiver.youtubearchiver.dialog.model.DiskUsageDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadEntityListEvent;
import com.youtubearchiver.youtubearchiver.event.LoadEntityTreeCountCompletedEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerChannelCompleteEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerVideoCompleteEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.EntityTreeCountResult;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.entity.*;
import com.youtubearchiver.youtubearchiver.utility.FXTaskHelper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.MouseButton;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class EntityController implements IYoutubeArchiverController<Object>
{
    // Components: Configuration, UI Services
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeArchiverService youtubeArchiverService;
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeGoogleService youtubeGoogleService;
    private final DialogService dialogService;
    private final DialogSequenceService dialogSequenceService;
    private final MainUIService mainUIService;

    // Context Menu Provider
    private final EntityTreeContextMenuProvider contextMenuProvider;

    // UI Elements
    @FXML TreeView<EntityTreeCellData> entityTreeView;

    // Event Aggregator
    String videoCompleteToken;
    String channelCompleteToken;
    String treeCountCompleteToken;

    // Entity Tree
    TreeItem<EntityTreeCellData> rootItem;
    TreeItem<EntityTreeCellData> channelsItem;
    TreeItem<EntityTreeCellData> channelsOwnedItem;
    TreeItem<EntityTreeCellData> channelsSubscribedItem;

    TreeItem<EntityTreeCellData> videoItem;
    TreeItem<EntityTreeCellData> videoOwnedItem;
    TreeItem<EntityTreeCellData> videoSubscribedItem;

    TreeItem<EntityTreeCellData> usersItem;
    TreeItem<EntityTreeCellData> usersOwnedItem;
    TreeItem<EntityTreeCellData> liveChatsItem;
    TreeItem<EntityTreeCellData> commentsItem;

    @IocConstructor
    public EntityController(YoutubeArchiverConfiguration configuration,
                            DialogService dialogService,
                            DialogSequenceService dialogSequenceService,
                            YoutubeArchiverService youtubeArchiverService,
                            YoutubeGoogleService youtubeGoogleService,
                            YoutubeEntityService youtubeEntityService,
                            MainUIService mainUIService)
    {
        this.configuration = configuration;
        this.dialogService = dialogService;
        this.dialogSequenceService = dialogSequenceService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeGoogleService = youtubeGoogleService;
        this.youtubeEntityService = youtubeEntityService;
        this.mainUIService = mainUIService;

        // Context Menu Provider
        this.contextMenuProvider = new EntityTreeContextMenuProvider();

        this.rootItem = new TreeItem<>(EntityTreeCellData.From(YoutubeArchiverViewBase.class, EntityTreeType.Root));
        this.channelsItem = new TreeItem<>(EntityTreeCellData.From(ChannelView.class, EntityTreeType.Channels));
        this.channelsOwnedItem = new TreeItem<>(EntityTreeCellData.From(ChannelView.class, EntityTreeType.MyChannels));
        this.channelsSubscribedItem = new TreeItem<>(EntityTreeCellData.From(ChannelView.class, EntityTreeType.SubscribedChannels));

        this.videoItem = new TreeItem<>(EntityTreeCellData.From(VideoView.class, EntityTreeType.Videos));
        this.videoOwnedItem = new TreeItem<>(EntityTreeCellData.From(VideoView.class, EntityTreeType.MyVideos));
        this.videoSubscribedItem = new TreeItem<>(EntityTreeCellData.From(VideoView.class, EntityTreeType.SubscribedVideos));

        this.usersItem = new TreeItem<>(EntityTreeCellData.From(UserView.class, EntityTreeType.Users));
        this.usersOwnedItem = new TreeItem<>(EntityTreeCellData.From(UserView.class, EntityTreeType.MyUsers));
        this.liveChatsItem = new TreeItem<>(EntityTreeCellData.From(LiveChatView.class, EntityTreeType.LiveChats));
        this.commentsItem = new TreeItem<>(EntityTreeCellData.From(CommentView.class, EntityTreeType.Comments));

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

        // -> Notify
        this.treeCountCompleteToken = EventAggregator.GetEvent(LoadEntityTreeCountCompletedEvent.class)
                                                     .Subscribe(result ->
        {
            Platform.runLater(() -> this.OnEntityTreeCountResult(result));
        });
    }

    // UI Initialization
    @FXML
    protected void initialize()
    {
        // Context Menu Provider
        this.contextMenuProvider.AddListener(this::OnContextMenuAction);

        // Cell Factory
        this.entityTreeView.setCellFactory(treeView -> new EntityTreeCell(this.contextMenuProvider));

        // Youtube Archiver: Channels, Videos, ...
        //

        // Channels
        this.rootItem.getChildren().add(this.channelsItem);
        this.channelsItem.getChildren().addAll(this.channelsOwnedItem, this.channelsSubscribedItem);

        // Videos
        this.rootItem.getChildren().add(this.videoItem);
        this.videoItem.getChildren().addAll(this.videoOwnedItem, this.videoSubscribedItem);

        // Users
        this.rootItem.getChildren().add(this.usersItem);
        this.usersItem.getChildren().addAll(this.usersOwnedItem);

        // Live Chats, Comments, Comments (History), Comments (local)
        this.rootItem.getChildren().add(this.liveChatsItem);
        this.rootItem.getChildren().add(this.commentsItem);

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

    private void OnContextMenuAction(EntityTreeType entityTreeType, EntityTreeContextMenuAction action)
    {
        switch (action)
        {
            case DatabaseDiskUsage:
            {
                var model = GetDiskUsageModel(entityTreeType);
                ShowModal(model);
            }
            break;
            case SystemDiskUsage:
            {
                var dataDirectorySize = ApplicationHelpers.GetDirectorySize(Path.of(this.configuration.youtubeDataDirectory));

                var line1 = "Total Data Directory Size:  " + dataDirectorySize;
                var line2 = "Data Directory:  " + this.configuration.youtubeDataDirectory;

                var model = new ConfirmationDialogModel(line1 + "\n" + line2, "System Disk Usage", "This represents the majority of this application's footprint on disk.");

                ShowModal(model);
            }
            break;
            case AddChannel:
            {
                GetChannel();
            }
            break;
            case AddSubscribedChannels:
            {
                GetSubscribedChannels();
            }
            break;
            case AddChannelGroup:
            {
                AddChannelGroup();
            }
            break;
            case UpdateChannels:
            {
                UpdateChannels();
            }
            break;
            case AddVideo:
            {
                GetVideo();
            }
            break;
            case AddVideoGroup:
            {
                AddVideoGroup();
            }
            break;
            case UpdateVideos:
            {
                UpdateVideos();
            }
            break;
            default:
                throw new IllegalStateException("Unhandled entity context menu action: " + action);
        }
    }

    private DiskUsageDialogModel GetDiskUsageModel(EntityTreeType entityTreeType)
    {
        List<YoutubeArchiverDiskSpace> diskUsages = null;
        var tables = new ArrayList<String>();

        switch (entityTreeType)
        {
            case Root:
            {
                diskUsages = this.youtubeEntityService.GetEntities(YoutubeArchiverDiskSpace.class).stream().toList();
                tables.addAll(diskUsages.stream().map(item -> item.table).toList());
            }
            break;

            case Channels:
            case MyChannels:
            case SubscribedChannels:
                tables.add(YoutubeChannel.class.getSimpleName());

            break;
            case Videos:
            case MyVideos:
            case SubscribedVideos:
            {
                tables.add(YoutubeVideo.class.getSimpleName());
                tables.add(YoutubeVideoExtension.class.getSimpleName());
            }
            break;

            case Users:
            case MyUsers:
            {
                tables.add(YoutubeUser.class.getSimpleName());
                tables.add(YoutubeUserChannelMap.class.getSimpleName());
            }
            break;

            case LiveChats:
                tables.add(YoutubeChat.class.getSimpleName());
            break;

            case Comments:
                tables.add(YoutubeComment.class.getSimpleName());
            break;

            default:
                throw new IllegalArgumentException("Unhandled entity tree type: " + entityTreeType);
        }

        var result = this.youtubeEntityService
                         .GetEntities(YoutubeArchiverDiskSpace.class)
                         .stream()
                         .filter(item -> tables.contains(item.table))
                         .mapToDouble(item -> item.totalMB != null ? item.totalMB : 0.0)
                         .sum();

        return new DiskUsageDialogModel("Youtube Archiver Disk Usage", result, tables.toArray(new String[0]));
    }

    private void ShowModal(DialogModelBase model)
    {
        try
        {
            this.dialogService.ShowModalDialog(model);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error showing modal dialog:  " + e.getMessage(), e);
        }
    }

    private void GetSubscribedChannels()
    {
        // TODO:  Make this an async service in YoutubeArchiverService

        this.mainUIService.DisableUI();

        FXTaskHelper.RunAsync(this::Success,
                              this::Error,
                              this.youtubeGoogleService::GetMyChannels,
                              this::ApplyGoogleChannels);
    }

    private void Success()
    {
        // -> Re-Initialize
        InitializeEntityData();

        this.mainUIService.EnableUI();
    }
    private void Error(Throwable e)
    {
        this.mainUIService.EnableUI();
    }

    private void ApplyGoogleChannels(List<ChannelView> channels)
    {
        for (var channel : channels)
        {
            var youtubeChannel = YoutubeEntityMapper.CreateNew(channel.id,
                                                               channel.title,
                                                               channel.description,
                                                               channel.thumbnailURL,
                                                               channel.bannerURL,
                                                               channel.subscribed,
                                                               channel.verified,
                                                               channel.owned,
                                                               channel.followerCount);

            this.youtubeEntityService.AddUpdateEntity(youtubeChannel);
        }
    }


    private void GetChannel() throws IllegalStateException
    {
        try
        {
            var dialogResult = this.dialogSequenceService.GetChannelNameDialogSequence();

            // -> Result
            if (dialogResult.result)
            {
                // -> Youtube Archiver Service (Channel Service Runner) (Event Aggregator reports)
                this.youtubeArchiverService.AddUpdateChannel_Name(dialogResult.userData);
            }
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    private void GetVideo()
    {
        try
        {
            var dialogResult = this.dialogSequenceService.GetVideoDialogSequence();

            // Confirm Get Video
            if (dialogResult.result)
            {
                // -> Youtube Archiver Service (Update Video) (Event Aggregator Reports)
                this.youtubeArchiverService.AddUpdateVideo(dialogResult.userData);
            }
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }
    private void AddVideoGroup()
    {

    }
    private void AddChannelGroup()
    {

    }
    private void UpdateVideos()
    {

    }
    private void UpdateChannels()
    {

    }

    // -> Service Runner Channel
    private void OnServiceRunnerChannelComplete(ServiceRunnerResult<ChannelView> result)
    {
        // -> Re-Initialize
        InitializeEntityData();
    }

    // -> Service Runner Video
    private void OnServiceRunnerVideoComplete(ServiceRunnerResult<VideoView> result)
    {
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
        // Reset Total
        this.rootItem.getValue().countTotal = 0;

        // -> Youtube Archiver Service (async) (NOTE*** The models are going to be set off the UI thread)
        this.youtubeArchiverService.GetEntityTreeCountModel(this.channelsItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.channelsOwnedItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.channelsSubscribedItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.videoItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.videoOwnedItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.videoSubscribedItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.usersItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.usersOwnedItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.liveChatsItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.commentsItem.getValue());

        // JavaFX Refresh:  TODO: Unsure what their model is for "refreshing" since there were not many
        //                  TODO: methods on Scene, or Stage for refreshing...
        this.entityTreeView.refresh();
    }

    // <- Youtube Archiver Service (via EventAggregator)
    private void OnEntityTreeCountResult(EntityTreeCountResult result)
    {
        var treeItem = FindRecurse(this.rootItem, result.userData);

        if (treeItem != null)
        {
            treeItem.getValue().countTotal = result.model.countTotal;
            treeItem.getValue().countUnread = result.model.countUnread;
            treeItem.getValue().countImportant = result.model.countImportant;
            treeItem.getValue().countSuspicious = result.model.countSuspicious;
            treeItem.getValue().countMalicious = result.model.countMalicious;
        }

        // Root Totals
        //this.rootItem.getValue().countTotal += result.userData.countTotal;

        this.entityTreeView.refresh();
    }

    private TreeItem<EntityTreeCellData> FindRecurse(TreeItem<EntityTreeCellData> treeItem, EntityTreeCellData item)
    {
        if (treeItem.getValue() == item)
            return treeItem;

        for (var child : treeItem.getChildren())
        {
            var result = FindRecurse(child, item);

            if (result != null)
                return result;
        }

        return null;
    }

    public void Dispose()
    {
        // Event Aggregator
        EventAggregator.GetEvent(ServiceRunnerVideoCompleteEvent.class).UnSubscribe(this.videoCompleteToken);
        EventAggregator.GetEvent(ServiceRunnerChannelCompleteEvent.class).UnSubscribe(this.channelCompleteToken);
        EventAggregator.GetEvent(LoadEntityTreeCountCompletedEvent.class).UnSubscribe(this.treeCountCompleteToken);
    }
}
