package com.youtubearchiver.youtubearchiver.ui;

import javafx.scene.layout.HBox;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class IconButton extends HBox
{
    private final FontIcon icon;

    public IconButton()
    {
        this.icon = new FontIcon();
        this.icon.setIconCode(FontAwesome.BUG);

        getChildren().add(this.icon);
        getStyleClass().add("icon-button");
        setPickOnBounds(true);
    }

    public String getIconLiteral()
    {
        return this.icon.getIconLiteral();
    }
    public void setIconLiteral(String iconLiteral)
    {
        this.icon.setIconLiteral(iconLiteral);
    }
}
