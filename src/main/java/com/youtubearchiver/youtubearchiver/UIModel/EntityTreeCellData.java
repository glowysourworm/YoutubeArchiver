package com.youtubearchiver.youtubearchiver.UIModel;

public class EntityTreeCellData
{
    public final String name;
    public int countTotal;
    public int countUnread;

    public EntityTreeCellData(String name)
    {
        this.name = name;
        this.countTotal = 0;
        this.countUnread = 0;
    }
}
