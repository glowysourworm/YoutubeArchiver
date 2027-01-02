package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.CommentThreadControl;
import javafx.scene.control.ListCell;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class CommentThreadCell extends ListCell<CommentModel>
{
    CommentThreadControl control;

    private boolean initialized;
    private final FontIcon closedIcon;
    private final FontIcon openIcon;

    public CommentThreadCell()
    {
        this.closedIcon = new FontIcon(FontAwesome.PLUS_SQUARE_O);
        this.openIcon = new FontIcon(FontAwesome.MINUS_SQUARE_O);

        this.control = new CommentThreadControl();
        this.control.LoadFXML();

        setMinHeight(0);
        setMaxWidth(Double.MAX_VALUE);

        this.initialized = false;
    }
    public CommentThreadCell(CommentModel model)
    {
        this.closedIcon = new FontIcon(FontAwesome.PLUS_SQUARE_O);
        this.openIcon = new FontIcon(FontAwesome.MINUS_SQUARE_O);

        this.control = new CommentThreadControl();
        this.control.LoadFXML();
        this.control.Initialize(model);

        setGraphic(this.control);

        // Max Width Binding! (recursive)
        //this.control.prefWidthProperty().bind(this.prefWidthProperty());
        //this.control.maxWidthProperty().bind(this.maxWidthProperty());

        this.initialized = true;
    }

    @Override
    protected void updateItem(CommentModel item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);

            requestLayout();
        }
        else
        {
            if (!this.initialized)
            {
                this.control.Initialize(item);
                this.initialized = true;

                setGraphic(this.control);
            }
            else
            {
                this.control.Update(item);
            }


//            // Re-bind to the new ObservableList size
//            var listView = getListView();
//
//            // Unhook
//            //listView.prefHeightProperty().unbind();
//            listView.minHeightProperty().unbind();
//            listView.maxHeightProperty().unbind();
//
//            // Hook
//            listView.prefHeightProperty().bind(
//                    Bindings.size(listView.getChildrenUnmodifiable()).multiply(32.0).add(2.0)
//            );
//            listView.minHeightProperty().bind(listView.prefHeightProperty());
//            listView.maxHeightProperty().bind(listView.prefHeightProperty());
//
//            setPrefHeight(USE_COMPUTED_SIZE);   // Force outer cell to recalculate

            requestLayout();
        }
    }
}
