package com.youtubearchiver.youtubearchiver.Model;

import javafx.scene.Parent;

/// Model for entity (tab) view instance
public abstract class DisplayDataModelBase
{
    public final Object entity;
    public final String header;
    public final Parent view;

    public DisplayDataModelBase(Parent view, Object entity, String header)
    {
        this.entity = entity;
        this.header = header;
        this.view = view;
    }
}
