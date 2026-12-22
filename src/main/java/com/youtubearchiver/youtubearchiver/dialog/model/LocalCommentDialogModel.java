package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.DatabaseModel.LocalCommentView;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class LocalCommentDialogModel extends DialogModelBase
{
    public final LocalCommentView entity;

    public LocalCommentDialogModel(LocalCommentView entity)
    {
        super(ApplicationViewNames.LocalCommentDialogView, "Local Comment:  " + entity.GetName(), "");

        this.entity = entity;
    }
}
