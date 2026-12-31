package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class AddVideoDialogModel extends DialogModelBase
{
    private ServiceRunnerVideo serviceRunner;
    private String videoId;
    private boolean existing;

    public AddVideoDialogModel(ServiceRunnerVideo serviceRunner, String title)
    {
        super(ApplicationViewNames.AddVideoDialogView, title);

        this.serviceRunner = serviceRunner;
        this.videoId = serviceRunner.videoId;
    }

    public ServiceRunnerVideo getServiceRunner()
    {
        return this.serviceRunner;
    }
    public void setServiceRunner(ServiceRunnerVideo serviceRunner)
    {
        this.serviceRunner = serviceRunner;
    }
    public String getVideoId()
    {
        return this.videoId;
    }
    public void setVideoId(String videoId)
    {
        this.videoId = videoId;
    }

    public boolean isExisting()
    {
        return this.existing;
    }

    public void setExisting(boolean existing)
    {
        this.existing = existing;
    }
}
