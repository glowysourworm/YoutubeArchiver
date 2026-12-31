package com.youtubearchiver.youtubearchiver.dialog.controller;

import com.youtubearchiver.youtubearchiver.dialog.model.DialogModelBase;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.AnchorPane;

public class DialogControllerBase<T extends DialogModelBase>
{
    // Dialog Data Model (for all controllers derived from DialogControllerBase)
    private T model;

    @FXML AnchorPane childContainer;

    @FXML
    public void initialize()
    {

    }

    public void Initialize(T model)
    {
        this.model = model;
    }

    public void ProcessResult(ButtonType result)
    {
        // Nothing to do (override)
    }

    /// Sets the view content for the dialog. It is advised that you set AnchorPane properties
    /// for the child view so it takes up the space of the parent (AnchorPane).
    /// @param fxNode Any view whose controller inherits from DialogControllerBase
    public void SetDialogView(Node fxNode)
    {
        this.childContainer.getChildren().clear();
        this.childContainer.getChildren().add(fxNode);
    }

    /// Dialog Controllers Only:  Gets the data model for the controller
    protected T GetModel()
    {
        return this.model;
    }

    public void Dispose()
    {

    }
}
