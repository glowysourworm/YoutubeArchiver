package com.youtubearchiver.youtubearchiver.dialog.controller;

import com.youtubearchiver.youtubearchiver.dialog.model.EntityGroupDialogModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.AdvancedSearchControl;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class EntityGroupDialogController extends DialogControllerBase<EntityGroupDialogModel>
{
    @FXML TextField groupType;
    @FXML ComboBox<String> groupParentType;
    @FXML GridPane searchContainer;
    @FXML AdvancedSearchControl searchControl;

    EntityGroupDialogModel model;

    public EntityGroupDialogController()
    {

    }

    @FXML
    public void initialize()
    {
        this.searchControl.LoadFXML();
    }

    @Override
    public void InitializeDialog()
    {
        super.InitializeDialog();

        // Our model is now ready
        this.model = (EntityGroupDialogModel)this.GetModel();

        this.searchControl.Initialize(this.model.searchModel);
    }
}
