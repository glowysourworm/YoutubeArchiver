package com.youtubearchiver.youtubearchiver.ui.customControl.event;

import javafx.event.Event;
import javafx.event.EventType;

import javafx.util.Duration;

public class VideoControlEvent extends Event
{
    public static final EventType<VideoControlEvent> AnyVideoControlEvent = new EventType<>(Event.ANY, "AnyVideoControlEvent");

    // Specific event subtypes
    public static final EventType<VideoControlEvent> ChangeCurrentTime = new EventType<>(AnyVideoControlEvent, "ChangeCurrentTime");
    public static final EventType<VideoControlEvent> ChangeVolume = new EventType<>(AnyVideoControlEvent, "ChangeVolume");
    public static final EventType<VideoControlEvent> ChangeState = new EventType<>(AnyVideoControlEvent, "ChangeState");

    public static final EventType<VideoControlEvent> ToggleComments = new EventType<>(AnyVideoControlEvent, "ToggleComments");
    public static final EventType<VideoControlEvent> ToggleLiveChat = new EventType<>(AnyVideoControlEvent, "ToggleLiveChat");

    public final Duration time;
    public final double volume;
    public final boolean play;
    public final boolean stop;
    public final boolean pause;
    public final boolean showLiveChat;
    public final boolean showComments;

    private VideoControlEvent(EventType<VideoControlEvent> eventType,
                              Duration time,
                              double volume,
                              boolean play,
                              boolean stop,
                              boolean pause,
                              boolean showComments,
                              boolean showLiveChat)
    {
        super(eventType);

        this.time = time;
        this.volume = volume;
        this.play = play;
        this.stop = stop;
        this.pause = pause;
        this.showLiveChat = showLiveChat;
        this.showComments = showComments;
    }
    public static VideoControlEvent ChangeTime(Duration time)
    {
        return new VideoControlEvent(ChangeCurrentTime, time, 0, false, false, false, false, false);
    }
    public static VideoControlEvent ChangeVolume(double volume)
    {
        return new VideoControlEvent(ChangeVolume, Duration.ZERO, volume, false, false, false, false, false);
    }
    public static VideoControlEvent ChangeState(boolean play, boolean stop, boolean pause)
    {
        return new VideoControlEvent(ChangeState, Duration.ZERO, 0, play, stop, pause, false, false);
    }
    public static VideoControlEvent ToggleComments(boolean showComments)
    {
        return new VideoControlEvent(ToggleComments, Duration.ZERO, 0, false, false, false, showComments, false);
    }
    public static VideoControlEvent ToggleLiveChat(boolean showLiveChat)
    {
        return new VideoControlEvent(ToggleLiveChat, Duration.ZERO, 0, false, false, false, false, showLiveChat);
    }
}
