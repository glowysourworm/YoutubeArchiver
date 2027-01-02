package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

/// Recursive Pane Structure:  Hosts one header element and a list of child elements (recursively)
public class CommentThreadPane extends Pane
{
    private static final String MARGIN_CONSTRAINT = "comment-thread-pane-margin";

    private CommentPane commentNode;
    private final int recursionDepth;

    private double calculatedHeight;
    private final Insets commentMargin;

    public CommentThreadPane(int recursionDepth)
    {
        this.calculatedHeight = 0.0;
        this.commentMargin = new Insets(recursionDepth == 0 ? 5 : 0,5,5,5);
        this.recursionDepth = recursionDepth;

        getStyleClass().add("comment-thread-pane");
    }

    public static void setMargin(Node child, Insets value)
    {
        if (value == null)
        {
            child.getProperties().remove(MARGIN_CONSTRAINT);
        }
        else
        {
            child.getProperties().put(MARGIN_CONSTRAINT, value);
        }
        if (child.getParent() != null)
        {
            child.getParent().requestLayout();
        }
    }
    public static Insets getMargin(Node child)
    {
        Object value = child.getProperties().get(MARGIN_CONSTRAINT);

        return (value instanceof Insets) ? (Insets) value : Insets.EMPTY;
    }

    @Override
    protected void layoutChildren()
    {
        // Indent: This is a static value (for this depth)
        var indent = this.recursionDepth > 0 ? this.commentNode.GetIndent() : 0;

        this.calculatedHeight = 0;

        // Current Comment (MARGIN ADDED HERE)
        for (Node child : getManagedChildren())
        {
            if (child instanceof CommentPane childPane)
            {
                // May affect layout calculation
                //childPane.layout();

                // Border affects the stability of the layout
                var childBorder = childPane.getBorder().getOutsets();

                // Query preferred dimensions directly
                double prefH = child.prefHeight(this.getWidth());

                // Use layoutInArea() or resizeRelocate() to position and size
                child.resizeRelocate(indent + this.commentMargin.getLeft() + childBorder.getLeft(),
                                     this.calculatedHeight + this.commentMargin.getTop() + childBorder.getTop(),
                                     this.getWidth() - indent - this.commentMargin.getRight() - this.commentMargin.getLeft() - childBorder.getRight(),
                                     prefH);

                // VBox behavior
                this.calculatedHeight += prefH + this.commentMargin.getBottom() + this.commentMargin.getTop() + childBorder.getTop() + childBorder.getBottom();
            }
        }

        // Child Comment(s) (Recursive)
        for (Node child : getManagedChildren())
        {
            // Recurse
            if (child instanceof CommentThreadPane childPane)
            {
                childPane.layoutChildren();

                // Query preferred dimensions directly
                double prefH = child.prefHeight(this.getWidth());

                // Use layoutInArea() or resizeRelocate() to position and size
                child.resizeRelocate(indent, this.calculatedHeight, this.getWidth() - indent, prefH);

                // VBox behavior
                this.calculatedHeight += prefH;
            }
        }
    }

    @Override
    protected double computePrefWidth(double height)
    {
        // Make this calculation simple
        return 300;
    }

    @Override
    protected double computePrefHeight(double width)
    {
        // Indent: This is a static value (for this depth)
        //var indent = this.recursionDepth * this.commentNode.GetIndent();

        var calculatedHeight = 0.0;

        // Current Comment (MARGIN ADDED HERE)
        for (Node child : getManagedChildren())
        {
            if (child instanceof CommentPane childPane)
            {
                // Query preferred dimensions directly
                double prefH = child.prefHeight(this.getWidth());

                var childBorder = childPane.getBorder().getOutsets();

                // VBox behavior
                calculatedHeight += prefH + this.commentMargin.getBottom() + this.commentMargin.getTop()  + childBorder.getTop() + childBorder.getBottom();
            }
        }

        // Child Comment(s) (Recursive)
        for (Node child : getManagedChildren())
        {
            // Recurse
            if (child instanceof CommentThreadPane childPane)
            {
                // Query preferred dimensions directly
                double prefH = child.prefHeight(this.getWidth());

                // VBox behavior
                calculatedHeight += prefH;
            }
        }

        return calculatedHeight;
    }

    // Recursive Set:  Triggers layout pass
    public void set(CommentModel comment)
    {
        // Current Comment
        this.commentNode = new CommentPane(comment);

        this.getChildren().clear();
        this.getChildren().add(this.commentNode);

        // Child Comments (recursive)
        for (var childComment : comment.getChildren())
        {
            var childPane = new CommentThreadPane(this.recursionDepth + 1);

            // -> Recurse
            childPane.set(childComment);

            // Child Node
            this.getChildren().add(childPane);
        }

        requestLayout();
    }

//    @Override
//    public final ObservableList<Node> getChildren()
//    {
//        throw new UnsupportedOperationException("Child nodes are not exposed. Please use addChild / removeChild");
//    }
//
//    @Override
//    public final ObservableList<Node> getChildrenUnmodifiable()
//    {
//        throw new UnsupportedOperationException("Child nodes are not exposed. Please use addChild / removeChild");
//    }
}
