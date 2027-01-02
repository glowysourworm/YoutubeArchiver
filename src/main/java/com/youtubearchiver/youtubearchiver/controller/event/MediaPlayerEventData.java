package com.youtubearchiver.youtubearchiver.controller.event;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

public class MediaPlayerEventData
{
    public final Media media;
    public final Duration currentTime;
    public final Duration totalTime;
    public final MediaPlayer.Status mediaStatus;
    public final double volume;

    public MediaPlayerEventData(Media media,
                                Duration currentTime,
                                Duration totalTime,
                                MediaPlayer.Status mediaStatus,
                                double volume)
    {
        this.media = media;
        this.currentTime = currentTime;
        this.totalTime = totalTime;
        this.mediaStatus = mediaStatus;
        this.volume = volume;
    }
}
