package com.youtubearchiver.youtubearchiver.ui;

public class EntityTreeCellData
{
    public final String name;
    public int countTotal;
    public int countUnread;
    public double sizeInBytes;

    public EntityTreeCellData(String name)
    {
        this.name = name;
        this.countTotal = 0;
        this.countUnread = 0;
        this.sizeInBytes = 0;
    }
}
