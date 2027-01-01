package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.CommentThreadControl;
import javafx.scene.control.ListCell;
import javafx.scene.layout.Region;

public class CommentThreadListCell extends ListCell<CommentModel>
{
    CommentThreadControl control;
    boolean initialized;

    public CommentThreadListCell()
    {
        this.control = new CommentThreadControl();
        this.control.LoadFXML();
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
            // Comment Thread Control:  Custom control for hosting an entire
            //                          comment tree view.
            //
            if (!this.initialized)
            {
                // Build Tree
                this.control.Initialize(item);
                this.initialized = true;

                this.control.setMaxHeight(Region.USE_COMPUTED_SIZE);
                this.control.requestLayout();

                setGraphic(this.control);
            }
        }
    }
}
