package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.model.service.YoutubeArchiverConfigurationService;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.ui.FilePickerField;
import com.youtubearchiver.youtubearchiver.ui.FolderPickerField;
import com.youtubearchiver.youtubearchiver.ui.RevealablePasswordField;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerChannelControl;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerVideoControl;
import com.youtubearchiver.youtubearchiver.ui.filter.IntegerFilter;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class ConfigurationDialogController extends DialogControllerBase<ConfigurationDialogModel>
{
    private final YoutubeArchiverEntityService youtubeEntityService;
    private final YoutubeArchiverConfigurationService youtubeArchiverConfigurationService;

    @FXML ScrollPane serviceRunnerScroll;
    @FXML CheckBox traceLoggingEnable;

    @FXML GridPane container;
    @FXML TextField databaseHost;
    @FXML TextField databasePort;
    @FXML TextField databaseUserName;
    @FXML RevealablePasswordField databasePassword;
    @FXML ToggleButton showDatabasePasswordButton;

    @FXML FilePickerField googleSecretsFile;
    @FXML FolderPickerField dataDirectory;
    @FXML TextField googleApiKey;

    @FXML ServiceRunnerVideoControl serviceRunnerVideoControl;
    @FXML ServiceRunnerChannelControl serviceRunnerChannelControl;

    public ConfigurationDialogModel model;

    @IocConstructor
    public ConfigurationDialogController(YoutubeArchiverEntityService youtubeEntityService, YoutubeArchiverConfigurationService youtubeArchiverConfigurationService)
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
        this.serviceRunnerVideoControl.LoadFXML();
        this.serviceRunnerChannelControl.LoadFXML();

        this.serviceRunnerScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }


    /// Dialog requires the model - which is not ready until initialization is complete for the FX stack
    @Override
    public void Initialize(ConfigurationDialogModel model)
    {
        super.Initialize(model);

        // Our model is now ready
        this.model = model;

        var portFormatter = new TextFormatter<>(new IntegerFilter(false, 0, 65535));

        // Application
        this.traceLoggingEnable.setSelected(this.model.configuration.enableTraceLogging);

        // Database
        this.databaseUserName.setText(this.model.configuration.databaseUser);
        this.databasePassword.setText(this.model.configuration.databasePassword);
        this.databaseHost.setText(this.model.configuration.databaseHost);
        this.databasePort.setText(String.valueOf(this.model.configuration.databasePort));
        this.databasePort.setTextFormatter(portFormatter);

        this.dataDirectory.setValue(this.model.configuration.youtubeDataDirectory);
        this.googleApiKey.setText(this.model.configuration.youtubeApiKey);
        this.googleSecretsFile.setValue(this.model.configuration.googleClientSecretsFile);

        this.traceLoggingEnable.selectedProperty().addListener((observable, oldValue, newValue) ->
        {
            this.model.configuration.enableTraceLogging = newValue;
        });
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
        this.googleSecretsFile.getValueProperty().addListener((observable, oldValue, newValue) ->
        {
            this.model.configuration.googleClientSecretsFile = newValue;
        });

        // Service Runner Control:  Model initialization
        this.serviceRunnerVideoControl.Initialize(model.configuration.defaultVideoRunner);
        this.serviceRunnerChannelControl.Initialize(model.configuration.defaultChannelRunner);

        // Margin
        this.container
            .getChildren()
            .forEach(control ->
        {
            if (control instanceof Label)
            {
                GridPane.setMargin(control,new Insets(0, 5, 0, 5));
            }
            else if (control instanceof TextField ||
                     control instanceof Button ||
                     control instanceof ToggleButton ||
                     control instanceof FolderPickerField ||
                     control instanceof FilePickerField)
            {
                GridPane.setMargin(control,new Insets(0, 5, 0, 0));
            }

        });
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
        this.serviceRunnerVideoControl.Dispose();
        this.serviceRunnerChannelControl.Dispose();
    }
}
