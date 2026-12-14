package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.ui.FolderPickerField;
import com.youtubearchiver.youtubearchiver.ui.RevealablePasswordField;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerControl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class ConfigurationDialogController extends DialogControllerBase<ConfigurationDialogModel>
{
    private final YoutubeEntityService youtubeEntityService;

    @FXML TextField databaseHost;
    @FXML TextField databasePort;
    @FXML TextField databaseUserName;
    @FXML RevealablePasswordField databasePassword;
    @FXML ToggleButton showDatabasePasswordButton;

    @FXML FolderPickerField dataDirectory;
    @FXML TextField googleApiKey;

    @FXML ServiceRunnerControl serviceRunner;
    @FXML Tab serviceRunnerTab;

    public ConfigurationDialogModel model;

    @IocConstructor
    public ConfigurationDialogController(YoutubeEntityService youtubeEntityService)
    {
        this.youtubeEntityService = youtubeEntityService;
    }

    @FXML
    public void initialize()
    {
        // UI-Only Code here!  Accessing the model won't work until it's been initialized.

        this.showDatabasePasswordButton.setSelected(false);

        // Service Runner: ICustomControl -> LoadFXML
        this.serviceRunner.LoadFXML();
    }


    /// Dialog requires the model - which is not ready until initialization is complete for the FX stack
    @Override
    public void InitializeDialog()
    {
        super.InitializeDialog();

        // Our model is now ready
        this.model = this.GetModel();

        // Service Runner Control:  Model initialization
        this.serviceRunner.Initialize(model.configuration.defaultVideoRunner);
    }
    public void OnShowDatabasePasswordClicked(ActionEvent actionEvent)
    {
        this.databasePassword.setShowPassword(this.showDatabasePasswordButton.isSelected());

        var fontIcon = (FontIcon)this.showDatabasePasswordButton.getGraphic();

        if (this.showDatabasePasswordButton.isSelected())
            fontIcon.setIconCode(FontAwesome.EYE);

        else
            fontIcon.setIconCode(FontAwesome.EYE_SLASH);
    }

    @Override
    public void Dispose()
    {
        this.serviceRunner.Dispose();
    }
}
