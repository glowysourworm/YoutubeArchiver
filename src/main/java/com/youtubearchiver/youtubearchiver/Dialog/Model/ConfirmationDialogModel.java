package com.youtubearchiver.youtubearchiver.Dialog.Model;

public class ConfirmationDialogModel extends DialogModelBase
{
    public final String message;

    public ConfirmationDialogModel(String viewName, String message, String title, String description)
    {
        super(viewName, title, description);

        this.message = message;
    }
}
