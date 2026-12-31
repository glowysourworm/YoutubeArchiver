package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlFormatter;
import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlType;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class AddChannelDialogModel extends DialogModelBase
{
    private ServiceRunnerChannel serviceRunner;
    private String channelId;
    private String channelName;
    private String channelUrl;
    private YoutubeUrlType urlType;
    private boolean existing;

    public AddChannelDialogModel(ServiceRunnerChannel serviceRunner, String title)
    {
        super(ApplicationViewNames.AddChannelDialogView, title);

        this.serviceRunner = serviceRunner;
        this.channelId = serviceRunner.channelId;
        this.urlType = serviceRunner.channelId != null ? YoutubeUrlType.ChannelId : YoutubeUrlType.None;
        this.channelUrl = serviceRunner.channelId != null ? YoutubeUrlFormatter.GetYoutubeChannelUrl(serviceRunner.channelId) : null;
        this.existing = false;
        this.channelName = null;
    }

    public ServiceRunnerChannel getServiceRunner()
    {
        return serviceRunner;
    }

    public void setServiceRunner(ServiceRunnerChannel serviceRunner)
    {
        this.serviceRunner = serviceRunner;
    }

    public boolean isExisting()
    {
        return existing;
    }

    public void setExisting(boolean existing)
    {
        this.existing = existing;
    }

    public YoutubeUrlType getUrlType()
    {
        return urlType;
    }

    public void setUrlType(YoutubeUrlType urlType)
    {
        this.urlType = urlType;
    }

    public String getChannelUrl()
    {
        return channelUrl;
    }

    public void setChannelUrl(String channelUrl)
    {
        this.channelUrl = channelUrl;
    }

    public String getChannelName()
    {
        return channelName;
    }

    public void setChannelName(String channelName)
    {
        this.channelName = channelName;
    }

    public String getChannelId()
    {
        return channelId;
    }

    public void setChannelId(String channelId)
    {
        this.channelId = channelId;
    }
}
