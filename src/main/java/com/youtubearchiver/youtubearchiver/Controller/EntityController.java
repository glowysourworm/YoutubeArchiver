package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Service.YoutubeArchiverDatabaseConnection;
import YoutubeArchiverDatabase.Service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.UtilityModel.YoutubeDownloader.YoutubeDownloaderMetadata;
import YoutubeArchiverDatabase.Utility.UtilityModel.YoutubeDownloader.YoutubeDownloaderRunType;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.DataModel.YoutubeDownloaderRequest;
import com.youtubearchiver.youtubearchiver.DataModel.YoutubeDownloaderResponse;
import com.youtubearchiver.youtubearchiver.Dialog.Model.GetChannelDialogModel;
import com.youtubearchiver.youtubearchiver.Dialog.Service.DialogService;
import com.youtubearchiver.youtubearchiver.Event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.Event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.Event.YoutubeChannelVideoListCompleteEvent;
import com.youtubearchiver.youtubearchiver.Event.YoutubeVideoMetadataCompleteEvent;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.Model.ChannelModel;
import com.youtubearchiver.youtubearchiver.Model.VideoModel;
import com.youtubearchiver.youtubearchiver.Service.YoutubeDownloaderService;
import com.youtubearchiver.youtubearchiver.UI.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.stage.Stage;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class EntityController implements IYoutubeArchiverController
{
    // Configuration, UI Services
    private Configuration configuration;
    private MainViewService mainViewService;

    // UI Elements
    @FXML protected TreeView<EntityTreeCellData> entityTreeView;
    @FXML private TableView<YoutubeArchiverTrackedEntity> entityTableView;

    // Entity Tree
    TreeItem<EntityTreeCellData> rootItem = new TreeItem<>(new EntityTreeCellData("Youtube Archiver"));
    TreeItem<EntityTreeCellData> channelsItem = new TreeItem<>(new EntityTreeCellData("Channels"));
    TreeItem<EntityTreeCellData> videosItem = new TreeItem<>(new EntityTreeCellData("Videos"));
    TreeItem<EntityTreeCellData> usersItem = new TreeItem<>(new EntityTreeCellData("Users"));
    TreeItem<EntityTreeCellData> userGroupsItem = new TreeItem<>(new EntityTreeCellData("User Groups"));
    TreeItem<EntityTreeCellData> commentsItem = new TreeItem<>(new EntityTreeCellData("Comments"));
    TreeItem<EntityTreeCellData> commentHistoryItem = new TreeItem<>(new EntityTreeCellData("Comments (history)"));
    TreeItem<EntityTreeCellData> localCommentsItem = new TreeItem<>(new EntityTreeCellData("Comments (local)"));

    // Entity List
    Class<? extends YoutubeArchiverTrackedEntity> currentEntityType;

    // Data Sources (NOTE:  These had to be specific classes; and not the abstract parent class!)
    protected ObservableList<YoutubeArchiverTrackedEntity> tableViewListSource;

    // Services
    protected YoutubeDownloaderService youtubeDownloaderService;
    protected DialogService dialogService;

    public EntityController()
    {
        this.configuration = null;
        this.currentEntityType = null;

        // Services:  We're going to perform some basic yt-dlp requests
        //
        // Event Subscriptions:  YoutubeChannelVideoListCompleteEvent, YoutubeVideoMetadataCompleteEvent

        EventAggregator.GetEvent(YoutubeChannelVideoListCompleteEvent.class)
                       .Subscribe((response) ->
                       {
                           // Main Thread
                           Platform.runLater(() -> OnYoutubeChannelListDownloadComplete(response));
                       });

        EventAggregator.GetEvent(YoutubeVideoMetadataCompleteEvent.class)
                       .Subscribe(response ->
                       {
                           // Main Thread
                           Platform.runLater(() -> OnYoutubeVideoMetadataComplete(response));
                       });
    }

    /// Initializes the component with the application configuration
    ///
    /// @param configuration Application configuration
    @Override
    public void Initialize(Configuration configuration)
    {
        this.configuration = configuration;

        // Services
        this.youtubeDownloaderService = new YoutubeDownloaderService();
        this.dialogService = new DialogService();

        // -> Initialize
        this.youtubeDownloaderService.Initialize(configuration);
        this.dialogService.Initialize(configuration);
    }

    /// Returns true if the component has already been initialized
    ///
    /// @return true / false indicating initialization
    @Override
    public boolean IsInitialized()
    {
        return this.configuration != null;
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
        var idColumn = new TableColumn<YoutubeArchiverTrackedEntity, String>("Id");
        var titleColumn = new TableColumn<YoutubeArchiverTrackedEntity, String>("Name");
        var dateCreatedColumn = new TableColumn<YoutubeArchiverTrackedEntity, Instant>("Date Created");
        var dateModifiedColumn  =  new TableColumn<YoutubeArchiverTrackedEntity, Instant>("Date Modified");
        var deletedColumn = new TableColumn<YoutubeArchiverTrackedEntity, Boolean>("Deleted");
        var deletedOnlineColumn = new  TableColumn<YoutubeArchiverTrackedEntity, Boolean>("Deleted Online");
        var linkColumn = new TableColumn<YoutubeArchiverTrackedEntity, YoutubeArchiverTrackedEntity>("Origin");

        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().GetName()));
        dateCreatedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue().getDateCreated()));
        dateModifiedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue().getDateModified()));
        deletedColumn.setCellValueFactory(data -> new SimpleBooleanProperty(data.getValue().getDeleted()));
        deletedOnlineColumn.setCellValueFactory(data -> new SimpleBooleanProperty(data.getValue().getDeletedOnline()));
        linkColumn.setCellValueFactory(data -> new SimpleObjectProperty<YoutubeArchiverTrackedEntity>(data.getValue()));

        idColumn.setCellFactory(column -> new ReadonlyStringTableCell());
        titleColumn.setCellFactory(column -> new ReadonlyStringTableCell());
        dateCreatedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        dateModifiedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        deletedColumn.setCellFactory(column -> new ReadonlyBooleanTableCell(item -> true));
        deletedOnlineColumn.setCellFactory(column -> new ReadonlyBooleanTableCell(item -> !item.isLocal()));
        linkColumn.setCellFactory(column -> new EntityLinkTableCell());

        deletedColumn.setId("deletedColumn");
        deletedOnlineColumn.setId("deletedOnlineColumn");
        linkColumn.setId("linkColumn");

        this.entityTableView.getColumns().addAll(idColumn, titleColumn, deletedColumn, deletedOnlineColumn, dateCreatedColumn, dateModifiedColumn, linkColumn);
        this.entityTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        this.entityTableView.setItems(this.tableViewListSource);

        // Row Events:  Naviate to Entity Tab
        this.entityTableView.setRowFactory(data ->
        {
            var row = new TableRow<YoutubeArchiverTrackedEntity>();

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
        this.rootItem.getChildren().add(this.commentsItem);
        this.rootItem.getChildren().add(this.commentHistoryItem);
        this.rootItem.getChildren().add(this.localCommentsItem);

        // Tree View UI Interaction
        this.entityTreeView.setOnMouseClicked(event ->
        {
            // Single Click:  Open Entity List (sets current entity type)
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1)
                OnTreeViewSingleClick(this.entityTreeView.getSelectionModel().getSelectedItem());
        });

        this.entityTreeView.setRoot(this.rootItem);

        // -> Load Entities (initialize)
        InitializeEntityData();
    }

    /// Returns model object for this controller. This would be the root object needed by the
    /// view. (TODO: Think of a way to handle templates for the model)
    ///
    /// @return The object (root) of the view's model
    @Override
    public Object GetModel()
    {
        return null;
    }

    /// Sets primary stage from the main application
    ///
    /// @param primaryStage Primary stage - owner of dialog windows
    @Override
    public void SetUI(Stage primaryStage, MainViewService mainViewService)
    {
        this.mainViewService = mainViewService;
        this.dialogService.SetUI(primaryStage, mainViewService);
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
            var model = new GetChannelDialogModel();

            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // -> Result
            if (model.getConfirm())
            {
                var channelId = model.getChannelUrl();

                // -> yt-dlp (get channel video list)
                var request = new YoutubeDownloaderRequest();
                request.runType = YoutubeDownloaderRunType.ChannelVideoList;
                request.channelId = channelId;

                // -> Async Request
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
            this.currentEntityType = YoutubeChannel.class;

        // Videos
        else if (treeItem == this.videosItem)
            this.currentEntityType = YoutubeVideo.class;

        // Users
        else if (treeItem == this.usersItem)
            this.currentEntityType = YoutubeUser.class;

        // User Groups
        else if (treeItem == this.userGroupsItem)
            this.currentEntityType = UserGroup.class;

        // Comments
        else if (treeItem == this.commentsItem)
            this.currentEntityType = YoutubeComment.class;

        // Local Comments
        else if (treeItem == this.localCommentsItem)
            this.currentEntityType = LocalComment.class;

        if (this.currentEntityType != null)
        {
            try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
            {
                var entities = connection.GetEntities(this.currentEntityType);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);

                // Auto-Resize
                // FXTableViewHelpers.AutoResizeColumns(this.entityTableView);
            }
            catch (Exception e)
            {
                ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
            }
        }
    }

    private void CreateEntityTab(YoutubeArchiverTrackedEntity entity)
    {
        try
        {
            if (entity.getClass() == YoutubeChannel.class)
            {
                var view = this.mainViewService.LoadChannelView();
                var label = String.format("Channel (%1s)", entity.GetName());

                var payload = new ChannelModel(view, (YoutubeChannel)entity, label, new ArrayList<YoutubeVideo>());

                // -> Publish
                EventAggregator.GetEvent(LoadChannelTabEvent.class).Publish(payload);
            }
            if (entity.getClass() == YoutubeVideo.class)
            {
                var view = this.mainViewService.LoadVideoView();
                var label = String.format("Video (%1s)", entity.GetName());

                var payload = new VideoModel(view, (YoutubeVideo)entity, label, new ArrayList<YoutubeComment>());

                // -> Publish
                EventAggregator.GetEvent(LoadVideoTabEvent.class).Publish(payload);
            }
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error load FXML view", e));
        }
    }

    // Runs query for initial data for the entity tree
    private void InitializeEntityData()
    {
        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var channels = connection.GetEntities(YoutubeChannel.class);
            var videos = connection.GetEntities(YoutubeVideo.class);
            var users = connection.GetEntities(YoutubeUser.class);
            var userGroups = connection.GetEntities(UserGroup.class);
            var comments = connection.GetEntities(YoutubeComment.class);
            var commentsHistorical =  connection.GetEntities(YoutubeCommentHistorical.class);
            var commentsLocal = connection.GetEntities(LocalComment.class);

            this.channelsItem.getValue().countTotal = channels.size();
            this.videosItem.getValue().countTotal = videos.size();
            this.usersItem.getValue().countTotal = users.size();
            this.userGroupsItem.getValue().countTotal = userGroups.size();
            this.commentsItem.getValue().countTotal = comments.size();
            this.commentHistoryItem.getValue().countTotal = commentsHistorical.size();
            this.localCommentsItem.getValue().countTotal = commentsLocal.size();

            // Total
            this.rootItem.getValue().countTotal = channels.size() +
                                                  videos.size() +
                                                  users.size() +
                                                  userGroups.size() +
                                                  comments.size() +
                                                  commentsHistorical.size() +
                                                  commentsLocal.size();
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading entity data from database:  " + e.getMessage(), e));
        }
    }

    // Youtube Channel Video List -> (Add/Update YoutubeChannel, get video metadata)
    private void OnYoutubeChannelListDownloadComplete(YoutubeDownloaderResponse<List<String>> response)
    {
        // Request Failed
        if (!response.result)
            return;

        for (var videoId : response.payload)
        {
            var request = new YoutubeDownloaderRequest();
            request.videoId = videoId;
            request.runType = YoutubeDownloaderRunType.VideoMetadata;

            // -> Async Request (Video Metadata)
            this.youtubeDownloaderService.ExecuteRequestAsync(request);
        }
    }

    // Youtube Video Metadata -> (Add/Update YoutubeChannel) (Add/Update YoutubeVideo)
    private void OnYoutubeVideoMetadataComplete(YoutubeDownloaderResponse<YoutubeDownloaderMetadata> response)
    {
        // Request Failed
        if (!response.result)
            return;

        try(var connection = new YoutubeArchiverDatabaseConnection(this.configuration))
        {
            var youtubeChannel = connection.GetEntity(YoutubeChannel.class, response.payload.channelId);
            var youtubeVideo = connection.GetEntity(YoutubeVideo.class, response.payload.id);
            var youtubeVideoExt = connection.GetEntity(YoutubeVideoExtension.class, response.payload.id);

            // YoutubeChannel: Add (only)
            if (youtubeChannel == null)
            {
                youtubeChannel = YoutubeEntityMapper.Map(response.payload);
                connection.AddUpdateHashedEntity(youtubeChannel);
            }

            // YoutubeVideo (hashed) <- YoutubeVideoExtension (non-hashed)

            // YoutubeVideo: Add / Update
            if (youtubeVideo == null)
            {
                youtubeVideo = YoutubeEntityMapper.Map(youtubeChannel, response.payload);

                connection.AddUpdateHashedEntity(youtubeVideo);
            }

            // YoutubeVideoExtension: Add / Update
            if (youtubeVideoExt == null)
            {
                // NOTE:  Have to requery "transient" instance of the YoutubeVideo
                youtubeVideo = connection.GetEntity(YoutubeVideo.class, response.payload.id);
                youtubeVideoExt = YoutubeEntityMapper.Map(youtubeVideo, response.payload,"",false, false);

                connection.AddUpdate(youtubeVideoExt);
            }
        }
        catch ( Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error updating Youtube Archiver Database:  " + e.getMessage(), e));
        }
    }
}
