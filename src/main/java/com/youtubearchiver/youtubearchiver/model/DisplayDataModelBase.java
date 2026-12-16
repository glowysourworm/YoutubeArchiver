package com.youtubearchiver.youtubearchiver.model;

import java.util.UUID;

/// Model for entity (tab) view instance
public abstract class DisplayDataModelBase<T>
{
    public final T model;
    public final String header;
    public final String id;

    public DisplayDataModelBase(T model, String header)
    {
        this.model = model;
        this.header = header;
        this.id = UUID.randomUUID().toString();
    }
}
