package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.YoutubeUrlParser;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.DataModel.YoutubeDownloaderRequest;
import com.youtubearchiver.youtubearchiver.Dialog.Model.TextFieldDialogModel;
import com.youtubearchiver.youtubearchiver.Dialog.Service.DialogService;
import com.youtubearchiver.youtubearchiver.Event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.Event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.Service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.Service.YoutubeDownloaderService;
import com.youtubearchiver.youtubearchiver.UI.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;

import java.time.Instant;
import java.util.ArrayList;

public class EntityController implements IYoutubeArchiverController
{
    // Components: Configuration, UI Services
    private final YoutubeArchiverService youtubeArchiverService;
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final DialogService dialogService;

    // UI Elements
    @FXML protected TreeView<EntityTreeCellData> entityTreeView;
    @FXML protected TableView<YoutubeArchiverViewBase> entityTableView;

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

    // Data Sources (NOTE:  These had to be specific classes; and not the abstract parent class!)
    protected ObservableList<YoutubeArchiverViewBase> tableViewListSource;

    @IocConstructor
    public EntityController(DialogService dialogService,
                            YoutubeArchiverService youtubeArchiverService,
                            YoutubeDownloaderService youtubeDownloaderService)
    {
        this.dialogService = dialogService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.currentEntityType = null;
    }

