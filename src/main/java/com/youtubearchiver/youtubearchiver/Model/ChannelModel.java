package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;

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
