package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeUser;
import com.youtubearchiver.youtubearchiver.DataModel.CommentModel;
import javafx.scene.Parent;

import java.util.ArrayList;
import java.util.List;

public class UserModel extends DisplayDataModelBase
{
    public final List<CommentModel> comments;

    public UserModel()
    {
        super( null, null);

        this.comments = new ArrayList<>();
    }

    public UserModel(Parent view, YoutubeUser entity, String header)
    {
        super(entity, header);

        this.comments = new ArrayList<>();
    }
}
