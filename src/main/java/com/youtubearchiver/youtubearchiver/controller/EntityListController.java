package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.SearchFilterInputDeserializer;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.event.LoadChannelRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadEntityListEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoRequestEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.model.PagerModel;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.*;
import com.youtubearchiver.youtubearchiver.ui.filter.IntegerFilter;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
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

public class EntityListController implements IYoutubeArchiverController<Object>
{
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeArchiverService youtubeArchiverService;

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

    // Data Source(s)
    ObservableList<YoutubeArchiverViewBase> tableViewListSource;

    private ContextMenu entityContextMenu;
    private EntityTreeType currentType;
    private Class<? extends YoutubeArchiverViewBase> currentEntityType;
    private final PagerModel pagerModel;

    @IocConstructor
    public EntityListController(YoutubeArchiverService youtubeArchiverService, YoutubeEntityService youtubeEntityService)
    {
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeArchiverService = youtubeArchiverService;

        this.pagerModel = new PagerModel(50);

        // Event Aggregator:  LoadEntityListEvent
        this.loadEntityListToken = EventAggregator.GetEvent(LoadEntityListEvent.class)
                                                  .Subscribe((treeType) ->
        {
            Platform.runLater(() ->
            {
                CreateListColumns(treeType);
                LoadEntityList(treeType);
            });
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
                        CreateEntityTab(row.getItem());
                });

                return row;
            });

        // Multiple Select
        this.entityTableView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Context Menu:  Needs at least one row to trigger
        this.entityContextMenu = new  ContextMenu();
        this.entityContextMenu.getItems().add(new SeparatorMenuItem());
        this.entityTableView.setContextMenu(this.entityContextMenu);
        this.entityTableView.getContextMenu().setOnShowing(event ->
        {
            // Rebuild Menu
            this.entityContextMenu.getItems().clear();

            // Create Context Menu Items (dynamically)
            CreateContextMenu(this.entityContextMenu, this.currentEntityType);
        });

        // Pager
        this.backButton.setOnMouseClicked(this::OnBackButtonClicked);
        this.backMoreButton.setOnMouseClicked(this::OnBackMoreButtonClicked);
        this.forwardButton.setOnMouseClicked(this::OnForwardButtonClicked);
        this.forwardMoreButton.setOnMouseClicked(this::OnForwardMoreButtonClicked);
        this.textFilter = new IntegerFilter(false, 1, 1);
        this.currentPageText.setTextFormatter(new TextFormatter<>(this.textFilter));

        // Initialize Table
        CreateListColumns(EntityTreeType.MyChannels);
        LoadEntityList(EntityTreeType.MyChannels);
    }

    private void OnForwardMoreButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() + 5);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        LoadEntityList(this.currentType);
    }
    private void OnForwardButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() + 1);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        LoadEntityList(this.currentType);
    }
    private void OnBackMoreButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() - 5);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        LoadEntityList(this.currentType);
    }
    private void OnBackButtonClicked(MouseEvent mouseEvent)
    {
        this.pagerModel.SetPageNumber(this.pagerModel.GetPageNumber() - 1);
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        LoadEntityList(this.currentType);
    }
    private void OnSearchTextChanged(EntitySearchEvent entitySearchEvent)
    {
        // Reset Pager
        this.pagerModel.Reset();
        this.currentPageText.setText(String.format("%d", this.pagerModel.GetPageNumber()));

        LoadEntityList(this.currentType);
    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(DisplayDataModelBase<Object> model)
    {
        // Search Panel
        InitializeSearchControls();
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

    private void LoadEntityList(EntityTreeType treeType)
    {
        switch (treeType)
        {
            case Root ->
            {}
            case Channels ->
            {
                var request = GetEntityPagedRequest(ChannelView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Channels");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = ChannelView.class;
                }
            }
            case MyChannels ->
            {
                var request = GetEntityPagedRequest(ChannelView.class);

                if (request != null)
                {
                    var response = this.youtubeEntityService.GetMyChannels(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(response.entities);
                    this.pagerModel.Update(response);

                    this.searchLabel.setText("My Channels");
                    this.searchStatusLabel.setText(FormatSearchResult(response));
                    this.textFilter.setLimits(1,response.pageSize);
                    this.currentPageText.setText(String.format("%d", response.pageIndex + 1));
                    this.currentEntityType = ChannelView.class;
                }
            }
            case SubscribedChannels ->
            {
                var request = GetEntityPagedRequest(ChannelView.class);

                if (request != null)
                {
                    var response = this.youtubeEntityService.GetSubscribedChannels(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(response.entities);
                    this.pagerModel.Update(response);

                    this.searchLabel.setText("Subscribed Channels");
                    this.searchStatusLabel.setText(FormatSearchResult(response));
                    this.textFilter.setLimits(1,response.pageSize);
                    this.currentPageText.setText(String.format("%d", response.pageIndex + 1));
                    this.currentEntityType = ChannelView.class;
                }
            }
            case Videos ->
            {
                var request = GetEntityPagedRequest(VideoView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Videos");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = VideoView.class;
                }
            }
            case MyVideos ->
            {
                var request = GetEntityPagedRequest(VideoView.class);

                if (request != null)
                {
                    var response = this.youtubeEntityService.GetMyVideos(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(response.entities);
                    this.pagerModel.Update(response);

                    this.searchLabel.setText("My Videos");
                    this.searchStatusLabel.setText(FormatSearchResult(response));
                    this.textFilter.setLimits(1,response.pageSize);
                    this.currentPageText.setText(String.format("%d", response.pageIndex + 1));
                    this.currentEntityType = VideoView.class;
                }
            }
            case SubscribedVideos ->
            {
                var request = GetEntityPagedRequest(VideoView.class);

                if (request != null)
                {
                    var response = this.youtubeEntityService.GetSubscribedVideos(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(response.entities);
                    this.pagerModel.Update(response);

                    this.searchLabel.setText("Subscribed Videos");
                    this.searchStatusLabel.setText(FormatSearchResult(response));
                    this.textFilter.setLimits(1,response.pageSize);
                    this.currentPageText.setText(String.format("%d", response.pageIndex + 1));
                    this.currentEntityType = VideoView.class;
                }
            }
            case Users ->
            {
                var request = GetEntityPagedRequest(UserView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Users");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = UserView.class;
                }
            }
            case MyUsers ->
            {
                var request = GetEntityPagedRequest(UserView.class);

                if (request != null)
                {
                    var response = this.youtubeEntityService.GetMyUsers(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(response.entities);
                    this.pagerModel.Update(response);

                    this.searchLabel.setText("My Users");
                    this.searchStatusLabel.setText(FormatSearchResult(response));
                    this.textFilter.setLimits(1,response.pageSize);
                    this.currentPageText.setText(String.format("%d", response.pageIndex + 1));
                    this.currentEntityType = UserView.class;
                }
            }
            case LiveChats ->
            {
                var request = GetEntityPagedRequest(LiveChatView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Live Chats");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = LiveChatView.class;
                }
            }
            case Comments ->
            {
                var request = GetEntityPagedRequest(CommentView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Comments");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = CommentView.class;
                }
            }
            case CommentsHistory ->
            {
                var request = GetEntityPagedRequest(CommentHistoricalView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Comments (history)");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = CommentHistoricalView.class;
                }
            }
            case CommentsLocal ->
            {
                var request = GetEntityPagedRequest(LocalCommentView.class);

                if (request != null)
                {
                    var result = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(result.entities);
                    this.pagerModel.Update(result);

                    this.searchLabel.setText("Comments (local)");
                    this.searchStatusLabel.setText(FormatSearchResult(result));
                    this.textFilter.setLimits(1,result.pageSize);
                    this.currentPageText.setText(String.format("%d", result.pageIndex + 1));
                    this.currentEntityType = LocalCommentView.class;
                }
            }
        }

        //FXTableViewHelpers.AutoResizeColumns(this.entityTableView);
    }

    private <T extends YoutubeArchiverEntityBase> String FormatSearchResult(EntityPagedResult<T> result)
    {
        var firstResult = 0;
        var lastResult = 0;

        // Results
        if (result.totalSearchEntityCount > 0)
        {
            firstResult = (result.pageIndex * result.pageSize) + 1;
            lastResult = Math.clamp(firstResult + result.pageSize - 1, firstResult, result.totalSearchEntityCount);

            var searchResults = "Search Results (" + firstResult + " - " +  lastResult + " of " +  result.totalSearchEntityCount + " of " + result.totalEntityCount + ")";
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

            return new EntityPagedRequest<T>(type, searchModel, this.pagerModel.GetPageNumber(), this.pagerModel.GetPageSize());
        }
        catch (Exception ex)
        {
            ApplicationLog.System().Trace("Error deserializing search filter text:  " + ex.getMessage()).Publish();
            return null;
        }
    }

    private void CreateListColumns(EntityTreeType treeType)
    {
        if (this.currentType == treeType)
            return;

        // Update Current Type
        this.currentType = treeType;

        switch (treeType)
        {
            case Root:
                return;

            case Channels:
            case MyChannels:
            case SubscribedChannels:
            {
                CreateTableColumns(ChannelView.class);
                break;
            }
            case Videos:
            case MyVideos:
            case SubscribedVideos:
            {
                CreateTableColumns(VideoView.class);
                break;
            }
            case Users:
            case MyUsers:
            {
                CreateTableColumns(UserView.class);
                break;
            }
            case LiveChats:
            {
                CreateTableColumns(LiveChatView.class);
                break;
            }
            case Comments:
            {
                CreateTableColumns(CommentView.class);
                break;
            }
            case CommentsHistory:
            {
                CreateTableColumns(CommentHistoricalView.class);
                break;
            }
            case CommentsLocal:
            {
                CreateTableColumns(LocalCommentView.class);
                break;
            }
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

    private <T extends YoutubeArchiverViewBase> void CreateContextMenu(ContextMenu menu, Class<T> entityType)
    {
        // Create Menu Items (dynamically)
        menu.getItems().clear();

        // Context Menu:  Intended for the table view; can have group or single actions
        //
        if (entityType == ChannelView.class)
        {
            // Single Channel Only
            var viewLocalItem = new MenuItem("View Channel (local)", new FontIcon(FontAwesome.TELEVISION));
            var viewOnlineItem = new MenuItem("View Channel (online)", new FontIcon(FontAwesome.TELEVISION));

            // Single Channel Only
            var localComments = new  Menu("Comments (local)");
            var viewLocalComments = new MenuItem("View Local Comments", new FontIcon(FontAwesome.FILE));
            var addLocalComment = new MenuItem("Add Local Comment", new FontIcon(FontAwesome.FILE));

            // Multiple Channel(s)
            var groups = new  Menu("Groups");
            var addToGroup = new Menu("Add To Group", new FontIcon(FontAwesome.OBJECT_GROUP));
            var removeFromGroup = new Menu("Remove From Group", new FontIcon(FontAwesome.OBJECT_UNGROUP));

            // Multiple Channel(s)
            var mark = new Menu("Mark");
            var important = new MenuItem("Important", new FontIcon(FontAwesome.EXCLAMATION_TRIANGLE));
            var suspicious = new MenuItem("Suspicious", new FontIcon(FontAwesome.USER_SECRET));
            var malicious = new MenuItem("Malicious", new FontIcon(FontAwesome.FLAG));

            // Multiple Channel(s)
            var update = new MenuItem("Update", new FontIcon(FontAwesome.REFRESH));
            var delete = new MenuItem("Delete", new FontIcon(FontAwesome.TRASH));

            localComments.getItems().addAll(viewLocalComments, addLocalComment);
            groups.getItems().addAll(addToGroup, removeFromGroup);
            mark.getItems().addAll(important, suspicious, malicious);

            menu.getItems().addAll(viewLocalItem, viewOnlineItem, new SeparatorMenuItem(), localComments, groups, mark, new SeparatorMenuItem(), update, delete);
        }
        else if (entityType == VideoView.class)
        {
            // Single Video Only
            var viewLocalItem = new MenuItem("View Video (local)", new FontIcon(FontAwesome.YOUTUBE_PLAY));
            var viewOnlineItem = new MenuItem("View Video (online)", new FontIcon(FontAwesome.YOUTUBE_PLAY));

            // Single Video Only
            var localComments = new  Menu("Comments (local)");
            var viewLocalComments = new MenuItem("View Local Comments", new FontIcon(FontAwesome.FILE));
            var addLocalComment = new MenuItem("Add Local Comment", new FontIcon(FontAwesome.FILE));

            // Multiple Video(s)
            var groups = new  Menu("Groups");
            var addToGroup = new Menu("Add To Group", new FontIcon(FontAwesome.OBJECT_GROUP));
            var removeFromGroup = new Menu("Remove From Group", new FontIcon(FontAwesome.OBJECT_UNGROUP));

            // Multiple Video(s)
            var mark = new Menu("Mark");
            var important = new MenuItem("Important", new FontIcon(FontAwesome.EXCLAMATION_TRIANGLE));
            var suspicious = new MenuItem("Suspicious", new FontIcon(FontAwesome.USER_SECRET));
            var malicious = new MenuItem("Malicious", new FontIcon(FontAwesome.FLAG));

            // Multiple Video(s)
            var update = new MenuItem("Update", new FontIcon(FontAwesome.REFRESH));
            var delete = new MenuItem("Delete", new FontIcon(FontAwesome.TRASH));

            localComments.getItems().addAll(viewLocalComments, addLocalComment);
            groups.getItems().addAll(addToGroup, removeFromGroup);
            mark.getItems().addAll(important, suspicious, malicious);

            menu.getItems().addAll(viewLocalItem, viewOnlineItem, new SeparatorMenuItem(), localComments, groups, mark, new SeparatorMenuItem(), update, delete);
        }
        else if (entityType == UserView.class)
        {
            // Single User Only
            var viewLocalItem = new MenuItem("View User", new FontIcon(FontAwesome.USER));

            // Single User Only
            var localComments = new  Menu("Comments (local)");
            var viewLocalComments = new MenuItem("View Local Comments", new FontIcon(FontAwesome.FILE));
            var addLocalComment = new MenuItem("Add Local Comment", new FontIcon(FontAwesome.FILE));

            // Multiple User(s)
            var groups = new  Menu("Groups");
            var addToGroup = new Menu("Add To Group", new FontIcon(FontAwesome.OBJECT_GROUP));
            var removeFromGroup = new Menu("Remove From Group", new FontIcon(FontAwesome.OBJECT_UNGROUP));

            // Multiple User(s)
            var mark = new Menu("Mark");
            var important = new MenuItem("Important", new FontIcon(FontAwesome.EXCLAMATION_TRIANGLE));
            var suspicious = new MenuItem("Suspicious", new FontIcon(FontAwesome.USER_SECRET));
            var malicious = new MenuItem("Malicious", new FontIcon(FontAwesome.FLAG));

            // Multiple User(s)
            var delete = new MenuItem("Delete", new FontIcon(FontAwesome.TRASH));

            localComments.getItems().addAll(viewLocalComments, addLocalComment);
            groups.getItems().addAll(addToGroup, removeFromGroup);
            mark.getItems().addAll(important, suspicious, malicious);

            menu.getItems().addAll(viewLocalItem, new SeparatorMenuItem(), localComments, groups, mark, new SeparatorMenuItem(), delete);
        }
        else if (entityType == LiveChatView.class)
        {
            // Single User Only
            var viewLocalItem = new MenuItem("View Live Chat (local)", new FontIcon(FontAwesome.YOUTUBE_PLAY));
            var viewOnlineItem = new MenuItem("View Live Chat (online)", new FontIcon(FontAwesome.YOUTUBE_PLAY));

            // Single User Only
            var localComments = new  Menu("Comments (local)");
            var viewLocalComments = new MenuItem("View Local Comments", new FontIcon(FontAwesome.FILE));
            var addLocalComment = new MenuItem("Add Local Comment", new FontIcon(FontAwesome.FILE));

            // Multiple User(s)
            var mark = new Menu("Mark");
            var important = new MenuItem("Important", new FontIcon(FontAwesome.EXCLAMATION_TRIANGLE));
            var suspicious = new MenuItem("Suspicious", new FontIcon(FontAwesome.USER_SECRET));
            var malicious = new MenuItem("Malicious", new FontIcon(FontAwesome.FLAG));

            // Multiple User(s)
            var update = new MenuItem("Update", new FontIcon(FontAwesome.REFRESH));
            var delete = new MenuItem("Delete", new FontIcon(FontAwesome.TRASH));

            localComments.getItems().addAll(viewLocalComments, addLocalComment);
            mark.getItems().addAll(important, suspicious, malicious);

            menu.getItems().addAll(viewLocalItem, viewOnlineItem, new SeparatorMenuItem(), localComments, mark, new SeparatorMenuItem(), update, delete);
        }
        else if (entityType == CommentView.class)
        {
            // Single Comment Only
            var view = new Menu("View");
            var viewLocalItem = new MenuItem("View Thread (local)", new FontIcon(FontAwesome.COMMENT));
            var viewOnlineItem = new MenuItem("View Thread (online)", new FontIcon(FontAwesome.YOUTUBE_PLAY));
            var viewHistoryItem = new MenuItem("View Comment History", new FontIcon(FontAwesome.COMMENT));
            var viewLocalUserItem = new MenuItem("View User's Comments", new FontIcon(FontAwesome.YOUTUBE_PLAY));
            var viewLocalVideoItem = new MenuItem("View Related Video (local)", new FontIcon(FontAwesome.YOUTUBE_PLAY));
            var viewLocalChannelItem = new MenuItem("View Related Channel (local)", new FontIcon(FontAwesome.TELEVISION));

            // Single Comment Only
            var localComments = new  Menu("Comments (local)");
            var viewLocalComments = new MenuItem("View Local Comments", new FontIcon(FontAwesome.FILE));
            var addLocalComment = new MenuItem("Add Local Comment", new FontIcon(FontAwesome.FILE));

            // Multiple Comment(s)
            var groups = new  Menu("Groups");
            var addToGroup = new Menu("Add To Group", new FontIcon(FontAwesome.OBJECT_GROUP));
            var removeFromGroup = new Menu("Remove From Group", new FontIcon(FontAwesome.OBJECT_UNGROUP));

            // Multiple Comment(s)
            var mark = new Menu("Mark");
            var important = new MenuItem("Important", new FontIcon(FontAwesome.EXCLAMATION_TRIANGLE));
            var suspicious = new MenuItem("Suspicious", new FontIcon(FontAwesome.USER_SECRET));
            var malicious = new MenuItem("Malicious", new FontIcon(FontAwesome.FLAG));

            // Multiple Comment(s)
            var update = new MenuItem("Update", new FontIcon(FontAwesome.REFRESH));
            var delete = new MenuItem("Delete", new FontIcon(FontAwesome.TRASH));

            view.getItems().addAll(viewLocalItem, viewOnlineItem, new SeparatorMenuItem(), viewHistoryItem, viewLocalUserItem, viewLocalVideoItem, viewLocalChannelItem);
            localComments.getItems().addAll(viewLocalComments, addLocalComment);
            groups.getItems().addAll(addToGroup, removeFromGroup);
            mark.getItems().addAll(important, suspicious, malicious);

            menu.getItems().addAll(view, localComments, groups, mark, new SeparatorMenuItem(), update, delete);
        }
        else if (entityType == CommentHistoricalView.class)
        {
            // Single Historical Comment Only
            var viewHistoryItem = new MenuItem("View Comment Timeline", new FontIcon(FontAwesome.CALENDAR_TIMES_O));
            var viewLocalItem = new MenuItem("View Original Comment (local)", new FontIcon(FontAwesome.COMMENT));
            var viewOnlineItem = new MenuItem("View Original Comment (online)", new FontIcon(FontAwesome.YOUTUBE_PLAY));

            menu.getItems().addAll(viewHistoryItem, viewLocalItem, viewOnlineItem);
        }
        else if (entityType == LocalCommentView.class)
        {
            // Single Local Comment Only
            var viewItem = new MenuItem("View Local Comment", new FontIcon(FontAwesome.FILE));
            var viewChannelItem = new MenuItem("View Channel", new FontIcon(FontAwesome.TELEVISION));
            var viewVideoItem = new MenuItem("View Video", new FontIcon(FontAwesome.YOUTUBE_PLAY));
            var viewUserItem = new MenuItem("View User", new FontIcon(FontAwesome.USER));

            // Multiple Local Comment(s)
            var delete = new MenuItem("Delete", new FontIcon(FontAwesome.TRASH));

            menu.getItems().addAll(viewItem,  viewChannelItem, viewUserItem, viewVideoItem, new SeparatorMenuItem(), delete);
        }
        else
            throw new IllegalArgumentException("Unhandled entity type: " + entityType);
    }

    private void CreateEntityTab(YoutubeArchiverEntityBase entity)
    {
        if (entity.getClass() == ChannelView.class)
        {
            var payload = this.youtubeArchiverService.GetChannelModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadChannelRequestEvent.class)
                           .Publish(payload);
        }
        if (entity.getClass() == VideoView.class)
        {
            var payload = this.youtubeArchiverService.GetVideoModel(entity.GetId());

            // -> Publish
            EventAggregator.GetEvent(LoadVideoRequestEvent.class)
                           .Publish(payload);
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
