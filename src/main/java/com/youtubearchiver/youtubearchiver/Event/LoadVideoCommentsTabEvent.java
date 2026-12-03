package com.youtubearchiver.youtubearchiver.Event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.Model.YoutubeVideo;
import com.youtubearchiver.youtubearchiver.Model.CommentsModel;

public class LoadVideoCommentsTabEvent extends RegisterableEvent<CommentsModel<YoutubeVideo>>
{
}
