package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ServiceRunnerVideoDialogModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerVideoControl;
import javafx.fxml.FXML;

public class ServiceRunnerVideoController extends DialogControllerBase<ServiceRunnerVideoDialogModel>
{
    // Readonly Services
    private final YoutubeArchiverEntityService youtubeEntityService;

    @FXML ServiceRunnerVideoControl serviceRunnerControl;

    // Primary Model
    private ServiceRunnerVideoDialogModel model;

    @IocConstructor
    public ServiceRunnerVideoController(YoutubeArchiverEntityService youtubeEntityService)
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
    public void InitializeDialog()
    {
        super.InitializeDialog();

        // Our model is now ready
        var model = this.GetModel();

        // Initialize Custom Control (model)
        this.serviceRunnerControl.Initialize(model.serviceRunner);
    }

    @Override
    public void Dispose()
    {
        this.serviceRunnerControl.Dispose();
    }
}
