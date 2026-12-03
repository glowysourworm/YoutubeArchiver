package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeChannel;
import YoutubeArchiverDatabase.Model.YoutubeVideo;
import javafx.scene.Parent;

import java.util.ArrayList;
import java.util.List;

public class ChannelModel extends DisplayDataModelBase
{
    public final List<YoutubeVideo> videos;

    public ChannelModel()
    {
        super(null, null, null);

        this.videos = new ArrayList<>();
    }


    public ChannelModel(Parent view, YoutubeChannel entity, String header, List<YoutubeVideo> videos)
    {
        super(view, entity, header);

        this.videos = videos;
    }
}
