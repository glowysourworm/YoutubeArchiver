package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;

public class ServiceRunnerChannelCompleteEvent extends RegisterableEvent<ServiceRunnerResult<ChannelView>>
{

}
