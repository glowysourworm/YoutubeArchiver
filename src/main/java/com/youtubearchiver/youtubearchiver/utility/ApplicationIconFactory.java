package com.youtubearchiver.youtubearchiver.utility;

import YoutubeArchiverDatabase.database.model.*;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class ApplicationIconFactory
{
    public static Image GetFontIconImage(FontAwesome glyph)
    {
        // 1. Create and configure the FontIcon
        FontIcon icon = new FontIcon(glyph);
        icon.setIconSize(12);
        icon.setIconColor(Color.LIGHTGRAY);

        // 2. Set transparent background so the image doesn't have a white box
        var params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);

        // 3. Take a snapshot (WritableImage is a subclass of Image)
        return icon.snapshot(params, null);
    }
    public static <T extends YoutubeArchiverViewBase> FontIcon GetFontIcon(Class<T> entityType)
    {
        FontIcon result = null;

        if (entityType == ChannelView.class)
        {
            result = new FontIcon(FontAwesome.TELEVISION);
        }
        else if (entityType == VideoView.class)
        {
            result = new FontIcon(FontAwesome.YOUTUBE_PLAY);
        }
        else if (entityType == UserView.class)
        {
            result = new FontIcon(FontAwesome.USER);
        }
        else if (entityType == LiveChatView.class)
        {
            result = new FontIcon(FontAwesome.COMMENTS_O);
        }
        else if (entityType == CommentView.class)
        {
            result = new FontIcon(FontAwesome.COMMENT_O);
        }
        else
            throw new IllegalArgumentException("Unhandled entity type: " + entityType.getSimpleName());

        return result;
    }
}
