package com.youtubearchiver.youtubearchiver.Event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeUser;
import com.youtubearchiver.youtubearchiver.Model.CommentThreadModel;

public class LoadUserCommentsTabEvent  extends RegisterableEvent<CommentThreadModel<YoutubeUser>>
{
}
