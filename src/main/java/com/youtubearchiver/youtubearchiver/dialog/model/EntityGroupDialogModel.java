package com.youtubearchiver.youtubearchiver.dialog.model;

import YoutubeArchiverDatabase.DatabaseModel.EntityGroup;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityGroupTypes;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

import java.util.List;

public class EntityGroupDialogModel extends DialogModelBase
{
    public final List<EntityGroup> parentGroups;
    public final SearchFilterModel searchModel;
    public final EntityGroupTypes groupType;

    public EntityGroupDialogModel(List<EntityGroup> parentGroups, SearchFilterModel searchModel, EntityGroupTypes groupType, String title)
    {
        this.parentGroups = parentGroups;
        this.searchModel = searchModel;
        this.groupType = groupType;

        super(ApplicationViewNames.EntityGroupDialogView, title);
    }
}
