package com.youtubearchiver.youtubearchiver.ui;

import javafx.event.ActionEvent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiConsumer;

public class EntityTreeContextMenuProvider
{
    private final List<BiConsumer<EntityTreeType, EntityTreeContextMenuAction>> listeners;
    private final HashMap<EntityTreeType, MenuItem> menuItems;

    public EntityTreeContextMenuProvider()
    {
        this.listeners = new ArrayList<>();
        this.menuItems = new HashMap<>();
    }

    public void AddListener(BiConsumer<EntityTreeType, EntityTreeContextMenuAction> listener)
    {
        this.listeners.add(listener);
    }
    public void RemoveListener(BiConsumer<EntityTreeType, EntityTreeContextMenuAction> listener)
    {
        this.listeners.remove(listener);
    }

    public ContextMenu CreateContextMenu(EntityTreeType entityTreeType)
    {
        var menu = new ContextMenu();

        switch (entityTreeType)
        {
            case Root:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)", entityTreeType, FontAwesome.DATABASE, EntityTreeContextMenuAction.DatabaseDiskUsage),
                                       CreateMenuItem("Disk Usage (media files)", entityTreeType, FontAwesome.FLOPPY_O, EntityTreeContextMenuAction.SystemDiskUsage));
                break;

            case Channels:
            case MyChannels:
            case SubscribedChannels:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)",entityTreeType,  FontAwesome.TELEVISION, EntityTreeContextMenuAction.DatabaseDiskUsage),
                                       CreateMenuItem("Add Channel",entityTreeType,  FontAwesome.TELEVISION, EntityTreeContextMenuAction.AddChannel),
                                       CreateMenuItem("Add Channel Group",entityTreeType,  FontAwesome.TAG, EntityTreeContextMenuAction.AddChannelGroup),
                                       CreateMenuItem("Add Subscribed Channels", entityTreeType, FontAwesome.TELEVISION, EntityTreeContextMenuAction.AddSubscribedChannels),
                                       new SeparatorMenuItem(),
                                       CreateMenuItem("Update Channels",entityTreeType,  FontAwesome.TELEVISION, EntityTreeContextMenuAction.UpdateChannels));
                break;

            case Videos:
            case MyVideos:
            case SubscribedVideos:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)", entityTreeType, FontAwesome.YOUTUBE_PLAY, EntityTreeContextMenuAction.DatabaseDiskUsage),
                                       CreateMenuItem("Disk Usage (media files)", entityTreeType, FontAwesome.FLOPPY_O, EntityTreeContextMenuAction.SystemDiskUsage),
                                       CreateMenuItem("Add Video", entityTreeType, FontAwesome.YOUTUBE_PLAY, EntityTreeContextMenuAction.AddVideo),
                                       CreateMenuItem("Add Video Group", entityTreeType, FontAwesome.TAG, EntityTreeContextMenuAction.AddVideoGroup),
                                       new SeparatorMenuItem(),
                                       CreateMenuItem("Update Videos", entityTreeType, FontAwesome.YOUTUBE_PLAY, EntityTreeContextMenuAction.UpdateVideos));
                break;

            case Users:
            case MyUsers:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)",entityTreeType,  FontAwesome.USER, EntityTreeContextMenuAction.DatabaseDiskUsage));
                break;

            case LiveChats:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)", entityTreeType, FontAwesome.COMMENTS, EntityTreeContextMenuAction.DatabaseDiskUsage));
                break;
            case Comments:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)",entityTreeType,  FontAwesome.COMMENT, EntityTreeContextMenuAction.DatabaseDiskUsage));
                break;
            case CommentsHistory:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)",entityTreeType,  FontAwesome.COMMENT_O, EntityTreeContextMenuAction.DatabaseDiskUsage));
                break;
            case CommentsLocal:
                menu.getItems().addAll(CreateMenuItem("Disk Usage (database)", entityTreeType, FontAwesome.FILE, EntityTreeContextMenuAction.DatabaseDiskUsage));
                break;

            default:
                throw new IllegalStateException("Unhandled entity type: " + entityTreeType);
        }

        return menu;
    }

    private MenuItem CreateMenuItem(String text, EntityTreeType entityTreeType, FontAwesome glyph, EntityTreeContextMenuAction action)
    {
        // Some of these may require the Google API
        var container = new HBox();

        var icon = new FontIcon(glyph);
        icon.setIconSize(12);

        container.getChildren()
                 .addAll(icon, new Text(text));

        // Google API
        if (action == EntityTreeContextMenuAction.AddSubscribedChannels)
        {
            var googleIcon = new FontIcon(FontAwesome.GOOGLE);
            googleIcon.setIconSize(12);

            container.getChildren().add(googleIcon);
        }

        var result = new MenuItem();
        result.setText(null);
        result.setGraphic(container);
        result.setUserData(new Object[]{entityTreeType, action});   // User Data: for the listeners

        // Hook
        result.setOnAction(this::OnMenuItemAction);

        this.menuItems.put(entityTreeType, result);

        return result;
    }

    private void OnMenuItemAction(ActionEvent actionEvent)
    {
        // These tend to happen on mis-clicks
        if (actionEvent.getSource() == null)
            return;

        var menuItem = (MenuItem)actionEvent.getSource();
        var userData = (Object[])menuItem.getUserData();
        var entityTreeType = (EntityTreeType)userData[0];            // User Data: for the listeners
        var action =  (EntityTreeContextMenuAction)userData[1];

        for (var listener : this.listeners)
        {
            // Call user code
            listener.accept(entityTreeType, action);
        }
    }

    public void Dispose()
    {
        for (var menuItem : this.menuItems.values())
        {
            // Unhook
            menuItem.setOnAction(null);
        }

        // Let go of memory
        this.menuItems.clear();
        this.listeners.clear();
    }
}
