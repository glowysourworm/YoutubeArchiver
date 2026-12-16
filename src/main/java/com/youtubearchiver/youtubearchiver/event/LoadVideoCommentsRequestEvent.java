package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeVideo;
import com.youtubearchiver.youtubearchiver.model.CommentThreadModel;

public class LoadVideoCommentsRequestEvent extends RegisterableEvent<CommentThreadModel<YoutubeVideo>>
{
}
