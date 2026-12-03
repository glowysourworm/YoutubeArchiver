package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeComment;
import YoutubeArchiverDatabase.Model.YoutubeVideo;

import java.util.List;

public class VideoModel extends EntityTabModelBase<YoutubeVideo>
{
    public final CommentsModel comments;

    public VideoModel(YoutubeVideo entity, String tabName, List<YoutubeComment> comments)
    {
        super(entity, tabName);

        this.comments = new CommentsModel(comments);
    }
}
