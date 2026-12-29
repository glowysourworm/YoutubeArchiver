package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import com.youtubearchiver.youtubearchiver.ui.entity.EntitySearchEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Popup;

public class SearchTextField extends StackPane
{
    private final TextField searchInputField;
    private final TextField searchGhostField;

    // Autocomplete
    private final Popup searchAutocomplete;
    private final ListView<YoutubeArchiverViewBase> searchAutocompleteList;

    // Data Source(s)
    ObservableList<String> searchSuggestions;
    ObservableList<YoutubeArchiverViewBase> searchAutocompleteListSource;

    // Search Field
    boolean searchKeywordFound;
    String searchKeyword;

    public SearchTextField()
    {
        // Search Input
        this.searchInputField = new TextField();
        this.searchGhostField = new TextField();

        this.searchKeywordFound = false;
        this.searchKeyword = "";

        // Autocomplete
        this.searchAutocompleteList = new ListView<>();
        this.searchAutocomplete = new Popup();

        this.searchSuggestions = FXCollections.observableArrayList();
        this.searchAutocompleteListSource = FXCollections.observableArrayList();

        this.searchSuggestions.addAll("channel", "video", "user", "filter");

        // Background field for the ghost hint
        this.searchGhostField.setEditable(false);
        this.searchGhostField.setFocusTraversable(false);
        this.searchGhostField.setStyle("-fx-text-fill: lightgray;");
        this.searchGhostField.getStyleClass().add("text-field");
        this.searchGhostField.getStyleClass().add("ghost-text");

        // Foreground field where the user actually types
        this.searchInputField.getStyleClass().add("text-field");
        this.searchInputField.getStyleClass().add("input-text");
        this.searchInputField.setStyle("-fx-background-color: transparent;");

        getStyleClass().add("search-text-field");

        InitializeSearchField();
        InitializeAutocomplete();

        getChildren().addAll(this.searchGhostField, this.searchInputField);

        layoutBoundsProperty().addListener((observable, oldValue, newValue) ->
        {
            this.searchInputField.resize(newValue.getWidth(),  newValue.getHeight());
            this.searchGhostField.resize(newValue.getWidth(),  newValue.getHeight());
        });
    }

    public String GetText()
    {
        return this.searchInputField.getText();
    }

    private void InitializeSearchField()
    {
        // Update ghost hint dynamically as user types
        this.searchInputField.setOnKeyTyped(this::OnKeyTyped);

        // Accept hint when pressing TAB or RIGHT arrow
        this.searchInputField.setOnKeyPressed(this::OnKeyPressed);
    }

    private void InitializeAutocomplete()
    {
        this.searchAutocomplete
                .getContent()
                .add(this.searchAutocompleteList);

        this.searchAutocomplete.setAutoHide(true);

        this.searchAutocompleteList.setItems(this.searchAutocompleteListSource);
        this.searchAutocompleteList.setCellFactory(callback -> new YoutubeAutocompleteListCell());
    }

    // Accept hint when pressing TAB or RIGHT arrow
    private void OnKeyPressed(KeyEvent event)
    {
        if ((event.getCode() == KeyCode.TAB ||
             event.getCode() == KeyCode.RIGHT) &&
            !this.searchGhostField.getText().isEmpty())
        {
            this.searchInputField.setText(this.searchGhostField.getText());
            this.searchInputField.positionCaret(this.searchInputField.getText().length());
            event.consume();
        }
    }

    // Choose whether or not to show ghost text
    private void OnKeyTyped(KeyEvent event)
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

            // -> Entity Search Event (empty text)
            fireEvent(new EntitySearchEvent(EntitySearchEvent.TextEntered, this.searchInputField.getText(), false));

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

        // -> Entity Search Event
        fireEvent(new EntitySearchEvent(EntitySearchEvent.TextEntered, this.searchInputField.getText(), false));
    }
}
