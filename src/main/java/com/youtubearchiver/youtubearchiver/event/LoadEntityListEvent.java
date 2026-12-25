package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeType;

/// Event that signals that the user wishes to load an entity list of the specified type
public class LoadEntityListEvent extends RegisterableEvent<EntityTreeType>
{
}
