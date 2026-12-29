package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.VideoView;

import java.util.ArrayList;
import java.util.List;

public class ChannelModel extends DisplayDataModelBase<ChannelView>
{
    public final List<VideoView> videos;

    public ChannelModel()
    {
        super(null, null);

        this.videos = new ArrayList<>();
    }


    public ChannelModel(ChannelView entity, String header, List<VideoView> videos)
    {
        super(entity, header);

        this.videos = videos;
    }
}
