package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.database.model.CommentView;
import YoutubeArchiverDatabase.database.model.LiveChatView;
import YoutubeArchiverDatabase.database.model.VideoView;

import java.util.ArrayList;
import java.util.List;

public class VideoModel extends DisplayDataModelBase<VideoView>
{
    public final CommentThreadModel<VideoView> comments;
    public final List<LiveChatView> liveChat;

    public VideoModel()
    {
        super(null, null);

        this.comments = new CommentThreadModel<>();
        this.liveChat = new ArrayList<>();
    }

    public VideoModel(VideoView entity, String header, List<CommentView> comments, List<LiveChatView> liveChat)
    {
        super(entity, header);

        this.comments = new CommentThreadModel<VideoView>(entity, header, comments);
        this.liveChat = liveChat;
    }
}
