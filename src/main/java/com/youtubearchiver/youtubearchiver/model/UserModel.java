package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.database.model.UserView;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import javafx.scene.Parent;

import java.util.ArrayList;
import java.util.List;

public class UserModel extends DisplayDataModelBase<UserView>
{
    public final List<CommentModel> comments;

    public UserModel()
    {
        super( null, null);

        this.comments = new ArrayList<>();
    }

    public UserModel(Parent view, UserView entity, String header)
    {
        super(entity, header);

        this.comments = new ArrayList<>();
    }
}
