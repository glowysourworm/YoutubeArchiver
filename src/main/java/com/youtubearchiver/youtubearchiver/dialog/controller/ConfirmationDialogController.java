package com.youtubearchiver.youtubearchiver.dialog.controller;

import com.youtubearchiver.youtubearchiver.dialog.model.ConfirmationDialogModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ConfirmationDialogController extends DialogControllerBase<ConfirmationDialogModel>
{
    @FXML Label messageText;

    public ConfirmationDialogController()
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
        var model = this.GetModel();

        this.messageText.setText(model.message);
    }
}
