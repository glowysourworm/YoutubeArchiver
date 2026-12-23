package com.youtubearchiver.youtubearchiver.dialog.model;

import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class LocalCommentDialogModel extends DialogModelBase
{
    public final String comment;

    public LocalCommentDialogModel(String comment, String title)
    {
        super(ApplicationViewNames.LocalCommentDialogView, title, "");

        this.comment = comment;
    }
}
