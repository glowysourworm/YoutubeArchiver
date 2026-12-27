package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.SearchFilterInputDeserializer;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import YoutubeArchiverDatabase.Utility.YoutubeUrlFormatter;
import com.youtubearchiver.youtubearchiver.dialog.model.AddLocalCommentDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogModelBase;
import com.youtubearchiver.youtubearchiver.dialog.model.GroupDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.*;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.PagerModel;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.IconButton;
import com.youtubearchiver.youtubearchiver.ui.SearchTextField;
import com.youtubearchiver.youtubearchiver.ui.StyledTableRow;
import com.youtubearchiver.youtubearchiver.ui.TableCellFactory;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityContextMenuAction;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityContextMenuProvider;
import com.youtubearchiver.youtubearchiver.ui.entity.EntitySearchEvent;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeType;
import com.youtubearchiver.youtubearchiver.ui.filter.IntegerFilter;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EntityListController implements IYoutubeArchiverController
{
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeArchiverService youtubeArchiverService;
    private final DialogService dialogService;
    private final HostServices hostServices;

    // UI Elements
    @FXML AnchorPane layoutRoot;
    @FXML TableView<YoutubeArchiverViewBase> entityTableView;
    @FXML Label searchLabel;
    @FXML SearchTextField searchField;
    @FXML Button searchButton;
    @FXML Button searchOptionsButton;
    @FXML Label searchStatusLabel;
    @FXML IconButton backMoreButton;
    @FXML IconButton backButton;
    @FXML IconButton forwardMoreButton;
    @FXML IconButton forwardButton;
    @FXML TextField currentPageText;

    // Pager Text Filter
    IntegerFilter textFilter;

    // Event Aggregator
    String loadEntityListToken;
    String serviceRunnerVideoToken;
    String serviceRunnerChannelToken;

    // Data Source(s)
    ObservableList<YoutubeArchiverViewBase> tableViewListSource;

    private EntityContextMenuProvider contextMenuProvider;
    private ContextMenu entityContextMenu;
    private EntityTreeType currentType;
    private String currentEntityShortName;
    private Class<? extends YoutubeArchiverViewBase> currentEntityType;
    private final PagerModel pagerModel;

    @IocConstructor
    public EntityListController(YoutubeArchiverService youtubeArchiverService,
                                YoutubeEntityService youtubeEntityService,
                                DialogService dialogService,
                                HostServices hostServices)
    {
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeArchiverService = youtubeArchiverService;
        this.dialogService = dialogService;
        this.hostServices = hostServices;

        this.pagerModel = new PagerModel(50);
        this.contextMenuProvider = new EntityContextMenuProvider();

        // Event Aggregator:  LoadEntityListEvent
        this.loadEntityListToken = EventAggregator.GetEvent(LoadEntityListEvent.class)
                                                  .Subscribe((treeType) ->
        {
            Platform.runLater(() -> { Load(treeType, false); });
        });
    }

    @FXML
    private void initialize()
    {
        // Search Filter
        this.layoutRoot.addEventHandler(EntitySearchEvent.TextEntered, this::OnSearchTextChanged);

        // Create ObservableList<> implementation from ArrayList<> (assuming their bindings are already implemented)
        this.tableViewListSource = FXCollections.observableList(new ArrayList<>());

        // Entity Table View
        this.entityTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_NEXT_COLUMN);
        this.entityTableView.setItems(this.tableViewListSource);

        // Row Events:  Naviate to Entity Tab, Entity Actions:  (Delete, Comment)
        this.entityTableView
            .setRowFactory(data ->
                           {
                               var row = new StyledTableRow();

                               row.setOnMouseClicked(event ->
                                                     {
                                                         // Double Click
                                                         if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2)
                                                             CreateEntityWindow(row.getItem());
                                                     });

                               return row;
                           });

        // Multiple Select
        this.entityTableView.getSelectionModel()
                            .setSelectionMode(SelectionMode.MULTIPLE);

        // Context Menu:  Needs at least one row to trigger
        this.entityContextMenu = new ContextMenu();
        this.entityContextMenu.getItems()
                              .add(new SeparatorMenuItem());
        this.entityTableView.setContextMenu(this.entityContextMenu);
        this.entityTableView.getContextMenu()
                            .setOnShowing(event ->
        {
              // Single / Multiple ?
              var singleSelection = (long) this.entityTableView.getSelectionModel()
                                                               .getSelectedItems()
                                                               .size() == 1;
              // Rebuild Menu
              this.entityContextMenu.getItems()
                                    .clear();

              // Create Context Menu Items (dynamically)
              this.contextMenuProvider.CreateContextMenu(this.entityContextMenu,
                                                         this.currentEntityType,
                                                         singleSelection);
        });

        // Context Menu Listener
        this.contextMenuProvider.AddListener(this::OnContextMenuAction);

        // Pager
        this.backButton.setOnMouseClicked(this::OnBackButtonClicked);
        this.backMoreButton.setOnMouseClicked(this::OnBackMoreButtonClicked);
        this.forwardButton.setOnMouseClicked(this::OnForwardButtonClicked);
        this.forwardMoreButton.setOnMouseClicked(this::OnForwardMoreButtonClicked);
        this.textFilter = new IntegerFilter(false, 1, 1);
        this.currentPageText.setTextFormatter(new TextFormatter<>(this.textFilter));

        // Search Panel
        InitializeSearchControls();

        // Initialize Table
        Load(EntityTreeType.MyChannels, true);
    }

    private void OnContextMenuAction(EntityContextMenuAction action)
    {
        switch (action)
        {
            case ViewLocal:
                ProcessViewLocal();
                break;
            case ViewOnline:
                ProcessViewOnline();
                break;

            // Local Comments
            case ViewLocalComments:
                ProcessViewLocalComments();
                break;
            case AddLocalComments:
                ProcessAddLocalComments();
                break;

            // Groups
            case AddToGroup:
                ProcessAddToGroup();
                break;
            case RemoveFromGroup:
                ProcessRemoveFromGroup();
                break;

            // Tracking
            case MarkSuspicious:
                ProcessMarkSuspicious();
                break;
            case MarkMalicious:
                ProcessMarkMalicious();
                break;
            case MarkImportant:
                ProcessMarkImportant();
                break;

            // Update / Delete
            case Delete:
                ProcessDelete();
                break;
            case Update:
                ProcessUpdate();
                break;

            // Comments
            case ViewThreadLocal:
                ProcessViewThreadLocal();
                break;
            case ViewThreadOnline:
                ProcessViewThreadOnline();
                break;
            case ViewCommentHistory:
                ProcessViewCommentHistory();
                break;
            case ViewUsersComments:
                ProcessViewUserComments();
                break;
            case ViewRelatedVideo:
                ProcessViewRelatedVideo();
                break;
            default:
                throw new IllegalArgumentException("Unhandled entity context menu action type:  " + action.toString());
        }
    }

    private void ProcessViewOnline()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            if (this.currentEntityType == ChannelView.class)
            {
                // Host Services:  Navigate to URL (opens a browser)
                this.hostServices.showDocument(YoutubeUrlFormatter.GetYoutubeChannelUrl(selectedItem.GetId()));
            }
            else if (this.currentEntityType == VideoView.class)
            {
                // Host Services:  Navigate to URL (opens a browser)
                this.hostServices.showDocument(YoutubeUrlFormatter.GetYoutubeVideoUrl(selectedItem.GetId()));
            }
            else if (this.currentEntityType == CommentView.class)
            {
                var comment = (CommentView) selectedItem;

                // Host Services:  Navigate to URL (opens a browser)
                this.hostServices.showDocument(YoutubeUrlFormatter.GetYoutubeCommentUrl(comment.videoId, comment.id));
            }
            else
                throw new IllegalArgumentException(
                        "Unhandled entity (context menu):  " + this.currentEntityType.toString());
        }
    }

    private void ProcessViewLocal()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            if (this.currentEntityType == ChannelView.class)
            {
                CreateEntityWindow(selectedItem);
            }
            else if (this.currentEntityType == CommentView.class)
            {
                // Default
                CreateVideoCommentsWindow((CommentView) selectedItem);
            }
            else if (this.currentEntityType == GroupView.class)
            {
                CreateEntityWindow(selectedItem);
            }
            else if (this.currentEntityType == LiveChatView.class)
            {
                CreateEntityWindow(selectedItem);
            }
            else if (this.currentEntityType == UserView.class)
            {
                CreateEntityWindow(selectedItem);
            }
            else if (this.currentEntityType == VideoView.class)
            {
                CreateEntityWindow(selectedItem);
            }
            else
                throw new IllegalArgumentException(
                        "Unhandled entity (context menu):  " + this.currentEntityType.toString());
        }
    }

    private void ProcessAddLocalComments()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            var model = new AddLocalCommentDialogModel<>(selectedItem);

            ShowModal(model);

            if (model.Confirm.get())
            {
                // Add Local Comment
            }
        }
    }

    private void ProcessViewLocalComments()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            CreateLocalCommentsWindow(selectedItem);
        }
    }

    private void ProcessAddToGroup()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            var model = new GroupDialogModel(String.format("%1s Groups", this.currentEntityShortName), "");

            ShowModal(model);

            if (model.Confirm.get())
            {
                // Add / Modify Group
            }
        }
    }

    private void ProcessRemoveFromGroup()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            var model = new GroupDialogModel(String.format("%1s Groups", this.currentEntityShortName), "");

            ShowModal(model);

            if (model.Confirm.get())
            {
                // Add / Modify Group
            }
        }
    }

    private void ProcessMarkImportant()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
