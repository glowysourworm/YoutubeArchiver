package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ServiceRunnerChannelDialogModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerChannelControl;
import javafx.fxml.FXML;

public class ServiceRunnerChannelController extends DialogControllerBase<ServiceRunnerChannelDialogModel>
{
    // Readonly Services
    private final YoutubeArchiverEntityService youtubeEntityService;

    @FXML ServiceRunnerChannelControl serviceRunnerControl;

    // Primary Model
    private ServiceRunnerChannelDialogModel model;

    @IocConstructor
    public ServiceRunnerChannelController(YoutubeArchiverEntityService youtubeEntityService)
    {
        super();

        this.youtubeEntityService = youtubeEntityService;
    }

    @FXML
    public void initialize()
    {
        this.serviceRunnerControl.LoadFXML();
    }

    @Override
    public void Initialize(ServiceRunnerChannelDialogModel model)
    {
        super.Initialize(model);

        this.model = model;

        // Initialize Custom Control (model)
        this.serviceRunnerControl.Initialize(model.serviceRunner);
    }

    @Override
    public void Dispose()
    {
        this.serviceRunnerControl.Dispose();
    }
}
