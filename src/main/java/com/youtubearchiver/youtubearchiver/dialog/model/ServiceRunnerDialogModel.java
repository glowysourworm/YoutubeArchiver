package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class ServiceRunnerDialogModel extends DialogModelBase
{
    public final ServiceRunner serviceRunner;

    public ServiceRunnerDialogModel(String title, ServiceRunner serviceRunner)
    {
        super(ApplicationViewNames.ServiceRunnerControlView, title, "");

        this.serviceRunner = serviceRunner;
    }
}
