package com.youtubearchiver.youtubearchiver.ui.customControl;

import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.ui.CommentPane;
import com.youtubearchiver.youtubearchiver.ui.CommentThreadCell;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.beans.Observable;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;

/// Custom control for one thread (entry) of a full comment thread. Each entry is a separate
/// tree view of comments.
public class CommentThreadControl extends AnchorPane implements ICustomControl<CommentModel>
{
    @FXML GridPane container;
    @FXML Label header;
    @FXML CommentPane replyList;

    // Comment Thread:  This contains the tree of comments for the thread. The hierarchy is
    //                  flattened below.. from the SINGLE comment (thread) passed into Initialize()
    //
    //ObservableList<CommentModel> replies;
    ArrayList<CommentModel> replies;

    // Remove Replies (if empty!)
    boolean replyListRemoved;

    public CommentThreadControl()
    {
        //this.replies = FXCollections.observableArrayList();
        this.replies = new ArrayList<>();
        this.replyListRemoved = false;
    }

    @FXML
    public void initialize()
    {
        // Recursion will occur in the cell factory. Each child element will be another
        // CommentThreadControl instance.
        //this.replyList.setCellFactory(_ -> new CommentThreadCell());
        //this.replyList.setItems(this.replies);

        //this.replyList.setMaxHeight(Region.USE_PREF_SIZE);
    }

    private void reinitialize(CommentModel model)
    {
        // -> Header
        this.header.setText(model.text);
        this.header.setWrapText(true);

        // -> Responses
        this.replies.clear();
        this.replies.addAll(model.getChildren());

        // List View UI
        this.replyList.getChildren().clear();

        for (CommentModel commentModel : model.getChildren())
        {
            // Comment Thread Cell:  There are typically used for a ListView
            var listItem =  new CommentThreadCell(commentModel);
            //listItem.prefWidthProperty().bind(this.widthProperty());
            //listItem.layoutBoundsProperty().addListener(this::OnReplyBoundsChanged);

            this.replyList.getChildren().add(listItem);

            // -> Recurse (happens in the CommentThreadCell constructor)
        }

        this.requestLayout();

        // EMPTY! HIDE LIST! Otherwise, the virtual sizing will be unruly...
        if (model.getChildren().isEmpty() && !this.replyListRemoved)
        {
            this.container.getChildren().remove(this.replyList);
            this.replyListRemoved = true;
        }
        else if (!model.getChildren().isEmpty() && this.replyListRemoved)
        {
            this.container.getChildren().add(this.replyList);
            this.replyListRemoved = false;
        }
    }

    // <- Child Listener
    private void OnReplyBoundsChanged(Observable observable)
    {
//        var calculatedHeight = this.replyList
//                                   .getChildren()
//                                   .stream()
//                                   .mapToDouble(item -> item.)
//                                   .sum();
//
//        this.replyList.setPrefHeight(calculatedHeight);
    }

    // -> Reply List VBox Listener
    private void OnReplyListBoundsChanged(Observable observable)
    {
        // Procedure:  We need to control the recursive bounds layout
        //             using a listener
        //
        for (var child : this.replyList.getChildren())
        {
            // Stretch Width
            //child.resize(this.replyList.getWidth(),child.getLayoutBounds().getHeight());
            child.prefWidth(this.replyList.getWidth());
        }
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
        reinitialize(model);
    }
    @Override
    public void Update(CommentModel model)
    {
        reinitialize(model);
    }

    @Override
    public void Dispose()
    {

    }
}
