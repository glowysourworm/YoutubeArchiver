package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityGroupTypes;

/// Event that signals that the user wishes to load an entity list of the specified type
public class LoadEntityListEvent extends RegisterableEvent<EntityGroupTypes>
{
}
