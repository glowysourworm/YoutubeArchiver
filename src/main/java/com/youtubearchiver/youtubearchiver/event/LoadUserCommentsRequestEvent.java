package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeUser;
import com.youtubearchiver.youtubearchiver.model.CommentThreadModel;

public class LoadUserCommentsRequestEvent extends RegisterableEvent<CommentThreadModel<YoutubeUser>>
{
}
