package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.database.model.CommentView;
import YoutubeArchiverDatabase.database.model.UserView;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import com.youtubearchiver.youtubearchiver.utility.ApplicationIconFactory;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.HashMap;

public enum EntityContextMenuAction
{
    ViewLocal(0),
    ViewOnline(1),

    // Comments
    ViewThreadLocal(2),
    ViewThreadOnline(3),
    ViewCommentHistory(4),
    ViewUsersComments(5),
    ViewRelatedVideo(6),

    // Local Comments
    ViewLocalComments(7),
    AddLocalComments(8),

    // Groups
    AddToGroup(9),
    RemoveFromGroup(10),

    // Tracking
    MarkImportant(11),
    MarkSuspicious(12),
    MarkMalicious(13),

    // Update / Delete
    Update(14),
    Delete(15);

    private final int value;
    private static final HashMap<Integer, EntityContextMenuAction> valueMap;

    static
    {
        valueMap = new HashMap<>();

        for (var item : EntityContextMenuAction.values())
        {
            valueMap.put(item.value, item);
        }
    }

    private EntityContextMenuAction(int value)
    {
        this.value = value;
    }

    public int getValue()
    {
        return this.value;
    }

    public <T extends YoutubeArchiverViewBase> String getName(Class<T> entityType)
    {
        switch (this.value)
        {
            case 0: return String.format("View %s", FXHeaderFactory.GetEntityShortName(entityType));
            case 1: return String.format("View %s (online)",  FXHeaderFactory.GetEntityShortName(entityType));
            case 2: return "View Thread (local)";
            case 3: return "View Thread (online)";
            case 4: return "View Comment History";
            case 5: return "View User's Comments";
            case 6: return "View Video's Comments";
            case 7: return "View Comments (local)";
            case 8: return "Add Comments (local)";
            case 9: return "Add to Group";
            case 10: return "Remove from Group";
            case 11: return "Mark Important";
            case 12: return "Mark Suspicious";
            case 13: return "Mark Malicious";
            case 14: return "Update";
            case 15: return "Delete";
            default:
                return "(ERROR)";
        }
    }

    /// Returns true if the context menu should have the provided option given the input parameters
    /// @param entityType Type of entity
    /// @param singleSelection Single / Multiple number of selected items from the collection's view
    public <T extends YoutubeArchiverViewBase> boolean hasOption(Class<T> entityType, boolean singleSelection)
    {
        EntityContextMenuAction action = valueMap.get(this.value);

        switch (action)
        {
            case ViewLocal:
                return singleSelection;
            case ViewOnline:
                return singleSelection && (entityType != UserView.class);
            case Update:
                return (entityType != UserView.class);
            case ViewLocalComments:
            case AddLocalComments:
                return singleSelection;
            case AddToGroup:
            case RemoveFromGroup:
            case MarkSuspicious:
            case MarkMalicious:
                return true;
            case MarkImportant:
            case Delete:
                return true;

            case ViewThreadLocal:
            case ViewThreadOnline:
            case ViewCommentHistory:
            case ViewUsersComments:
            case ViewRelatedVideo:
                return singleSelection && entityType == CommentView.class;
            default:
                throw new IllegalArgumentException("Unhandled entity context menu action type:  " + action.toString());
        }
    }
    public <T extends YoutubeArchiverViewBase> FontIcon getIcon(Class<T> entityType)
    {
        EntityContextMenuAction action =  valueMap.get(this.value);

        switch (action)
        {
            case ViewLocal:
            case ViewOnline:
                return ApplicationIconFactory.GetFontIcon(entityType);
            case Update:
                return new FontIcon(FontAwesome.REFRESH);
            case ViewLocalComments:
            case AddLocalComments:
                return ApplicationIconFactory.GetFontIcon(CommentView.class);
            case AddToGroup:
            case RemoveFromGroup:
                return new FontIcon(FontAwesome.GROUP);
            case MarkSuspicious:
                return new FontIcon(FontAwesome.USER_SECRET);
            case MarkMalicious:
                return new FontIcon(FontAwesome.FLAG);
            case MarkImportant:
                return new FontIcon(FontAwesome.EXCLAMATION_TRIANGLE);
            case Delete:
                return new FontIcon(FontAwesome.TRASH);

            case ViewThreadLocal:
            case ViewThreadOnline:
            case ViewCommentHistory:
            case ViewUsersComments:
            case ViewRelatedVideo:
                return ApplicationIconFactory.GetFontIcon(CommentView.class);
            default:
                throw new IllegalArgumentException("Unhandled entity context menu action type:  " + action.toString());
        }
    }
    public EntityContextMenuSection getSection()
    {
        EntityContextMenuAction action =  valueMap.get(this.value);

        switch (action)
        {
            case ViewLocal:
            case ViewOnline:
                return EntityContextMenuSection.Main;

            case ViewThreadLocal:
            case ViewThreadOnline:
            case ViewCommentHistory:
            case ViewUsersComments:
            case ViewRelatedVideo:
                return EntityContextMenuSection.Comments;

            case ViewLocalComments:
            case AddLocalComments:
                return EntityContextMenuSection.LocalComments;

            case AddToGroup:
            case RemoveFromGroup:
                return EntityContextMenuSection.Groups;

            case MarkImportant:
            case MarkSuspicious:
            case MarkMalicious:
                return EntityContextMenuSection.Tracking;

            case Update:
            case Delete:
                return EntityContextMenuSection.UpdateDelete;

            default:
                throw new IllegalArgumentException("Unhandled Context Menu Action:  " + action);
        }
    }
}
