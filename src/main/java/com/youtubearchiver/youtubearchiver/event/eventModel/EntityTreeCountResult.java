package com.youtubearchiver.youtubearchiver.event.eventModel;

import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeCellData;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeCountModel;

public class EntityTreeCountResult
{
    public final EntityTreeCellData userData;
    public final EntityTreeCountModel model;

    public EntityTreeCountResult(EntityTreeCellData userData, EntityTreeCountModel model)
    {
        this.userData = userData;
        this.model = model;
    }
}
