package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class EntityGroupDialogModel extends DialogModelBase
{
    public final SearchFilterModel searchModel;

    public EntityGroupDialogModel(SearchFilterModel searchModel, String title)
    {
        this.searchModel = searchModel;

        super(ApplicationViewNames.EntityGroupDialogView, title);
    }
}
