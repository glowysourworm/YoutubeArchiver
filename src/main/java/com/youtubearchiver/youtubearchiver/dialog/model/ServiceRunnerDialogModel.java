package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerVideo;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class ServiceRunnerDialogModel extends DialogModelBase
{
    public final ServiceRunnerVideo serviceRunner;

    public ServiceRunnerDialogModel(String title, ServiceRunnerVideo serviceRunner)
    {
        super(ApplicationViewNames.ServiceRunnerControlView, title, "");

        this.serviceRunner = serviceRunner;
    }
}
