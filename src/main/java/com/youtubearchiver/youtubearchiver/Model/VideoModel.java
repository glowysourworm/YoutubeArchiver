package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.Video;
import YoutubeArchiverDatabase.Model.YoutubeComment;
import YoutubeArchiverDatabase.Model.YoutubeVideo;

import java.util.List;

public class VideoModel extends DisplayDataModelBase
{
    public final CommentsModel<Video> comments;

    public VideoModel()
    {
        super(null, null);

        this.comments = new CommentsModel<>();
    }

    public VideoModel(Video entity, String header, List<YoutubeComment> comments)
    {
        super(entity, header);

        this.comments = new CommentsModel<Video>(entity, header, comments);
    }
}