    // UI Initialization
    @FXML
    protected void initialize()
    {
        // Create ObservableList<> implementation from ArrayList<> (assuming their bindings are already implemented)
        this.tableViewListSource = FXCollections.observableList(new ArrayList<>());

        // Cell Factory
        this.entityTreeView.setCellFactory(TreeView -> new EntityTreeCell());

        // Entity Table View
        var idColumn = new TableColumn<YoutubeArchiverViewBase, String>("Id");
        var titleColumn = new TableColumn<YoutubeArchiverViewBase, String>("Name");
        var dateCreatedColumn = new TableColumn<YoutubeArchiverViewBase, Instant>("Date Created");
        var dateModifiedColumn  =  new TableColumn<YoutubeArchiverViewBase, Instant>("Date Modified");
        var dateDeletedColumn = new TableColumn<YoutubeArchiverViewBase, Instant>("Date Deleted");
        var linkColumn = new TableColumn<YoutubeArchiverViewBase, YoutubeArchiverViewBase>("Origin");

        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().GetId()));
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().GetName()));
        dateCreatedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue().getDateCreated()));
        dateModifiedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue().getDateModified()));
        dateDeletedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue().getDateDeleted()));
        linkColumn.setCellValueFactory(data -> new SimpleObjectProperty<YoutubeArchiverViewBase>(data.getValue()));

        idColumn.setCellFactory(column -> new ReadonlyStringTableCell());
        titleColumn.setCellFactory(column -> new ReadonlyStringTableCell());
        dateCreatedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        dateModifiedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        dateDeletedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        linkColumn.setCellFactory(column -> new EntityLinkTableCell());

        linkColumn.setId("linkColumn");

        this.entityTableView.getColumns().addAll(idColumn, titleColumn, dateCreatedColumn, dateModifiedColumn, linkColumn);
        this.entityTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        this.entityTableView.setItems(this.tableViewListSource);

        // Row Events:  Naviate to Entity Tab
        this.entityTableView.setRowFactory(data ->
        {
            var row = new TableRow<YoutubeArchiverViewBase>();

            row.setOnMouseClicked(event ->
            {
                // Double Click
                if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2)
                    CreateEntityTab(row.getItem());
            });

            return row;
        });

        // Youtube Archiver: Channels, Videos, ...
        //
        this.rootItem.getChildren().add(this.channelsItem);
        this.rootItem.getChildren().add(this.videosItem);
        this.rootItem.getChildren().add(this.usersItem);
        this.rootItem.getChildren().add(this.userGroupsItem);
        this.rootItem.getChildren().add(this.liveChatsItem);
        this.rootItem.getChildren().add(this.commentsItem);
        this.rootItem.getChildren().add(this.commentHistoryItem);
        this.rootItem.getChildren().add(this.localCommentsItem);

        // UI Settings
        this.rootItem.setExpanded(true);

        // Tree View UI Interaction
        this.entityTreeView.setOnMouseClicked(event ->
        {
            // Single Click:  Open Entity List (sets current entity type)
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1)
                OnTreeViewSingleClick(this.entityTreeView.getSelectionModel().getSelectedItem());
        });

        this.entityTreeView.setRoot(this.rootItem);

        // Event Aggregator
        EventAggregator.GetEvent(DatabaseChangedEvent.class).Subscribe(payload ->
        {
            // Reset Entity Counts
            Platform.runLater(this::InitializeEntityData);
        });

        // -> Load Entities (initialize)
        InitializeEntityData();
    }

    public void Initialize(Object dataModel)
    {

    }

    public void getMyChannelsClicked(ActionEvent actionEvent)
    {
        // -> Google API (get my subscriptions)
    }

    public void getChannelClicked(ActionEvent actionEvent) throws IllegalStateException
    {
        try
        {
            // Model
            var model = new TextFieldDialogModel("text-field-dialog-view.fxml",
                                                 "",
                                                 "Channel URL",
                                                 "Add Youtube Channel",
                                                 "Copy the channel URL from the Youtube channel you wish to import here");

            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // -> Result
            if (model.getConfirm())
            {
                // -> yt-dlp (get channel video list)
                var request = new YoutubeDownloaderRequest();
                request.runType = YoutubeDownloaderRunType.ChannelVideoList;
                request.channelUrl = model.GetText();

                // -> Async Request -> YoutubeArchiverService (see EventAggregator)
                this.youtubeDownloaderService.ExecuteRequestAsync(request);
            }
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    public void getVideoClicked(ActionEvent actionEvent)
    {
        try
        {
            // Model
            var model = new TextFieldDialogModel("text-field-dialog-view.fxml",
                                                 "",
                                                 "Video URL",
                                                 "Add Youtube Video",
                                                 "Copy the video URL from the Youtube video you wish to import here");

            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // Youtube Url Parser
            var parser = new YoutubeUrlParser();

            // -> Result
            if (model.getConfirm() && parser.ParseVideoId(model.GetText()))
            {
                // -> yt-dlp (get channel video list)
                var request = new YoutubeDownloaderRequest();
                request.runType = YoutubeDownloaderRunType.VideoMetadata;
                request.videoId = parser.GetResult();

                // -> Async Request -> YoutubeArchiverService (see EventAggregator)
                this.youtubeDownloaderService.ExecuteRequestAsync(request);
            }
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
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
            var entities = this.youtubeArchiverService.GetEntities(this.currentEntityType);

            this.tableViewListSource.clear();
            this.tableViewListSource.addAll(entities.values());

            // Auto-Resize
            // FXTableViewHelpers.AutoResizeColumns(this.entityTableView);
        }
    }

    private void CreateEntityTab(YoutubeArchiverEntityBase entity)
    {
        if (entity.getClass() == ChannelView.class)
        {
            var payload = this.youtubeArchiverService.GetChannelModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadChannelTabEvent.class).Publish(payload);
        }
        if (entity.getClass() == VideoView.class)
        {
            var payload = this.youtubeArchiverService.GetVideoModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadVideoTabEvent.class).Publish(payload);
        }
    }

    // Runs query for initial data for the entity tree
    private void InitializeEntityData()
    {
        var channelCount = this.youtubeArchiverService.GetEntityCount(YoutubeChannel.class);
        var videoCount = this.youtubeArchiverService.GetEntityCount(YoutubeVideo.class);
        var userCount = this.youtubeArchiverService.GetEntityCount(YoutubeUser.class);
        var userGroupCount = this.youtubeArchiverService.GetEntityCount(UserGroup.class);
        var liveChatCount = this.youtubeArchiverService.GetEntityCount(YoutubeChat.class);
        var commentCount = this.youtubeArchiverService.GetEntityCount(YoutubeComment.class);
        var commentHistoricalCount = this.youtubeArchiverService.GetEntityCount(YoutubeCommentHistorical.class);
        var commentLocalCount = this.youtubeArchiverService.GetEntityCount(LocalComment.class);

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
}
