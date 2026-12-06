package com.youtubearchiver.youtubearchiver.Dialog.Model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class TextFieldDialogModel extends DialogModelBase
{
    /// URL (or ID) for the Youtube channel
    public StringProperty TextProperty;
    public StringProperty LabelProperty;

    public TextFieldDialogModel(final String viewName, String initialValue, String valueLabel, String title, String description)
    {
        super(viewName, title, description);

        this.TextProperty = new SimpleStringProperty(initialValue);
        this.LabelProperty = new SimpleStringProperty(valueLabel);
    }

    public String GetText()
    {
        return this.TextProperty.get();
    }
    public void SetText(String value)
    {
        this.TextProperty.set(value);
    }
    public String GetLabel()
    {
        return this.LabelProperty.get();
    }
}
