package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class CommentThreadListCell extends ListCell<CommentModel>
{
    CommentThreadPane control;
    Label text;

    private boolean initialized;
    private final FontIcon closedIcon;
    private final FontIcon openIcon;

    public CommentThreadListCell()
    {
        this.closedIcon = new FontIcon(FontAwesome.PLUS_SQUARE_O);
        this.openIcon = new FontIcon(FontAwesome.MINUS_SQUARE_O);

        this.control = new CommentThreadPane(0);
        this.text = new Label();
        //this.control.LoadFXML();

        // Max Width Binding! (recursive)
        //this.control.prefWidthProperty().bind(this.prefWidthProperty());

        //this.control.maxWidthProperty().bind(this.maxWidthProperty());

        //setGraphic(this.text);


        this.initialized = false;

        // Leave all the styling to the CSS
        setPadding(new Insets(0));

        getStyleClass().add("comment-thread-list-cell");
    }

    @Override
    protected void updateItem(CommentModel item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            setGraphic(null);
            this.control.set(item);
            setGraphic(this.control);
        }
    }
}
