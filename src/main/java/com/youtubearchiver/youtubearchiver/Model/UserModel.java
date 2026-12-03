package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeUser;
import com.youtubearchiver.youtubearchiver.DataModel.Comment;

import java.util.ArrayList;
import java.util.List;

public class UserModel extends EntityTabModelBase<YoutubeUser>
{
    public final List<Comment> comments;

    public UserModel(YoutubeUser entity, String tabName)
    {
        super(entity, tabName);

        this.comments = new ArrayList<>();
    }
}