/*            // Online Entity (for selected item)
            var onlineEntity = this.youtubeEntityService.GetEntity(OnlineEntity.class, selectedItem.GetId());

            // Mark Important
            onlineEntity.important = true;

            // Add Update
            this.youtubeEntityService.AddUpdateEntity(onlineEntity);

            ApplicationLog.System()
                          .Info("%1s %2s marked as important")
                          .FormatWith(this.currentEntityShortName, selectedItem.GetName())
                          .Publish();*/
        }
    }

    private void ProcessMarkMalicious()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
//            // Online Entity (for selected item)
//            var onlineEntity = this.youtubeEntityService.GetEntity(OnlineEntity.class, selectedItem.GetId());
//
//            // Mark Malicious
//            onlineEntity.malicious = true;
//
//            // Add Update
//            this.youtubeEntityService.AddUpdateEntity(onlineEntity);
//
//            ApplicationLog.System()
//                          .Info("%1s %2s marked as malicious")
//                          .FormatWith(this.currentEntityShortName, selectedItem.GetName())
//                          .Publish();
        }
    }

    private void ProcessMarkSuspicious()
    {
        // Single Selection
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
//            // Online Entity (for selected item)
//            var onlineEntity = this.youtubeEntityService.GetEntity(OnlineEntity.class, selectedItem.GetId());
//
//            // Mark Suspicious
//            onlineEntity.suspicious = true;
//
//            // Add Update
//            this.youtubeEntityService.AddUpdateEntity(onlineEntity);
//
//            ApplicationLog.System()
//                          .Info("%1s %2s marked as suspicious")
//                          .FormatWith(this.currentEntityShortName, selectedItem.GetName())
//                          .Publish();
        }
    }

    private void ProcessUpdate()
    {
        // TODO: Service Runner Queue
        for (var item : this.entityTableView.getSelectionModel()
                                            .getSelectedItems())
        {
            // Channel
            if (item.getClass() == ChannelView.class)
            {

            }

            // Video
            else if (item.getClass() == VideoView.class)
            {

            }

            // Comment
            else if (item.getClass() == CommentView.class)
            {

            }

            else
                throw new IllegalArgumentException(
                        "Unhandled entity type (context menu):  " + this.currentEntityType.toString());
        }
    }

    private void ProcessDelete()
    {
        for (var item : this.entityTableView.getSelectionModel()
                                            .getSelectedItems())
        {
            // Channel
            if (item.getClass() == ChannelView.class)
            {

            }

            // Video
            else if (item.getClass() == VideoView.class)
            {

            }

            // Comment
            else if (item.getClass() == CommentView.class)
            {

            }

            else
                throw new IllegalArgumentException(
                        "Unhandled entity type (context menu):  " + this.currentEntityType.toString());
        }
    }

    private void ProcessViewRelatedVideo()
    {
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            var comment = (CommentView) selectedItem;
            var video = this.youtubeEntityService.GetEntity(VideoView.class, comment.videoId);

            CreateEntityWindow(video);
        }
    }

    private void ProcessViewUserComments()
    {
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            CreateUserCommentsWindow((CommentView) selectedItem);
        }
    }

    private void ProcessViewCommentHistory()
    {
        var selectedItem = this.entityTableView.getSelectionModel()
                                               .getSelectedItem();

        if (selectedItem != null)
        {
            CreateCommentTimelineWindow((CommentView) selectedItem);
        }
    }

    private void ProcessViewThreadOnline()
    {
        // CommentView
        ProcessViewOnline();
    }

    private void ProcessViewThreadLocal()
    {
        // CommentView
        ProcessViewLocal();
    }

    private void OnForwardMoreButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() + 5);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        Load(this.currentType, true);
    }

    private void OnForwardButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() + 1);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        Load(this.currentType, true);
    }

    private void OnBackMoreButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() - 5);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        Load(this.currentType, true);
    }

    private void OnBackButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() - 1);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        Load(this.currentType, true);
    }

    private void OnSearchTextChanged(EntitySearchEvent entitySearchEvent)
    {
        // Reset Pager
        this.pagerModel.Reset();
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        Load(this.currentType, true);
    }

    @Override
    public void Initialize(Object model)
    {

    }

    public void ReInitializeData()
    {
        Load(this.currentType, true);
    }

    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
        this.layoutRoot.setDisable(true);
        this.layoutRoot.setCursor(Cursor.WAIT);
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {
        this.layoutRoot.setDisable(false);
        this.layoutRoot.setCursor(Cursor.DEFAULT);
    }

    public void InitializeSearchControls()
    {
        // TODO: Handle SearchTextField's auto-complete, and filter suggestions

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

    private <T extends YoutubeArchiverViewBase> Class<T> LoadEntityList(EntityTreeType treeType)
    {
        switch (treeType)
        {
            case Root:
                return null;

            case Channels:
                ProcessPagedRequest("Channels", ChannelView.class);
                return (Class<T>) ChannelView.class;

            case MyChannels:
                ProcessPagedRequest("My Channels", ChannelView.class);
                return (Class<T>) ChannelView.class;

            case SubscribedChannels:
                ProcessPagedRequest("Subscribed Channels", ChannelView.class);
                return (Class<T>) ChannelView.class;

            case Videos:
                ProcessPagedRequest("Videos", VideoView.class);
                return (Class<T>) VideoView.class;

            case MyVideos:
                ProcessPagedRequest("My Videos", VideoView.class);
                return (Class<T>) VideoView.class;

            case SubscribedVideos:
                ProcessPagedRequest("Subscribed Videos", VideoView.class);
                return (Class<T>) VideoView.class;

            case Users:
                ProcessPagedRequest("Users", UserView.class);
                return (Class<T>) UserView.class;

            case MyUsers:
                ProcessPagedRequest("My Users", UserView.class);
                return (Class<T>) UserView.class;

            case LiveChats:
                ProcessPagedRequest("Live Chats", LiveChatView.class);
                return (Class<T>) LiveChatView.class;

            case Comments:
                ProcessPagedRequest("Comments", CommentView.class);
                return (Class<T>) CommentView.class;

            default:
                throw new IllegalArgumentException("Unhandled entity tree type (context menu):  " + treeType.toString());
        }
    }

    private <T extends YoutubeArchiverViewBase> void ProcessPagedRequest(String searchHeader, Class<T> entityType)
    {
        var request = GetEntityPagedRequest(entityType);

        if (request != null)
        {
            var result = this.youtubeEntityService.GetEntities(request);

            this.tableViewListSource.clear();
            this.tableViewListSource.addAll(result.entities);
            this.pagerModel.Update(result);

            this.searchLabel.setText(searchHeader);
            this.searchStatusLabel.setText(FormatSearchResult(result));
            this.textFilter.setLimits(1, result.pageSize);
            this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
        }
    }

    private <T extends YoutubeArchiverEntityBase> String FormatSearchResult(EntityPagedResult<T> result)
    {
        var firstResult = 0;
        var lastResult = 0;

        // Results
        if (result.totalSearchEntityCount > 0)
        {
            firstResult = (result.pageIndex * result.pageSize) + 1;
            lastResult = Math.clamp(firstResult + result.pageSize - 1, firstResult, (int)result.totalSearchEntityCount);

            var searchResults = "Search Results (" + firstResult + " - " + lastResult + " of " + result.totalSearchEntityCount + " of " + result.totalEntityCount + ")";
            var pageText = "Page (" + (result.pageIndex + 1) + " of " + result.totalSearchPageCount + ")";

            return searchResults + " " + pageText;
        }

        // Empty
        else
        {
            return "Search Results (Empty)";
        }
    }

    private <T extends YoutubeArchiverViewBase> EntityPagedRequest<T> GetEntityPagedRequest(Class<T> type)
    {
        try
        {
            var filterText = this.searchField.GetText();
            var serializer = new SearchFilterInputDeserializer();
            var searchModel = serializer.Deserialize(filterText, type);

            return new EntityPagedRequest<T>(type, searchModel, this.pagerModel.GetPageNumber(),
                                             this.pagerModel.GetPageSize());
        }
        catch (Exception ex)
        {
            ApplicationLog.System()
                          .Trace("Error deserializing search filter text:  " + ex.getMessage())
                          .Publish();
            return null;
        }
    }

    // Primary Load Method for the TableView
    private void Load(EntityTreeType treeType, boolean forceReload)
    {
        if (this.currentType == treeType && !forceReload)
            return;

        // Initialize Table
        if (CreateListColumns(treeType))
        {
            this.currentEntityType = LoadEntityList(treeType);
            this.currentType = treeType;
        }
    }

    private boolean CreateListColumns(EntityTreeType treeType)
    {
        switch (treeType)
        {
            case Root:
                return false;

            case Channels:
            case MyChannels:
            case SubscribedChannels:
            {
                CreateTableColumns(ChannelView.class);
                return true;
            }
            case Videos:
            case MyVideos:
            case SubscribedVideos:
            {
                CreateTableColumns(VideoView.class);
                return true;
            }
            case Users:
            case MyUsers:
            {
                CreateTableColumns(UserView.class);
                return true;
            }
            case LiveChats:
            {
                CreateTableColumns(LiveChatView.class);
                return true;
            }
            case Comments:
            {
                CreateTableColumns(CommentView.class);
                return true;
            }
            default:
                throw new IllegalArgumentException("Unknown tree type: " + treeType);
        }
    }

    private <S extends YoutubeArchiverViewBase> void CreateTableColumns(Class<S> type)
    {
        this.tableViewListSource.clear();
        this.entityTableView.getColumns().clear();

        List<Field> fields = new ArrayList<>(Arrays.stream(type.getDeclaredFields())
                                                   .toList());

        fields.sort((x, y) ->
        {
            var annotation1 = x.getAnnotation(DataColumn.class);
            var annotation2 = y.getAnnotation(DataColumn.class);

            if (annotation1 != null && annotation2 != null)
                return Integer.compare(annotation1.order(), annotation2.order());

            return 0;
        });

        for (var field : fields)
        {
            var annotation =  field.getAnnotation(DataColumn.class);

            if (annotation != null && annotation.defaultColumn())
            {
                // Apply to entity table
                CreateColumn(field.getType(), field, annotation.displayName(), annotation.rowStyle());
            }
        }
    }

    private <T> void CreateColumn(Class<T> type, Field field, String header, String styleClass)
    {
        var column = new TableColumn<YoutubeArchiverViewBase, T>(header);

        column.getStyleClass()
              .add(styleClass);
        column.setCellValueFactory(data -> TableCellFactory.GetObservableValue(field, type, data.getValue()));
        column.setCellFactory(tableColumn -> TableCellFactory.GetTableCell(type));

        // Column Widths
        if (field.getType() == String.class)
            column.setMinWidth(80);

        else if (field.getType() == Boolean.class ||
                field.getType() == Integer.class ||
                field.getType() == Double.class ||
                field.getType() == Long.class)
        {
            column.setMinWidth(80);
            column.setMaxWidth(80);
        }
        else if (field.getType() == Instant.class ||
                field.getType() == LocalDate.class)
        {
            column.setMinWidth(120);
            column.setMaxWidth(120);
        }
        else
        {
            ApplicationLog.System().Trace("Error creating column for type: " + field.getType().getSimpleName());
        }


        // Add here to
        this.entityTableView.getColumns().add(column);
    }

    private void ExecuteServiceRunner(YoutubeArchiverViewBase entity)
    {
        if (entity.getClass() == ChannelView.class)
        {
            // Service Runner + UI Handling
            this.youtubeArchiverService.AddUpdateChannel(entity.GetId());
        }
        else if (entity.getClass() == VideoView.class)
        {
            // Service Runner + UI Handling
            this.youtubeArchiverService.AddUpdateVideo(entity.GetId());
        }
        else if (entity.getClass() == CommentView.class)
        {
            var comment = (CommentView) entity;
            var video = this.youtubeEntityService.GetEntity(VideoView.class, comment.videoId);

            // Service Runner + UI Handling
            this.youtubeArchiverService.AddUpdateVideo(video.GetId());
        }
        else
            throw new IllegalArgumentException("Unhandled entity type: " + entity.getClass().getSimpleName());
    }

    private void CreateEntityWindow(YoutubeArchiverEntityBase entity)
    {
        // Channel
        if (entity.getClass() == ChannelView.class)
        {
            var payload = this.youtubeArchiverService.GetChannelModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadChannelRequestEvent.class)
                           .Publish(payload);
        }

        // Video
        else if (entity.getClass() == VideoView.class)
        {
            var payload = this.youtubeArchiverService.GetVideoModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadVideoRequestEvent.class)
                           .Publish(payload);
        }

        // User
        else if (entity.getClass() == UserView.class)
        {
            var payload = this.youtubeArchiverService.GetUserModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadUserRequestEvent.class)
                           .Publish(payload);
        }

        // Live Chat (should open up a video window + load live chat session)
        else if (entity.getClass() == LiveChatView.class)
        {
//            var payload = this.youtubeArchiverService.GetUserModel(entity.GetId());
//
//            // -> Publish
//            EventAggregator.GetEvent(LoadUserRequestEvent.class)
//                           .Publish(payload);
        }
        else
            throw new IllegalArgumentException("Unhandled entity type: " + entity.getClass());
    }

    private void CreateUserCommentsWindow(CommentView selectedComment)
    {
        var model = this.youtubeArchiverService.GetCommentsForUserModel(selectedComment.GetId());

        EventAggregator.GetEvent(LoadUserCommentsRequestEvent.class)
                       .Publish(model);
    }
    private void CreateVideoCommentsWindow(CommentView selectedComment)
    {
        var model = this.youtubeArchiverService.GetCommentsForVideoModel(selectedComment.GetId());

        EventAggregator.GetEvent(LoadVideoCommentsRequestEvent.class)
                       .Publish(model);
    }
    private void CreateLocalCommentsWindow(YoutubeArchiverEntityBase entity)
    {
        // Create window for all comments related to this entity
    }
    private void CreateCommentTimelineWindow(CommentView comment)
    {

    }

    private void ShowModal(DialogModelBase model)
    {
        try
        {
            this.dialogService.ShowModalDialog(model);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error showing modal window", e).Publish();
        }
    }

    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {
        // Event Aggregator:  LoadEntityListEvent
        EventAggregator.GetEvent(LoadEntityListEvent.class)
                       .UnSubscribe(this.loadEntityListToken);
    }
}
