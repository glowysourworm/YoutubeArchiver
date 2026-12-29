package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.database.model.CommentView;
import YoutubeArchiverDatabase.database.model.UserView;

import java.util.List;

public class CommentThreadModelUser extends CommentThreadModel<UserView>
{
    public CommentThreadModelUser(UserView user, List<CommentView> comments)
    {
        super(user, user.name, comments);
    }
}
