package com.youtubearchiver.youtubearchiver.utility;

import YoutubeArchiverDatabase.DatabaseModel.*;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class ApplicationIconFactory
{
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
        else if (entityType == CommentHistoricalView.class)
        {
            result = new FontIcon(FontAwesome.COMMENTING_O);
        }
        else if (entityType == LocalCommentView.class)
        {
            result = new FontIcon(FontAwesome.FILE_O);
        }
        else
            throw new IllegalArgumentException("Unhandled entity type: " + entityType.getSimpleName());

        return result;
    }
}
