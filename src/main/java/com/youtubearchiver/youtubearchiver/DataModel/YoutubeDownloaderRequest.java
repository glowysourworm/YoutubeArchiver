package com.youtubearchiver.youtubearchiver.DataModel;

import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;

/// Data to call the YoutubeDownloaderRunner
public class YoutubeDownloaderRequest
{
    public YoutubeDownloaderRunType runType;
    public String videoId;
    public String channelId;
    public String channelName;
    public String channelUrl;
}
