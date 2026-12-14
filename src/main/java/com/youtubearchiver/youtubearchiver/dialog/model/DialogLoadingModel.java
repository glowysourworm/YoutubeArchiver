package com.youtubearchiver.youtubearchiver.dialog.model;

import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class DialogLoadingModel extends DialogModelBase
{
    public DialogLoadingModel(String title)
    {
        super(ApplicationViewNames.LoadingDialogView, title, "");
    }
}
