package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.database.model.EntityGroup;
import com.youtubearchiver.youtubearchiver.dialog.model.EntityGroupDialogModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.AdvancedSearchControl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class EntityGroupDialogController extends DialogControllerBase<EntityGroupDialogModel>
{
    @FXML GridPane basicContainer;
    @FXML ScrollPane searchScroll;
    @FXML TextField groupType;
    @FXML ComboBox<EntityGroup> groupParent;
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

        // Basic
        this.groupType.setText(this.model.groupType.toString());
        this.groupParent.setItems(FXCollections.observableList(this.model.parentGroups));

        if (!this.model.parentGroups.isEmpty())
            this.groupParent.getSelectionModel().select(this.model.parentGroups.get(0));

        // Advanced Search Control: Handles the SearchFilterModel (application wide)
        //
        this.searchControl.Initialize(this.model.searchModel);

        this.searchScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }
}
