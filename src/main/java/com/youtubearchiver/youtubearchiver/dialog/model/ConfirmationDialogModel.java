package com.youtubearchiver.youtubearchiver.dialog.model;

import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class ConfirmationDialogModel extends DialogModelBase
{
    public final String message;

    public ConfirmationDialogModel(String message, String title, String description)
    {
        super(ApplicationViewNames.ConfirmationDialogView, title, description);

        this.message = message;
    }
}
