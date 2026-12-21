package com.youtubearchiver.youtubearchiver.ui;

import org.kordamp.ikonli.fontawesome.FontAwesome;

public class EntityTreeCellData
{
    public final String name;
    public final EntityTreeType treeType;
    public final FontAwesome openIcon;
    public final FontAwesome closedIcon;
    public int countTotal;
    public int countUnread;
    public double sizeInBytes;


    public EntityTreeCellData(String name, EntityTreeType treeType, FontAwesome openIcon, FontAwesome closedIcon)
    {
        this.name = name;
        this.openIcon = openIcon;
        this.closedIcon = closedIcon;
        this.treeType = treeType;
        this.countTotal = 0;
        this.countUnread = 0;
        this.sizeInBytes = 0;
    }
}
