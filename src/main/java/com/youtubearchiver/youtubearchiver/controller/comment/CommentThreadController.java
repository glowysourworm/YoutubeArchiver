package com.youtubearchiver.youtubearchiver.controller.comment;

import YoutubeArchiverDatabase.database.model.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.CommentThreadModel;
import com.youtubearchiver.youtubearchiver.ui.CommentThreadListCell;
import com.youtubearchiver.youtubearchiver.ui.SearchTextField;
import com.youtubearchiver.youtubearchiver.ui.entity.EntitySearchEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.util.Locale;

public class CommentThreadController implements IYoutubeArchiverController
{
    @FXML AnchorPane layoutRoot;
    @FXML GridPane container;
    @FXML SearchTextField searchField;
    @FXML Button searchButton;
    @FXML ListView<CommentModel> commentThreadList;

    ObservableList<CommentModel> commentListSource;
    FilteredList<CommentModel> commentsFiltered;

    public CommentThreadController()
    {
        this.commentListSource = FXCollections.observableArrayList();
        this.commentsFiltered = new FilteredList<>(this.commentListSource,item -> true);
    }

    @FXML
    public void initialize()
    {
        this.commentThreadList.setCellFactory(item -> new CommentThreadListCell());
        this.commentThreadList.setItems(this.commentsFiltered);
        this.commentThreadList.setPlaceholder(new Label("No Comments"));

        this.searchField.addEventHandler(EntitySearchEvent.TextEntered, this::OnSearchComments);
    }

    @Override
    public void Initialize(Object model)
    {
        var dataModel = (CommentThreadModel<VideoView>)model;

        this.commentListSource.clear();
        this.commentListSource.addAll(dataModel.rootComments.values());
    }
    @Override
    public void ReInitializeData()
    {

    }
    @Override
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {

    }
    @Override
    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {

    }

    public void OnSearchClicked(ActionEvent actionEvent)
    {

    }

    private void OnSearchComments(EntitySearchEvent event)
    {
        ApplySearch(event.getcurrentText());
    }

    private void ApplySearch(String text)
    {
        this.commentsFiltered.setPredicate(comment ->
        {
            if (text == null || text.isBlank())
                return true;

            return ApplySearchRecurse(comment,text);
        });

        this.commentThreadList.requestLayout();
        this.layoutRoot.requestLayout();
    }

    private boolean ApplySearchRecurse(CommentModel comment, String searchText)
    {
        if (comment.text.toLowerCase(Locale.ROOT).contains(searchText))
            return true;

        for (var child : comment.getChildren())
        {
            if (ApplySearchRecurse(child, searchText))
                return true;
        }

        return false;
    }

    @Override
    public void Dispose()
    {

    }
}
