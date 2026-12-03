package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeChannel;
import YoutubeArchiverDatabase.Model.YoutubeVideo;

import java.util.List;

public class ChannelModel extends EntityTabModelBase<YoutubeChannel>
{
    public final List<YoutubeVideo> videos;

    public ChannelModel(YoutubeChannel entity, String tabName, List<YoutubeVideo> videos)
    {
        super(entity, tabName);

        this.videos = videos;
    }
}
