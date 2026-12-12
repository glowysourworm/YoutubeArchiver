package com.youtubearchiver.youtubearchiver.utility;

import javafx.application.Platform;

import java.util.function.Consumer;

public class FXApplicationHelpers
{
    private final static String PLACEHOLDER_RESOURCE_PATH = "/images/video-placeholder.jpg";
    private static final double debounceFactor = 100.0;

    /// Applies function to main thread if it was supplied on another thread.
    ///
    /// @param consumer The function to invoke
    /// @param argument The argument for the function (consumer)
    /// @param <T>      The type of argument
    public static <T> void EnsureMainThread(Consumer<T> consumer, T argument)
    {
        // This must be forwarded to the main thread
        if (!Platform.isFxApplicationThread())
        {
            Platform.runLater(() ->
            {
                consumer.accept(argument);
            });
        }
        else
            consumer.accept(argument);
    }

    /// Debounces number to reduce UI interaction noise.
    /// @param noisyNumber Any number - (typically when dragging) - may have some noise added
    /// @return A number that is rounded to a reasonable UI value (1000'ths place)
    public static double DebounceUI(double noisyNumber)
    {
        return (noisyNumber * debounceFactor) / debounceFactor;
    }

    public static String GetResourcePath(ApplicationResources resource)
    {
        switch (resource)
        {
            case VideoPlaceholderImage:
                return  PLACEHOLDER_RESOURCE_PATH;
            default:
                throw new  IllegalArgumentException("Unknown resource type: " + resource);
        }
    }
}
