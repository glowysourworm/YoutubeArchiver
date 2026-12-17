package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.Service.YoutubeArchiverConfigurationService;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.ui.FolderPickerField;
import com.youtubearchiver.youtubearchiver.ui.RevealablePasswordField;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerControl;
import com.youtubearchiver.youtubearchiver.ui.filter.IntegerFilter;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class ConfigurationDialogController extends DialogControllerBase<ConfigurationDialogModel>
{
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeArchiverConfigurationService youtubeArchiverConfigurationService;

    @FXML TextField databaseHost;
    @FXML TextField databasePort;
    @FXML TextField databaseUserName;
    @FXML RevealablePasswordField databasePassword;
    @FXML ToggleButton showDatabasePasswordButton;

    @FXML FolderPickerField dataDirectory;
    @FXML TextField googleApiKey;

    @FXML ServiceRunnerControl serviceRunnerControl;
    @FXML Tab serviceRunnerTab;

    public ConfigurationDialogModel model;

    @IocConstructor
    public ConfigurationDialogController(YoutubeEntityService youtubeEntityService, YoutubeArchiverConfigurationService youtubeArchiverConfigurationService)
    {
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeArchiverConfigurationService = youtubeArchiverConfigurationService;
    }

    @FXML
    public void initialize()
    {
        // UI-Only Code here!  Accessing the model won't work until it's been initialized.

        this.showDatabasePasswordButton.setSelected(false);

        // Service Runner: ICustomControl -> LoadFXML
        this.serviceRunnerControl.LoadFXML();
    }


    /// Dialog requires the model - which is not ready until initialization is complete for the FX stack
    @Override
    public void InitializeDialog()
    {
        super.InitializeDialog();

        // Our model is now ready
        this.model = this.GetModel();

        var portFormatter = new TextFormatter<>(new IntegerFilter(false));

        // Database
        this.databaseUserName.setText(this.model.configuration.databaseUser);
        this.databasePassword.setText(this.model.configuration.databasePassword);
        this.databaseHost.setText(this.model.configuration.databaseHost);
        this.databasePort.setText(String.valueOf(this.model.configuration.databasePort));
        this.databasePort.setTextFormatter(portFormatter);

        this.dataDirectory.setValue(this.model.configuration.youtubeDataDirectory);
        this.googleApiKey.setText(this.model.configuration.youtubeApiKey);

        this.databaseUserName.textProperty().addListener((observable, oldValue, newValue) ->
                                                         {
                                                             this.model.configuration.databaseUser = newValue;
                                                         });
        this.databasePassword.textProperty().addListener((observable, oldValue, newValue) ->
                                                         {
                                                             this.model.configuration.databasePassword = newValue;
                                                         });
        this.databaseHost.textProperty().addListener((observable, oldValue, newValue) ->
                                                         {
                                                             this.model.configuration.databaseHost = newValue;
                                                         });
        this.databasePort.textProperty().addListener((observable, oldValue, newValue) ->
                                                         {
                                                             this.model.configuration.databasePort = ((IntegerFilter)portFormatter.getFilter()).getValue();
                                                         });

        this.dataDirectory.getValueProperty().addListener((observable, oldValue, newValue) ->
                                                         {
                                                             this.model.configuration.youtubeDataDirectory = newValue;
                                                         });
        this.googleApiKey.textProperty().addListener((observable, oldValue, newValue) ->
                                                         {
                                                             this.model.configuration.youtubeApiKey = newValue;
                                                         });

        // Service Runner Control:  Model initialization
        this.serviceRunnerControl.Initialize(model.configuration.defaultVideoRunner);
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
    public void ProcessResult(ButtonType result)
    {
        // Save Configuration
        if (result == ButtonType.OK)
        {
            this.youtubeArchiverConfigurationService.Save(this.model.configuration);
        }
    }

    @Override
    public void Dispose()
    {
        this.serviceRunnerControl.Dispose();
    }
}
