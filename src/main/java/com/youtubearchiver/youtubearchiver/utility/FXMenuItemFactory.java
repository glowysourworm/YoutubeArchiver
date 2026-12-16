package com.youtubearchiver.youtubearchiver.utility;

import javafx.scene.control.MenuItem;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class FXMenuItemFactory
{
    public static MenuItem CreateItem(String title, FontAwesome glyph)
    {
        var icon = new FontIcon(glyph);
        icon.setIconSize(14);
        icon.setFill(javafx.scene.paint.Color.GRAY);

        MenuItem menuItem = new MenuItem(title);
        menuItem.setGraphic(icon);

        return menuItem;
    }
}
