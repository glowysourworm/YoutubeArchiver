package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.VideoView;
import YoutubeArchiverDatabase.Model.YoutubeChannel;

import java.util.ArrayList;
import java.util.List;

public class ChannelModel extends DisplayDataModelBase
{
    public final List<VideoView> videos;

    public ChannelModel()
    {
        super(null, null);

        this.videos = new ArrayList<>();
    }


    public ChannelModel(YoutubeChannel entity, String header, List<VideoView> videos)
    {
        super(entity, header);

        this.videos = videos;
    }
}
