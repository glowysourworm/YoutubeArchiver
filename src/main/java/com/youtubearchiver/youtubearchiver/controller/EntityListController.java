package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import com.youtubearchiver.youtubearchiver.event.LoadChannelRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadEntityListEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoRequestEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.ui.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class EntityListController implements IYoutubeArchiverController<Object>
{
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeArchiverService youtubeArchiverService;

    // UI Elements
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
    ObservableList<YoutubeArchiverViewBase> tableViewListSource;

    // Search Field
    boolean searchKeywordFound;
    String searchKeyword;

    @IocConstructor
    public EntityListController(YoutubeArchiverService youtubeArchiverService, YoutubeEntityService youtubeEntityService)
    {
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeArchiverService = youtubeArchiverService;

        this.searchSuggestions = FXCollections.observableArrayList();
        this.searchAutocompleteListSource = FXCollections.observableArrayList();

        this.searchSuggestions.addAll("channel", "video", "user", "filter");

        this.searchKeyword = "";
        this.searchKeywordFound = false;

        // Event Aggregator:  LoadEntityListEvent
        EventAggregator.GetEvent(LoadEntityListEvent.class)
                       .Subscribe((event) ->
        {
            Platform.runLater(() -> OnLoadEntityList(event));
        });
    }

    @FXML
    private void initialize()
    {
        // Create ObservableList<> implementation from ArrayList<> (assuming their bindings are already implemented)
        this.tableViewListSource = FXCollections.observableList(new ArrayList<>());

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
        InitializeAutocomplete();
        InitializeSearchField();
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

    private void OnLoadEntityList(EntityTreeType treeType)
    {
        switch (treeType)
        {
            case Root ->
            {}
            case Channels ->
            {
                var entities = this.youtubeEntityService.GetEntities(ChannelView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case MyChannels ->
            {
                var entities = this.youtubeEntityService.GetMyChannels();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case SubscribedChannels ->
            {
                var entities = this.youtubeEntityService.GetSubscribedChannels();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case ChannelGroups ->
            {
            }
            case Videos ->
            {
                var entities = this.youtubeEntityService.GetEntities(VideoView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case MyVideos ->
            {
                var entities = this.youtubeEntityService.GetMyVideos();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case SubscribedVideos ->
            {
                var entities = this.youtubeEntityService.GetSubscribedVideos();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case Users ->
            {
                var entities = this.youtubeEntityService.GetEntities(UserView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case MyUsers ->
            {
                var entities = this.youtubeEntityService.GetMyUsers();

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case UserGroups ->
            {
                var entities = this.youtubeEntityService.GetEntities(UserGroupView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case LiveChats ->
            {
                var entities = this.youtubeEntityService.GetEntities(LiveChatView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case Comments ->
            {
                var entities = this.youtubeEntityService.GetEntities(CommentView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case CommentsHistory ->
            {
                var entities = this.youtubeEntityService.GetEntities(CommentHistoricalView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
            case CommentsLocal ->
            {
                var entities = this.youtubeEntityService.GetEntities(LocalCommentView.class);

                this.tableViewListSource.clear();
                this.tableViewListSource.addAll(entities);
            }
        }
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

    }
}
