package com.youtubearchiver.youtubearchiver.dialog.controller;

import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import javafx.fxml.FXML;

public class ConfigurationDialogController extends DialogControllerBase<ConfigurationDialogModel>
{
    public ConfigurationDialogModel model;

    public ConfigurationDialogController()
    {}

    @FXML
    public void initialize()
    {
        // UI-Only Code here!  Accessing the model won't work until it's been initialized.
    }


    /// Dialog requires the model - which is not ready until initialization is complete for the FX stack
    @Override
    public void InitializeDialog()
    {
        super.InitializeDialog();

        // Our model is now ready
        this.model = this.GetModel();
    }
}
