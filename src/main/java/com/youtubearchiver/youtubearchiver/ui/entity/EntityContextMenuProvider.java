package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import javafx.event.ActionEvent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import java.util.ArrayList;
import java.util.Arrays;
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

        for (var enumValue : Arrays.stream(EntityContextMenuAction.values())
                                   .sorted((x, y) ->
                                   {
                                        return Integer.compare(x.getValue(), y.getValue());

                                   }).toList())
        {
            // Has Option
            if (!enumValue.hasOption(entityType, singleSelection))
                continue;

            var menuItem = new MenuItem(enumValue.getName(entityType));

            // FontIcon:  Entity Type + Action
            menuItem.setGraphic(enumValue.getIcon(entityType));

            // Event
            menuItem.setOnAction(this::OnMenuItemAction);
            menuItem.setUserData(enumValue);

            // Has (Menu) Section
            var menuSection = enumValue.getSection();

            // Menu Group
            if (menuSection.hasGrouping())
            {
                var menuGroup = menu.getItems()
                                    .stream()
                                    .filter(item -> item.getText() != null && item.getText().equals(menuSection.getGroupName()))
                                    .findFirst();

                // New Group
                if (menuGroup.isEmpty())
                {
                    var newMenuGroup = new Menu(menuSection.getGroupName());

                    // Separator
                    if (!menu.getItems().isEmpty())
                        menu.getItems().add(new SeparatorMenuItem());

                    menu.getItems().add(newMenuGroup);

                    // New Group -> Menu Item
                    newMenuGroup.getItems().add(menuItem);

                    // Next Section
                    lastSection = menuSection;
                }

                // Existing Group
                else
                {
                    ((Menu)menuGroup.get()).getItems().add(menuItem);
                }
            }
            else
            {
                // Next Section
                if (lastSection != menuSection)
                {
                    // Separator
                    if (!menu.getItems().isEmpty())
                        menu.getItems().add(new SeparatorMenuItem());

                    // Next Section
                    lastSection = menuSection;
                }

                menu.getItems().add(menuItem);
            }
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
