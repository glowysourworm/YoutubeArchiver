package com.youtubearchiver.youtubearchiver.dialog.model;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class DialogModelBase
{
    public SimpleBooleanProperty Confirm;
    public SimpleBooleanProperty Cancel;
    public StringProperty Title;

    /// The name of the .fxml view to create (this should be just the name + extension, not the path)
    public StringProperty ViewName;

    public DialogModelBase(String viewName, String title)
    {
        this.Title = new SimpleStringProperty(title);
        this.Confirm = new SimpleBooleanProperty(false);
        this.Cancel = new SimpleBooleanProperty(false);
        this.ViewName = new SimpleStringProperty(viewName);
    }

    public boolean getConfirm()
    {
        return this.Confirm.getValue();
    }
    public boolean getCancel()
    {
        return this.Cancel.getValue();
    }
    public String getTitle()
    {
        return this.Title.getValue();
    }
    public String getViewName()
    {
        return this.ViewName.getValue();
    }

    public void setConfirm(boolean value)
    {
        this.Confirm.setValue(value);
    }
    public void setCancel(boolean value)
    {
        this.Cancel.setValue(value);
    }
    public void setTitle(String value)
    {
        this.Title.setValue(value);
    }
    public void setViewName(String value)
    {
        throw new IllegalCallerException("Not allowed to set view name. Please see the constructor");
    }
}
