package com.youtubearchiver.youtubearchiver.Model;

import javafx.scene.Parent;

/// Model for entity (tab) view instance
public abstract class DisplayDataModelBase
{
    public final Object entity;
    public final String header;
    private Parent view;

    public DisplayDataModelBase(Object entity, String header)
    {
        this.entity = entity;
        this.header = header;
    }

    public Parent GetView()
    {
        return this.view;
    }
    public void SetView(Parent view)
    {
        this.view = view;
    }
}
