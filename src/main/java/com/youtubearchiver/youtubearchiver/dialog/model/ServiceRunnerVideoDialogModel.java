package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class ServiceRunnerVideoDialogModel extends DialogModelBase
{
    public final ServiceRunnerVideo serviceRunner;

    public ServiceRunnerVideoDialogModel(String title, ServiceRunnerVideo serviceRunner)
    {
        super(ApplicationViewNames.ServiceRunnerVideoControlView, title);

        this.serviceRunner = serviceRunner;
    }
}
