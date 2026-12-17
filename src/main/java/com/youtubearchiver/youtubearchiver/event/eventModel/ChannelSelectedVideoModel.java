package com.youtubearchiver.youtubearchiver.event.eventModel;

import YoutubeArchiverDatabase.DatabaseModel.VideoView;

public class ChannelSelectedVideoModel
{
    public final VideoView selectedVideo;
    public final String channelModelId;

    public ChannelSelectedVideoModel(final VideoView selectedVideo, final String channelModelId)
    {
        this.selectedVideo = selectedVideo;
        this.channelModelId = channelModelId;
    }
}
