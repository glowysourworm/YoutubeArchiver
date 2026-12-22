package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.DatabaseModel.CommentView;
import YoutubeArchiverDatabase.DatabaseModel.UserView;

import java.util.List;

public class CommentThreadModelUser extends CommentThreadModel<UserView>
{
    public CommentThreadModelUser(UserView user, List<CommentView> comments)
    {
        super(user, user.name, comments);
    }
}
