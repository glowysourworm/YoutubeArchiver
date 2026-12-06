package com.youtubearchiver.youtubearchiver.Utility;

import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import com.youtubearchiver.youtubearchiver.MainApplication;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

import java.util.MissingResourceException;

public class FXImageFactory
{
    /// Creates a lazy-loaded image; handles default image; and sizes the result to the specified width and height (with preserved
    /// aspect ratio). NOTE:  The only caveat is for missing local resources. It is expected that those are all accounted for in the code.
    /// @param resourceUrl Local / Web Url (or path) to resource
    /// @param isLocal Specifies that the Url is a local resource path
    /// @param defaultToLocal Defaults to a local WritableImage (otherwise would've returned null)
    /// @param width Width of image
    /// @param height Height of image
    /// @return Image, default, or null depending on specified options.
    public static Image GetImage(String resourceUrl, boolean isLocal, boolean defaultToLocal, int width, int height)
    {
        Image image = null;

        if (isLocal)
        {
            image = GetImageResource(resourceUrl, width, height);
        }
        else
        {
            image = GetWebImage(resourceUrl, width, height);
        }

        if (image == null && defaultToLocal)
            return new WritableImage(width, height);

        return image;
    }

    /// Returns image resource for specified enumerated resource (image)
    /// @param resource Enumerated resource image
    /// @param width desired width
    /// @param height desired height
    /// @return New image with lazy loading set to the specified dimensions
    public static Image GetImageResource(ApplicationResources resource, int width, int height)
    {
        return GetImageResource(FXApplicationHelpers.GetResourcePath(resource), width, height);
    }

    private static Image GetImageResource(String resourceUrl, int width, int height) throws MissingResourceException
    {
        try
        {
            var stream = MainApplication.class.getResourceAsStream(resourceUrl);

            if (stream != null)
            {
                return new Image(stream, width, height, true, true, true);
            }
            else
                throw new MissingResourceException("Missing package resource", MainApplication.class.getName(), resourceUrl);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Cannot find image resource:  " + resourceUrl, e));
            return null;
        }
    }

    private static Image GetWebImage(String url, int width, int height)
    {
        try
        {
            return new Image(url, width, height, true, true, true);
        }
        catch ( Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error loading web image:  " + url, e));
            return null;
        }
    }
}
