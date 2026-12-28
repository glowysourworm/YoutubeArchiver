package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.Service.ServiceModel.EntityGroupTypes;

public class EntityTreeCountModel
{
    public final EntityGroupTypes groupType;
    public long countTotal;
    public long countUnread;
    public long countImportant;
    public long countMalicious;
    public long countSuspicious;
    public double sizeInBytes;

    public EntityTreeCountModel(EntityGroupTypes type)
    {
        this.groupType = type;
    }

    public void Set(long countTotal, long countUnread, long countImportant, long countSuspicious, long countMalicious, double sizeInBytes)
    {
        this.countTotal = countTotal;
        this.countImportant =  countImportant;
        this.countUnread = countUnread;
        this.countMalicious = countMalicious;
        this.countSuspicious = countSuspicious;
        this.sizeInBytes = sizeInBytes;
    }
}
