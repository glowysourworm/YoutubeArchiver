package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import javafx.event.ActionEvent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class EntityContextMenuProvider
{
    private final List<Consumer<EntityContextMenuAction>> listeners;

    public EntityContextMenuProvider()
    {
        this.listeners = new ArrayList<>();
    }

    public void AddListener(Consumer<EntityContextMenuAction> listener)
    {
        this.listeners.add(listener);
    }
    public void RemoveListener(Consumer<EntityContextMenuAction> listener)
    {
        this.listeners.remove(listener);
    }

    public <T extends YoutubeArchiverViewBase> void CreateContextMenu(ContextMenu menu, Class<T> entityType, boolean singleSelection)
    {
        // Create Menu Items (dynamically)
        menu.getItems().clear();

        // Context Menu:  Intended for the table view; can have group or single actions
        //

        // Add separators between sections
        var lastSection = EntityContextMenuSection.Main;

        for (var enumValue : EntityContextMenuAction.values())
        {
            if (!enumValue.hasOption(entityType, enumValue, singleSelection))
                continue;

            var menuItem = new MenuItem(enumValue.getName(entityType));

            // FontIcon:  Entity Type + Action
            menuItem.setGraphic(enumValue.getIcon(entityType,enumValue));

            // Event
            menuItem.setOnAction(this::OnMenuItemAction);
            menuItem.setUserData(enumValue);

            // Separator
            if (lastSection != enumValue.getSection(enumValue))
            {
                menu.getItems().add(new SeparatorMenuItem());
                lastSection = enumValue.getSection(enumValue);
            }

            menu.getItems().add(menuItem);
        }
    }

    private void OnMenuItemAction(ActionEvent actionEvent)
    {
        // Notify Listeners
        for (var listener : this.listeners)
        {
            // Menu Item (source)
            var menuItem = (MenuItem)actionEvent.getSource();

            // -> User Handler
            listener.accept((EntityContextMenuAction)menuItem.getUserData());
        }
    }
}
