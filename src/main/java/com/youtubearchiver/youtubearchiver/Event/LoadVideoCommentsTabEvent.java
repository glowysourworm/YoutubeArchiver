package com.youtubearchiver.youtubearchiver.Event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeVideo;
import com.youtubearchiver.youtubearchiver.Model.CommentThreadModel;

public class LoadVideoCommentsTabEvent extends RegisterableEvent<CommentThreadModel<YoutubeVideo>>
{
}
