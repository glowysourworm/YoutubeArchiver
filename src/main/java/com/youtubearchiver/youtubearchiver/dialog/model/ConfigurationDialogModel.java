package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;

public class ConfigurationDialogModel extends DialogModelBase
{
    public YoutubeArchiverConfiguration configuration;

    public ConfigurationDialogModel(YoutubeArchiverConfiguration configuration, String viewName, String title)
    {
        super(viewName, title);

        this.configuration = configuration;
    }
}
