package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import javafx.scene.control.TreeCell;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class CommentTreeCell extends TreeCell<CommentModel>
{
    private final FontIcon closedIcon;
    private final FontIcon openIcon;

    public CommentTreeCell()
    {
        this.closedIcon = new FontIcon(FontAwesome.PLUS_SQUARE_O);
        this.openIcon = new FontIcon(FontAwesome.MINUS_SQUARE_O);
    }
    public CommentTreeCell(CommentModel model)
    {
        this.closedIcon = new FontIcon(FontAwesome.PLUS_SQUARE_O);
        this.openIcon = new FontIcon(FontAwesome.MINUS_SQUARE_O);

        setText(model.text);
    }

    @Override
    protected void updateItem(CommentModel item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
            setDisclosureNode(null);
        }
        else
        {
            setText(item.text);

            if (!getTreeItem().isLeaf())
            {
                setDisclosureNode(getTreeItem().isExpanded() ? openIcon : closedIcon);
            }
            else
            {
                setDisclosureNode(null);
            }
        }
    }
}
