package com.youtubearchiver.youtubearchiver.Event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.Utility.UtilityModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import com.youtubearchiver.youtubearchiver.DataModel.YoutubeDownloaderResponse;

public class YoutubeVideoLiveChatCompleteEvent extends RegisterableEvent<YoutubeDownloaderResponse<YoutubeLiveChat>>
{
}
