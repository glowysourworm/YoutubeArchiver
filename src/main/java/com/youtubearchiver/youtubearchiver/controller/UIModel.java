package com.youtubearchiver.youtubearchiver.controller;

import javafx.stage.Stage;
import javafx.util.Subscription;
import org.snapfx.SnapFX;

/// The immutable data for a controller, used by the MainUIService, needs storage...
public class UIModel
{
    public final IYoutubeArchiverStageController controller;
    public final Stage stage;
    public final SnapFX snapFX;
    public final Object model;
    public final String modelId;
    public final Subscription closeSubscription;
    public final Subscription widthSubscription;
    public final Subscription heightSubscription;

    public UIModel(IYoutubeArchiverStageController controller,
                   Stage stage, SnapFX snapFX, Object model, String modelId,
                   Subscription closeSubscription,
                   Subscription widthSubscription,
                   Subscription heightSubscription)
    {
        this.controller = controller;
        this.stage = stage;
        this.snapFX = snapFX;
        this.model = model;
        this.modelId = modelId;
        this.closeSubscription = closeSubscription;
        this.widthSubscription = widthSubscription;
        this.heightSubscription = heightSubscription;
    }
}
