package com.youtubearchiver.youtubearchiver.ui.entity;

import javafx.event.Event;
import javafx.event.EventType;

public class EntitySearchEvent extends Event
{
    // Base type for all events of this class
    public static final EventType<EntitySearchEvent> TextEntered = new EventType<>(Event.ANY, "TextEntered");

    // Specific event subtype
    public static final EventType<EntitySearchEvent> TextCommitted = new EventType<>(TextEntered, "TextCommitted");

    private final String currentText;
    private final boolean queueAutoComplete;

    public EntitySearchEvent(EventType<EntitySearchEvent> eventType, String currentText, boolean queueAutoComplete)
    {
        super(eventType);
        this.currentText = currentText;
        this.queueAutoComplete = queueAutoComplete;
    }

    public String getcurrentText()
    {
        return this.currentText;
    }

    public boolean getQueueAutoComplete()
    {
        return this.queueAutoComplete;
    }
}
