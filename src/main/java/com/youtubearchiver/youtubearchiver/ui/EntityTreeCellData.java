package com.youtubearchiver.youtubearchiver.ui;

public class EntityTreeCellData
{
    public final String name;
    public final EntityTreeType treeType;
    public int countTotal;
    public int countUnread;
    public double sizeInBytes;


    public EntityTreeCellData(String name, EntityTreeType treeType)
    {
        this.name = name;
        this.treeType = treeType;
        this.countTotal = 0;
        this.countUnread = 0;
        this.sizeInBytes = 0;
    }
}
