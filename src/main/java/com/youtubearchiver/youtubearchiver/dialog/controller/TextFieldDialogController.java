package com.youtubearchiver.youtubearchiver.dialog.controller;

import com.youtubearchiver.youtubearchiver.dialog.model.TextFieldDialogModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class TextFieldDialogController extends DialogControllerBase<TextFieldDialogModel>
{
    // Primary Stage:  For child dialog windows
    private Stage primaryStage;

    @FXML private TextField textInput;
    @FXML private Label label;

    public TextFieldDialogController()
    {
    }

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

        // UI Bindings
        this.textInput.textProperty()
                      .bindBidirectional(model.TextProperty);
        this.label.setText(model.GetLabel());
    }
}
