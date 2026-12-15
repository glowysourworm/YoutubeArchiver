package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Event.RegisterableEvent;

/// Event that signals that the user wishes to load an entity list of the specified type
public class LoadEntityListEvent extends RegisterableEvent<Class<? extends YoutubeArchiverViewBase>>
{
}
