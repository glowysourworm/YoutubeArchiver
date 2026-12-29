package com.youtubearchiver.youtubearchiver.utility;

import YoutubeArchiverDatabase.database.model.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class FXHeaderFactory
{
    public static final int MaxHeaderLength = 30;

    public static <T extends YoutubeArchiverViewBase> String GetEntityShortName(Class<T> entityType)
    {
        if (entityType == ChannelView.class)
            return "Channel";

        else if (entityType == VideoView.class)
            return "Video";

        else if (entityType == UserView.class)
            return "User";

        else if (entityType == LiveChatView.class)
            return "Live Chat";

        else if (entityType == CommentView.class)
            return "Comment";

        else
            throw new IllegalArgumentException("Unhandled entity type: " + entityType);
    }

    public static Menu CreateMenu(String title, FontAwesome glyph)
    {
        var icon = new FontIcon(glyph);
        icon.setIconSize(14);
        icon.setFill(javafx.scene.paint.Color.GRAY);

        Menu menu = new Menu(title);
        menu.setGraphic(icon);

        return menu;
    }

    public static MenuItem CreateMenuItem(String title, FontAwesome glyph)
    {
        var icon = new FontIcon(glyph);
        icon.setIconSize(14);
        icon.setFill(javafx.scene.paint.Color.GRAY);

        MenuItem menuItem = new MenuItem(title);
        menuItem.setGraphic(icon);

        return menuItem;
    }

    /// Completes the HeaderBar:  This method is to consolidate window creation for each of the
    /// entity windows and the main window. The primary task is to get them to all match; and
    /// the preconditions are:  A completed MenuBar, a title String, and the HeaderBar instance.
    public static void StyleHeaderBar(String title, MenuBar menuBar, HeaderBar headerBar, double headerBarHeight)
    {
        // Header Bar:  There are two main issues
        //
        // 1) The sizing of the bar w.r.t. the platform's window buttons
        // 2) The drag / drop functioning as the content stretches and
        //    captures mouse events.
        //
        // The solution was to use the CSS menu-bar style from JavaFX and
        // mimic the content. The sizing can actually be controlled using
        // the static HeaderBar methods.
        //

        // TODO: Find where the rest of the system button "height" is hidden
        var marginGuess = 4;

        var header = new Label(title);

        var icon = new FontIcon(FontAwesome.YOUTUBE_PLAY);
        icon.setIconSize(22);
        icon.setFill(Color.rgb(255, 0, 0));

        HBox.setMargin(icon, new Insets(marginGuess));
        HBox.setMargin(header, new Insets(marginGuess * 2));
        HBox.setMargin(menuBar, new Insets(marginGuess));

        var container = new HBox(icon, header, menuBar);

        // Menu Bar:  Remove the padding from the menu items (CSS), then
        //            match the size of the header bar
        menuBar.setMaxHeight(headerBarHeight);
        menuBar.setMinHeight(headerBarHeight);
        menuBar.setPadding(Insets.EMPTY);

        header.getStyleClass().add("title");

        HeaderBar.setAlignment(container, Pos.CENTER_LEFT);
        HeaderBar.setMargin(container, new Insets(0));

        headerBar.setPrefHeight(headerBarHeight);
        headerBar.setMinHeight(headerBarHeight);
        headerBar.setMaxHeight(headerBarHeight);
        headerBar.getStyleClass().add("menu-bar");
        headerBar.getStyleClass().add("header-bar");
        headerBar.setLeft(container);
    }
}
