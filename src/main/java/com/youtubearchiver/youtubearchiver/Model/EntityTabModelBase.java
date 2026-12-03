package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;

/// Model for entity (tab) view instance
public abstract class EntityTabModelBase<T extends YoutubeArchiverTrackedEntity>
{
    public final T entity;
    public final String tabName;

    public EntityTabModelBase(T entity, String tabName)
    {
        this.entity = entity;
        this.tabName = tabName;
    }
}
