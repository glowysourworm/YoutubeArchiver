package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.Video;
import YoutubeArchiverDatabase.Model.YoutubeChannel;

import java.util.ArrayList;
import java.util.List;

public class ChannelModel extends DisplayDataModelBase
{
    public final List<Video> videos;

    public ChannelModel()
    {
        super(null, null);

        this.videos = new ArrayList<>();
    }


    public ChannelModel(YoutubeChannel entity, String header, List<Video> videos)
    {
        super(entity, header);

        this.videos = videos;
    }
}
