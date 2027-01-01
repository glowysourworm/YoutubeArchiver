package com.youtubearchiver.youtubearchiver.controller.comment;

import YoutubeArchiverDatabase.database.model.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.CommentThreadModel;
import com.youtubearchiver.youtubearchiver.ui.CommentThreadListCell;
import com.youtubearchiver.youtubearchiver.ui.SearchTextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;

public class CommentThreadController implements IYoutubeArchiverController
{
    @FXML GridPane container;
    @FXML SearchTextField searchField;
    @FXML Button searchButton;
    @FXML ListView<CommentModel> commentThreadList;

    ObservableList<CommentModel> commentListSource;

    public CommentThreadController()
    {
        this.commentListSource = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize()
    {
        this.commentThreadList.setCellFactory(item -> new CommentThreadListCell());
        this.commentThreadList.setItems(this.commentListSource);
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

    @Override
    public void Dispose()
    {

    }
}
