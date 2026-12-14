package com.youtubearchiver.youtubearchiver.ui;

import javafx.util.StringConverter;

import java.time.Duration;

public class DurationStringConverter extends StringConverter<Duration>
{
    public final Duration min;
    public final Duration max;
    public final Duration initial;
    public final Duration step;

    public DurationStringConverter( Duration min, Duration max, Duration initial, Duration step)
    {
        this.min = min;
        this.max = max;
        this.initial = initial;
        this.step = step;

    }

    @Override
    public String toString(Duration duration)
    {
        if (duration == null)
            return "00:00:00";

        long totalSeconds = duration.getSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    @Override
    public Duration fromString(String text)
    {
        if (text == null || text.isBlank())
            return this.initial;

        String[] parts = text.trim()
                             .split(":");
        try
        {
            long hours = 0, minutes = 0, seconds = 0;
            if (parts.length == 3)
            {
                hours = Long.parseLong(parts[0]);
                minutes = Long.parseLong(parts[1]);
                seconds = Long.parseLong(parts[2]);
            }
            else if (parts.length == 2)
            {
                minutes = Long.parseLong(parts[0]);
                seconds = Long.parseLong(parts[1]);
            }
            else if (parts.length == 1)
            {
                seconds = Long.parseLong(parts[0]);
            }
            else
            {
                return initial;
            }
            Duration parsed = Duration.ofHours(hours)
                                      .plusMinutes(minutes)
                                      .plusSeconds(seconds);

            if (parsed.compareTo(min) < 0)
                return min;

            if (parsed.compareTo(max) > 0)
                return max;

            return parsed;
        }
        catch (NumberFormatException e)
        {
            return this.initial;
        }
    }
}
