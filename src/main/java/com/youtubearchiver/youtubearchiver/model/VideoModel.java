package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.database.model.CommentView;
import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.database.model.YoutubeChat;

import java.util.ArrayList;
import java.util.List;

public class VideoModel extends DisplayDataModelBase<VideoView>
{
    public final CommentThreadModel<VideoView> comments;
    public final List<YoutubeChat> liveChat;

    public VideoModel()
    {
        super(null, null);

        this.comments = new CommentThreadModel<>();
        this.liveChat = new ArrayList<>();
    }

    public VideoModel(VideoView entity, String header, List<CommentView> comments, List<YoutubeChat> liveChat)
    {
        super(entity, header);

        this.comments = new CommentThreadModel<VideoView>(entity, header, comments);
        this.liveChat = liveChat;
    }
}
