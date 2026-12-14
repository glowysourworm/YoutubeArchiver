package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogLoadingModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerChannelCompleteEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerVideoCompleteEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.Instant;
import java.util.ArrayList;

public class EntityController implements IYoutubeArchiverController<Object>
{
    // Components: Configuration, UI Services
    private final YoutubeArchiverService youtubeArchiverService;
    private final YoutubeEntityService youtubeEntityService;
    private final DialogService dialogService;
    private final DialogSequenceService dialogSequenceService;

    // UI Elements
    @FXML TreeView<EntityTreeCellData> entityTreeView;
    @FXML TableView<YoutubeArchiverViewBase> entityTableView;
    @FXML TextField searchInputField;
    @FXML TextField searchGhostField;
    @FXML Button searchButton;
    @FXML TitledPane searchOptionsPane;
    @FXML Popup searchAutocomplete;
    @FXML ListView<YoutubeArchiverViewBase> searchAutocompleteList;

    // Data Source(s)
    ObservableList<String> searchSuggestions;
    ObservableList<YoutubeArchiverViewBase> searchAutocompleteListSource;

    // Search Field
    boolean searchKeywordFound;
    String searchKeyword;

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
                            DialogSequenceService dialogSequenceService,
                            YoutubeArchiverService youtubeArchiverService,
                            YoutubeEntityService youtubeEntityService)
    {
        this.dialogService = dialogService;
        this.dialogSequenceService = dialogSequenceService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeEntityService = youtubeEntityService;
        this.currentEntityType = null;

        this.searchSuggestions = FXCollections.observableArrayList();
        this.searchAutocompleteListSource = FXCollections.observableArrayList();

        this.searchSuggestions.addAll("channel", "video", "user", "filter");

        this.searchKeyword = "";
        this.searchKeywordFound = false;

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
        // Create ObservableList<> implementation from ArrayList<> (assuming their bindings are already implemented)
        this.tableViewListSource = FXCollections.observableList(new ArrayList<>());

        // Cell Factory
        this.entityTreeView.setCellFactory(TreeView -> new EntityTreeCell());

        // Entity Table View
        var idColumn = new TableColumn<YoutubeArchiverViewBase, String>("Id");
        var titleColumn = new TableColumn<YoutubeArchiverViewBase, String>("Name");
        var dateCreatedColumn = new TableColumn<YoutubeArchiverViewBase, Instant>("Date Created");
        var dateModifiedColumn = new TableColumn<YoutubeArchiverViewBase, Instant>("Date Modified");
        var dateDeletedColumn = new TableColumn<YoutubeArchiverViewBase, Instant>("Date Deleted");
        var linkColumn = new TableColumn<YoutubeArchiverViewBase, YoutubeArchiverViewBase>("Origin");

        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()
                                                                          .GetId()));
        titleColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()
                                                                             .GetName()));
        dateCreatedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue()
                                                                                            .getDateCreated()));
        dateModifiedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue()
                                                                                             .getDateModified()));
        dateDeletedColumn.setCellValueFactory(data -> new SimpleObjectProperty<Instant>(data.getValue()
                                                                                            .getDateDeleted()));
        linkColumn.setCellValueFactory(data -> new SimpleObjectProperty<YoutubeArchiverViewBase>(data.getValue()));

        idColumn.setCellFactory(column -> new ReadonlyStringTableCell());
        titleColumn.setCellFactory(column -> new ReadonlyStringTableCell());
        dateCreatedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        dateModifiedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        dateDeletedColumn.setCellFactory(column -> new ReadonlyInstantTableCell());
        linkColumn.setCellFactory(column -> new EntityLinkTableCell());

        linkColumn.setId("linkColumn");

        this.entityTableView.getColumns()
                            .addAll(idColumn, titleColumn, dateCreatedColumn, dateModifiedColumn, linkColumn);
        this.entityTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        this.entityTableView.setItems(this.tableViewListSource);

        // Row Events:  Naviate to Entity Tab
        this.entityTableView
            .setRowFactory(data ->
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

        // Search Panel
        InitializeSearchControls();
        InitializeAutocomplete();
        InitializeSearchField();

        // -> Load Entities (initialize)
        InitializeEntityData();
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    public void InitializeSearchControls()
    {
        var icon = new FontIcon();
        icon.setIconCode(FontAwesome.SEARCH);
        icon.setIconSize(18);
        icon.setFill(Color.GRAY);

        var iconOptions = new FontIcon();
        iconOptions.setIconCode(FontAwesome.SEARCH_PLUS);
        iconOptions.setIconSize(18);
        iconOptions.setFill(Color.GRAY);

        this.searchButton.setText("Search");
        this.searchButton.setGraphic(icon);
    }

    public void InitializeAutocomplete()
    {
        this.searchAutocompleteList = new ListView<>();
        this.searchAutocomplete = new Popup();
        this.searchAutocomplete
                .getContent()
                .add(this.searchAutocompleteList);

        this.searchAutocomplete.setAutoHide(true);

        this.searchAutocompleteList.setItems(this.searchAutocompleteListSource);
        this.searchAutocompleteList.setCellFactory(callback -> new YoutubeAutocompleteListCell());
    }

    public void InitializeSearchField()
    {
        // Background field for the ghost hint
        this.searchGhostField.setEditable(false);
        this.searchGhostField.setFocusTraversable(false);
        this.searchGhostField.setStyle("-fx-text-fill: lightgray;");

        // Foreground field where the user actually types
        this.searchInputField.setStyle("-fx-background-color: transparent;");

        // Update ghost hint dynamically as user types
        this.searchInputField.addEventFilter(KeyEvent.KEY_PRESSED, event ->
        {
            // Key Characters:  Apply ghost text for (tab, ...)
            if (this.searchKeywordFound && event.getCode() == KeyCode.TAB)
            {
                this.searchInputField.setText(this.searchKeyword);
                this.searchInputField.positionCaret(this.searchInputField.getText()
                                                                         .length());
                event.consume();
            }
        });
        this.searchInputField
                .setOnKeyTyped(event ->
                               {
                                   // Procedure:
                                   //
                                   // 0) Check for autocomplete (if showing, return)
                                   // 1) Check for current ghost hint word:  filter, user, ...
                                   // 2) Check for key character(s) for autocomplete
                                   //
                                   // Create autocomplete popup or just show ghost characters depending
                                   // on what the user is doing.
                                   //
                                   var newValue = this.searchInputField.getText() + event.getText();

                                   if (newValue.isEmpty())
                                   {
                                       this.searchGhostField.setText("");
                                       return;
                                   }

                                   // Autocomplete (showing)
                                   if (this.searchAutocomplete.isShowing())
                                       return;

                                   // Key Characters:  Apply ghost text for (tab, ...)
//                if (event.getCharacter().equals(":"))
//                {
//                    var bounds = this.searchInputField.localToScreen(this.searchInputField.getBoundsInLocal());
//
//                    this.searchAutocomplete.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_BOTTOM_RIGHT);
//                    this.searchAutocomplete.setAnchorX(bounds.getMinX());
//                    this.searchAutocomplete.setAnchorY(bounds.getMaxY());
//                    this.searchAutocomplete.show(Window.getWindows().getFirst());
//                    return;
//                }

                                   String match = this.searchSuggestions
                                           .stream()
                                           .filter(s -> s.startsWith(newValue.toLowerCase()))
                                           .findFirst()
                                           .orElse("");

                                   // Preserve user's casing for the typed portion
                                   if (!match.isEmpty())
                                   {
                                       this.searchGhostField.setText(newValue + match.substring(newValue.length()));
                                       this.searchKeyword = match;
                                       this.searchKeywordFound = true;
                                   }
                                   else
                                   {
                                       this.searchGhostField.setText("");
                                       this.searchKeywordFound = false;
                                       this.searchKeyword = "";
                                   }
                               });

        // Accept hint when pressing TAB or RIGHT arrow
        this.searchInputField
                .setOnKeyPressed(event ->
                                 {
                                     if ((event.getCode() == KeyCode.TAB ||
                                             event.getCode() == KeyCode.RIGHT) &&
                                             !this.searchGhostField.getText()
                                                                   .isEmpty())
                                     {
                                         this.searchInputField.setText(this.searchGhostField.getText());
                                         this.searchInputField.positionCaret(this.searchInputField.getText()
                                                                                                  .length());
                                         event.consume();
                                     }
                                 });
    }

    public void getMyChannelsClicked(ActionEvent actionEvent)
    {
        // -> Google API (get my subscriptions)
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
            var entities = this.youtubeEntityService.GetEntities(this.currentEntityType);

            this.tableViewListSource.clear();
            this.tableViewListSource.addAll(entities);

            this.searchAutocompleteListSource.clear();
            this.searchAutocompleteListSource.addAll(entities);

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
            EventAggregator.GetEvent(LoadChannelTabEvent.class)
                           .Publish(payload);
        }
        if (entity.getClass() == VideoView.class)
        {
            var payload = this.youtubeArchiverService.GetVideoModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadVideoTabEvent.class)
                           .Publish(payload);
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
