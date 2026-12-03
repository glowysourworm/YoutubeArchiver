package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeComment;
import YoutubeArchiverDatabase.Model.YoutubeVideo;
import javafx.scene.Parent;

import java.util.List;

public class VideoModel extends DisplayDataModelBase
{
    public final CommentsModel<YoutubeVideo> comments;

    public VideoModel()
    {
        super(null, null, null);

        this.comments = new CommentsModel<>();
    }

    public VideoModel(Parent view, YoutubeVideo entity, String header, List<YoutubeComment> comments)
    {
        super(view, entity, header);

        this.comments = new CommentsModel<YoutubeVideo>(view, entity, header, comments);
    }
}
