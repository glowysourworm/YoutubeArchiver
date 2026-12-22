package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverEntityBase;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class AddLocalCommentDialogModel<T extends YoutubeArchiverEntityBase> extends DialogModelBase
{
    public final T attachedEntity;

    public AddLocalCommentDialogModel(T attachedEntity)
    {
        super(ApplicationViewNames.AddLocalCommentDialogView, "Local Comment for: " + attachedEntity.GetName(), "");

        this.attachedEntity = attachedEntity;
    }
}
