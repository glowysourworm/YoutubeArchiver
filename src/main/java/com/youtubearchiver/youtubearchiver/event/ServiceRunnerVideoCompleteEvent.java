package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;

public class ServiceRunnerVideoCompleteEvent extends RegisterableEvent<ServiceRunnerResult<VideoView>>
{
}
