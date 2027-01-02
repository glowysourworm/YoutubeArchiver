package com.youtubearchiver.youtubearchiver.controller.event;

import javafx.event.Event;
import javafx.event.EventType;

public class MediaPlayerEvent extends Event
{
    // Base type for all events of this class
    public static final EventType<MediaPlayerEvent> MediaPlayerChanged = new EventType<>(javafx.event.Event.ANY, "MediaPlayerChanged");

    // Specific event subtypes
    public static final EventType<MediaPlayerEvent> VolumeChanged = new EventType<>(MediaPlayerChanged, "VolumeChanged");
    public static final EventType<MediaPlayerEvent> TimeChanged = new EventType<>(MediaPlayerChanged, "TimeChanged");
    public static final EventType<MediaPlayerEvent> StatusChanged = new EventType<>(MediaPlayerChanged, "StatusChanged");

    public final MediaPlayerEventData eventData;

    public MediaPlayerEvent(EventType<MediaPlayerEvent> eventType, MediaPlayerEventData eventData)
    {
        super(eventType);

        this.eventData = eventData;
    }
}
