package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.SearchFilterInputDeserializer;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.event.LoadChannelRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadEntityListEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoRequestEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.model.PagerModel;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.lang.reflect.Field;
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
        this.entityTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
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

        // Initialize Table
        CreateListColumns(EntityTreeType.MyChannels);
        LoadEntityList(EntityTreeType.MyChannels);
    }

    private void OnSearchTextChanged(EntitySearchEvent entitySearchEvent)
    {
        // Reset Pager
        this.pagerModel.Reset();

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
                }
            }
            case MyChannels ->
            {
                var entities = this.youtubeEntityService.GetMyChannels();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
                this.pagerModel.Update(this.pagerModel.GetPageNumber(), 1, entities.size(), entities.size());

                this.searchLabel.setText("My Channels");
            }
            case SubscribedChannels ->
            {
                var entities = this.youtubeEntityService.GetSubscribedChannels();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
                this.pagerModel.Update(this.pagerModel.GetPageNumber(), 1, entities.size(), entities.size());

                this.searchLabel.setText("Subscribed Channels");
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
                }
            }
            case MyVideos ->
            {
                var entities = this.youtubeEntityService.GetMyVideos();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
                this.pagerModel.Update(this.pagerModel.GetPageNumber(), 1, entities.size(), entities.size());

                this.searchLabel.setText("My Videos");
            }
            case SubscribedVideos ->
            {
                var entities = this.youtubeEntityService.GetSubscribedVideos();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
                this.pagerModel.Update(this.pagerModel.GetPageNumber(), 1, entities.size(), entities.size());

                this.searchLabel.setText("Subscribed Videos");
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
                }
            }
            case MyUsers ->
            {
                var entities = this.youtubeEntityService.GetMyUsers();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
                this.pagerModel.Update(this.pagerModel.GetPageNumber(), 1, entities.size(), entities.size());

                this.searchLabel.setText("My Users");
            }
            case UserGroups ->
            {
                var entities = this.youtubeEntityService.GetEntities(UserGroupView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
                this.pagerModel.Update(this.pagerModel.GetPageNumber(), 1, entities.size(), entities.size());

                this.searchLabel.setText("User Groups");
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
                }
            }
        }

        //FXTableViewHelpers.AutoResizeColumns(this.entityTableView);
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

        column.getStyleClass().add(styleClass);

        column.setCellValueFactory(data -> TableCellFactory.GetObservableValue(field, type, data.getValue()));
        column.setCellFactory(tableColumn -> TableCellFactory.GetTableCell(type));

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
