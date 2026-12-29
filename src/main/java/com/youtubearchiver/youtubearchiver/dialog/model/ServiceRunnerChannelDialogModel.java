package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class ServiceRunnerChannelDialogModel extends DialogModelBase
{
    public final ServiceRunnerChannel serviceRunner;

    public ServiceRunnerChannelDialogModel(String title, ServiceRunnerChannel serviceRunner)
    {
        super(ApplicationViewNames.ServiceRunnerChannelControlView, title);

        this.serviceRunner = serviceRunner;
    }
}
