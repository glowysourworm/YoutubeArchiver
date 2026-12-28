package com.youtubearchiver.youtubearchiver.ui.entity;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class EntityTreeCell extends TreeCell<EntityTreeCellData>
{
    private final EntityTreeContextMenuProvider contextMenuProvider;

    private final HBox closedIcon;
    private final HBox openIcon;

    private final FontIcon openGlyph;
    private final FontIcon closedGlyph;

    private final Color closedFill = Color.color(0, 0, 0, 0.75);
    private final Color openFill = Color.color(0, 0, 0, 0.50);
    private final Color closedFillHover = Color.color(0.5, 0.5, 0.5, 0.75);
    private final Color openFillHover = Color.color(0.8, 0.8, 0.8, 0.75);
    private final Color closedStroke = Color.color(1, 1, 1, 0.75);
    private final Color openStroke = Color.color(0.8, 0.8, 0.8, 0.75);

    private final Label textLabel;
    private final Label totalLabel;
    private final Label unreadLabel;
    private final GridPane container;

    public EntityTreeCell(final EntityTreeContextMenuProvider contextMenuProvider)
    {
        this.contextMenuProvider = contextMenuProvider;

        this.closedIcon = new HBox();
        this.openIcon = new HBox();

        // Cell Margin
        this.closedIcon.setPadding(new Insets(2));
        this.openIcon.setPadding(new Insets(2));

        this.closedGlyph = new FontIcon(FontAwesome.DATABASE);
        this.openGlyph = new FontIcon(FontAwesome.DATABASE);

        closedGlyph.setIconSize(14);
        openGlyph.setIconSize(14);

        closedGlyph.setStroke(this.closedStroke);
        openGlyph.setStroke(this.openStroke);

        closedGlyph.setFill(this.closedFill);
        openGlyph.setFill(this.openFill);

        closedGlyph.setStrokeWidth(1);
        openGlyph.setStrokeWidth(1);

        // Mouse Event Styling
        closedGlyph.setOnMouseEntered(event -> ((FontIcon)event.getTarget()).setFill(closedFillHover));
        openGlyph.setOnMouseEntered(event -> ((FontIcon)event.getTarget()).setFill(openFillHover));

        closedGlyph.setOnMouseClicked(event -> ((FontIcon)event.getTarget()).setFill(closedFillHover));
        openGlyph.setOnMouseClicked(event -> ((FontIcon)event.getTarget()).setFill(openFillHover));

        closedGlyph.setOnMouseExited(event -> ((FontIcon)event.getTarget()).setFill(closedFill));
        openGlyph.setOnMouseExited(event -> ((FontIcon)event.getTarget()).setFill(openFill));

        // Icon
        this.closedIcon.getChildren().add(closedGlyph);
        this.openIcon.getChildren().add(openGlyph);

        // Text
        this.textLabel = new Label("(Unset)");
        this.totalLabel = new Label("[0]");
        this.unreadLabel = new Label("(0)");

        this.unreadLabel.getStyleClass().add("unread");

        // Final Container
        this.container = new GridPane();

        var column1 = new ColumnConstraints();  // Name
        var column2 = new ColumnConstraints();  // Unread Count
        var column3 = new ColumnConstraints();  // (grow column)
        var column4 = new ColumnConstraints();  // Total Count

        column1.setMinWidth(0);
        column1.setMaxWidth(160);
        column2.setMinWidth(0);
        column2.setMaxWidth(100);
        column3.setMinWidth(0);
        column3.setMaxWidth(Integer.MAX_VALUE);
        column3.setHgrow(Priority.ALWAYS);
        column4.setMinWidth(0);
        column4.setMaxWidth(100);

        GridPane.setColumnIndex(this.textLabel, 0);
        GridPane.setColumnIndex(this.unreadLabel, 1);
        GridPane.setColumnIndex(this.totalLabel, 3);

        this.container.getColumnConstraints().addAll(column1, column2, column3, column4);
        this.container.getChildren().addAll(this.textLabel, this.unreadLabel, this.totalLabel);
    }

    @Override
    public void updateItem(EntityTreeCellData item, boolean empty)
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
            this.setContextMenu(null);
            this.setContextMenu(contextMenuProvider.CreateContextMenu(item.groupType));

            this.openGlyph.setIconCode(item.openIcon);
            this.closedGlyph.setIconCode(item.closedIcon);

            this.textLabel.setText(item.name);
            this.unreadLabel.setText(item.countUnread > 0 ? String.format("(%1s)", item.countUnread) : "");
            this.totalLabel.setText(String.format("[%1s]", item.countTotal));

            setGraphic(this.container);
            setDisclosureNode(null);

            var treeItem = getTreeItem();

            // Update Icon
            if (!treeItem.isLeaf())
            {
                setDisclosureNode(treeItem.isExpanded() ? this.openIcon : this.closedIcon);
            }
            else
            {
                setDisclosureNode(this.closedIcon);
            }
        }
    }
}
