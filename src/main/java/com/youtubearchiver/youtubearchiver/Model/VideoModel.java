package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.Video;
import YoutubeArchiverDatabase.Model.YoutubeChat;
import YoutubeArchiverDatabase.Model.YoutubeComment;

import java.util.ArrayList;
import java.util.List;

public class VideoModel extends DisplayDataModelBase
{
    public final CommentsModel<Video> comments;
    public final List<YoutubeChat> liveChat;

    public VideoModel()
    {
        super(null, null);

        this.comments = new CommentsModel<>();
        this.liveChat = new ArrayList<>();
    }

    public VideoModel(Video entity, String header, List<YoutubeComment> comments, List<YoutubeChat> liveChat)
    {
        super(entity, header);

        this.comments = new CommentsModel<Video>(entity, header, comments);
        this.liveChat = liveChat;
    }
}
