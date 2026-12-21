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

    private EntityTreeType currentType;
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

        // Row Events:  Naviate to Entity Tab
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
                }
            }
            case ChannelGroups ->
            {
                this.searchLabel.setText("Channel Groups");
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
                }
            }
            case UserGroups ->
            {
                var request =  GetEntityPagedRequest(UserGroupView.class);

                if (request != null)
                {
                    var response = this.youtubeEntityService.GetEntities(request);

                    this.tableViewListSource.clear();
                    this.tableViewListSource.addAll(response.entities);
                    this.pagerModel.Update(response);

                    this.searchLabel.setText("User Groups");
                    this.searchStatusLabel.setText(FormatSearchResult(response));
                    this.textFilter.setLimits(1,response.pageSize);
                    this.currentPageText.setText(String.format("%d", response.pageIndex + 1));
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
                }
            }
        }

        //FXTableViewHelpers.AutoResizeColumns(this.entityTableView);
    }

    private <T extends YoutubeArchiverEntityBase> String FormatSearchResult(EntityPagedResult<T> result)
    {
        var firstResult = (result.pageIndex * result.pageSize) + 1;
        var lastResult = Math.clamp(firstResult + result.pageSize - 1, firstResult, result.totalSearchEntityCount);

        var searchResults = "Search Results (" + firstResult + " - " +  lastResult + " of " +  result.totalSearchEntityCount + " of " + result.totalEntityCount + ")";
        var pageText = "Page (" + (result.pageIndex + 1) + " of " + result.totalSearchPageCount + ")";

//        return String.format("Search Results (%1d - %2d of %3d of %4d) Page (%5d of %6d)",
//                             firstResult, lastResult, result.totalSearchEntityCount, result.totalEntityCount,
//                             result.pageIndex + 1, result.totalSearchPageCount);

        return searchResults + " " + pageText;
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
            case ChannelGroups:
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
            case UserGroups:
            {
                CreateTableColumns(UserGroupView.class);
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
