package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.database.enumTable.EntityGroupTypes;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import YoutubeArchiverDatabase.utility.ApplicationHelpers;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import YoutubeArchiverDatabase.database.model.*;
import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlType;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfirmationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogModelBase;
import com.youtubearchiver.youtubearchiver.dialog.model.DiskUsageDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.EntityGroupDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadEntityListEvent;
import com.youtubearchiver.youtubearchiver.event.LoadEntityTreeCountCompletedEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.EntityTreeCountResult;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeCell;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeCellData;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeContextMenuAction;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeContextMenuProvider;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.MouseButton;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class EntityController implements IYoutubeArchiverController
{
    // Components: Configuration, UI Services
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeArchiverService youtubeArchiverService;
    private final YoutubeArchiverEntityService youtubeEntityService;
    private final DialogService dialogService;
    private final DialogSequenceService dialogSequenceService;

    // Context Menu Provider
    private final EntityTreeContextMenuProvider contextMenuProvider;

    // UI Elements
    @FXML TreeView<EntityTreeCellData> entityTreeView;

    // Entity Tree
    TreeItem<EntityTreeCellData> rootItem;
    TreeItem<EntityTreeCellData> channelsItem;
    TreeItem<EntityTreeCellData> videoItem;
    TreeItem<EntityTreeCellData> usersItem;
    TreeItem<EntityTreeCellData> liveChatsItem;
    TreeItem<EntityTreeCellData> commentsItem;

    // Event Aggregator
    String entityTreeCountToken;

    @IocConstructor
    public EntityController(YoutubeArchiverConfiguration configuration,
                            DialogService dialogService,
                            DialogSequenceService dialogSequenceService,
                            YoutubeArchiverService youtubeArchiverService,
                            YoutubeArchiverEntityService youtubeEntityService)
    {
        this.configuration = configuration;
        this.dialogService = dialogService;
        this.dialogSequenceService = dialogSequenceService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeEntityService = youtubeEntityService;

        // Context Menu Provider
        this.contextMenuProvider = new EntityTreeContextMenuProvider();

        this.rootItem = new TreeItem<>(EntityTreeCellData.From(YoutubeArchiverViewBase.class, EntityGroupTypes.Root));
        this.channelsItem = new TreeItem<>(EntityTreeCellData.From(ChannelView.class, EntityGroupTypes.Channel));
        this.videoItem = new TreeItem<>(EntityTreeCellData.From(VideoView.class, EntityGroupTypes.Video));
        this.usersItem = new TreeItem<>(EntityTreeCellData.From(UserView.class, EntityGroupTypes.User));
        this.liveChatsItem = new TreeItem<>(EntityTreeCellData.From(LiveChatView.class, EntityGroupTypes.LiveChat));
        this.commentsItem = new TreeItem<>(EntityTreeCellData.From(CommentView.class, EntityGroupTypes.Comment));

        this.entityTreeCountToken = EventAggregator.GetEvent(LoadEntityTreeCountCompletedEvent.class)
                                                   .Subscribe(this::OnEntityTreeCountResult);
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

        // Videos
        this.rootItem.getChildren().add(this.videoItem);

        // Users
        this.rootItem.getChildren().add(this.usersItem);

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

    public void Initialize(Object dataModel)
    {

    }

    public void ReInitializeData()
    {
        InitializeEntityData();
    }

    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
        this.entityTreeView.setDisable(true);
        this.entityTreeView.setCursor(Cursor.WAIT);
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {
        this.entityTreeView.setDisable(false);
        this.entityTreeView.setCursor(Cursor.DEFAULT);
    }

    private void OnContextMenuAction(EntityGroupTypes entityGroupType, EntityTreeContextMenuAction action)
    {
        switch (action)
        {
            case DatabaseDiskUsage:
            {
                var model = GetDiskUsageModel(entityGroupType);
                ShowModal(model);
            }
            break;
            case SystemDiskUsage:
            {
                var dataDirectorySize = ApplicationHelpers.GetDirectorySize(Path.of(this.configuration.youtubeDataDirectory));

                var line1 = "Total Data Directory Size:  " + dataDirectorySize;
                var line2 = "Data Directory:  " + this.configuration.youtubeDataDirectory;

                var model = new ConfirmationDialogModel(line1 + "\n" + line2, "System Disk Usage");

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
                AddEntityGroup(ChannelView.class, entityGroupType);
            }
            break;
            case AddCommentGroup:
            {
                AddEntityGroup(CommentView.class, entityGroupType);
            }
            break;
            case AddLiveChatGroup:
            {
                AddEntityGroup(LiveChatView.class, entityGroupType);
            }
            break;
            case AddUserGroup:
            {
                AddEntityGroup(UserView.class, entityGroupType);
            }
            break;
            case AddVideoGroup:
            {
                AddEntityGroup(VideoView.class, entityGroupType);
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
            case UpdateVideos:
            {
                UpdateVideos();
            }
            break;
            default:
                throw new IllegalStateException("Unhandled entity context menu action: " + action);
        }
    }

    private DiskUsageDialogModel GetDiskUsageModel(EntityGroupTypes entityGroupType)
    {
        List<YoutubeArchiverDiskSpace> diskUsages = null;
        var tables = new ArrayList<String>();

        switch (entityGroupType)
        {
            case Root:
            {
                diskUsages = this.youtubeEntityService.GetEntities(YoutubeArchiverDiskSpace.class);
                tables.addAll(diskUsages.stream().map(item -> item.table).toList());
            }
            break;

            case Channel:
                tables.add(YoutubeChannel.class.getSimpleName());

            break;
            case Video:
            {
                tables.add(YoutubeVideo.class.getSimpleName());
                tables.add(YoutubeVideoExtension.class.getSimpleName());
            }
            break;

            case User:
            {
                tables.add(YoutubeUser.class.getSimpleName());
                tables.add(YoutubeUserChannelMap.class.getSimpleName());
            }
            break;

            case LiveChat:
                tables.add(YoutubeChat.class.getSimpleName());
            break;

            case Comment:
                tables.add(YoutubeComment.class.getSimpleName());
            break;

            default:
                throw new IllegalArgumentException("Unhandled entity group type: " + entityGroupType);
        }

        var result = this.youtubeEntityService.GetEntities(YoutubeArchiverDiskSpace.class)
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
        // -> Youtube Archiver Service (Google API) (async)
        this.youtubeArchiverService.GoogleAPI_GetSubscribedChannels();
    }

    private void GetChannel() throws IllegalStateException
    {
        try
        {
            var dialogResult = this.dialogSequenceService.GetChannelDialogSequence();

            // Confirm Get Video
            if (dialogResult.result)
            {
                // -> Youtube Archiver Service (Channel Service Runner) (Event Aggregator reports)
                if (dialogResult.userData.getUrlType() == YoutubeUrlType.ChannelName)
                    this.youtubeArchiverService.AddUpdateChannel(dialogResult.userData.getServiceRunner(), dialogResult.userData.getChannelUrl(), dialogResult.userData.getChannelName());

                else if (dialogResult.userData.getUrlType() == YoutubeUrlType.ChannelId)
                    this.youtubeArchiverService.AddUpdateChannel(dialogResult.userData.getServiceRunner());

                else
                    throw new IllegalStateException("Unhandled channel url type: " + dialogResult.userData.getUrlType());
            }
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Unable to show modal dialog", e).Publish();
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
                var serviceRunner = dialogResult.userData.getServiceRunner();

                // ServiceRunner:  videoId (gets set during the run)
                serviceRunner.videoId = dialogResult.userData.getVideoId();

                // -> Youtube Archiver Service (Update Video) (Event Aggregator Reports)
                this.youtubeArchiverService.AddUpdateVideo(serviceRunner);
            }
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Unable to show modal dialog", e).Publish();
        }
    }
    private void AddEntityGroup(Class<? extends YoutubeArchiverViewBase> entityType,
                                EntityGroupTypes entityGroupType)
    {
        // Procedure:  The entity group will be formed based on the branch of the entity tree. The
        //             list of available types will be anything based on the base entity.
        //
        // The EntityGroupTypes enum matches the name of the enum table EntityGroupType using toString.
        //
        var parentGroupType = this.youtubeEntityService.GetEntityWhere(EntityGroupType.class,
                                                                       SearchFilterModel.FromEquals(EntityGroupType.class,"name", entityGroupType.toString()));

        if (parentGroupType == null)
        {
            ApplicationLog.System().Error("Cannot find entity group type for: " + entityGroupType).Publish();
            return;
        }

        var branchEntities = this.youtubeEntityService.GetEntitiesWhere(EntityGroup.class,
                                                                        SearchFilterModel.FromEquals(EntityGroup.class,  "typeId", parentGroupType.id));

        var title = "Add " + entityGroupType.toString() + " Group";

        ShowModal(new EntityGroupDialogModel(branchEntities, SearchFilterModel.Default(entityType), entityGroupType, title));
    }
    private void UpdateVideos()
    {

    }
    private void UpdateChannels()
    {

    }


    // Send Load Entity List (event)
    private void OnTreeViewSingleClick(TreeItem<EntityTreeCellData> treeItem)
    {
        // Some fidgety clicking will produce a null tree item
        if (treeItem == null)
            return;

        // -> Load Entity List
        EventAggregator.GetEvent(LoadEntityListEvent.class)
                       .Publish(treeItem.getValue().groupType);
    }

    // Runs query for initial data for the entity tree
    private void InitializeEntityData()
    {
        // Reset Total
        this.rootItem.getValue().countTotal = 0;

        // -> Youtube Archiver Service (async) (NOTE*** The models are going to be set off the UI thread)
        this.youtubeArchiverService.GetEntityTreeCountModel(this.channelsItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.videoItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.usersItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.liveChatsItem.getValue());
        this.youtubeArchiverService.GetEntityTreeCountModel(this.commentsItem.getValue());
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
        EventAggregator.GetEvent(LoadEntityTreeCountCompletedEvent.class)
                       .UnSubscribe(this.entityTreeCountToken);
    }
}
