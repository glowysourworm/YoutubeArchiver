package com.youtubearchiver.youtubearchiver.Model;

import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import javafx.scene.Parent;

/// Model for entity (tab) view instance
public abstract class DisplayDataModelBase<T>
{
    public final T model;
    public final String header;
    private Parent view;
    private IYoutubeArchiverController<T> controller;

    public DisplayDataModelBase(T model, String header)
    {
        this.model = model;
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
    public IYoutubeArchiverController<T> GetController()
    {
        return this.controller;
    }
    public void SetController(IYoutubeArchiverController<T> controller)
    {
        this.controller = controller;
    }
}
