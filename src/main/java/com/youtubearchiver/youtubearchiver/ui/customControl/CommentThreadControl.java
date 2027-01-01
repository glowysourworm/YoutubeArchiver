package com.youtubearchiver.youtubearchiver.ui.customControl;

import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.ui.CommentTreeCell;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

/// Custom control for one thread (entry) of a full comment thread. Each entry is a separate
/// tree view of comments.
public class CommentThreadControl extends AnchorPane implements ICustomControl<CommentModel>
{
    @FXML public TreeView<CommentModel> treeView;

    public CommentThreadControl()
    {

    }

    @Override
    public void LoadFXML()
    {
        var loader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.CommentThreadControlView));

        loader.setRoot(this);
        loader.setController(this);

        try
        {
            loader.load();
        }
        catch (IOException exception)
        {
            throw new RuntimeException(exception);
        }
    }
    @Override
    public void Initialize(CommentModel model)
    {
        this.treeView.setCellFactory(_ -> new CommentTreeCell());

        // Comment Thread:  Parent (should be null here); Root; Children
        var root = new TreeItem<CommentModel>(model);

        // Set root for the thread
        this.treeView.setRoot(root);

        // Recursively add child items
        AddChildrenRecurse(root, model);
    }
    @Override
    public void Update(CommentModel model)
    {

    }

    private void AddChildrenRecurse(TreeItem<CommentModel> treeItem, CommentModel comment)
    {
        for (var childComment : comment.getChildren())
        {
            // Child Item
            var childItem = new TreeItem<CommentModel>(childComment);

            // Add Branch / Leaf
            treeItem.getChildren().add(childItem);

            // -> Recurse
            AddChildrenRecurse(childItem, childComment);
        }
    }

    @Override
    public void Dispose()
    {

    }
}
