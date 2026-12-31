package com.youtubearchiver.youtubearchiver.ui.customControl;

import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import com.youtubearchiver.youtubearchiver.IocContainer;
import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.ui.DurationPicker;
import com.youtubearchiver.youtubearchiver.ui.FilePickerField;
import com.youtubearchiver.youtubearchiver.ui.FolderPickerField;
import com.youtubearchiver.youtubearchiver.ui.NumberSpinner;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.time.Duration;

/// Custom control (with its own FXML) that loads and edits a ServiceRunner object in an AnchorPane
public class ServiceRunnerChannelControl extends AnchorPane implements ICustomControl<ServiceRunnerChannel>
{
    // Readonly Services
    private YoutubeArchiverEntityService youtubeEntityService;
    private ServiceRunnerChannel model;

    @FXML GridPane container;
    @FXML DurationPicker attemptFrequency;
    @FXML NumberSpinner attemptRetryLimit;
    @FXML CheckBox createDefaultVideoRunners;

    public ServiceRunnerChannelControl()
    {
        this.youtubeEntityService = IocContainer.Get(YoutubeArchiverEntityService.class);
    }

    /// Loads and initializes the custom control
    public void LoadFXML()
    {
        var loader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.ServiceRunnerChannelControlView));

        loader.setRoot(this);
        loader.setController(this);

        try
        {
            loader.load();
        }
        catch (IOException exception)
        {
            throw new RuntimeException(exception);
        }
    }

    /// Disposes of any referenced controls or components held by the control
    @Override
    public void Dispose()
    {
        this.youtubeEntityService = null;
    }

    @FXML
    public void initialize()
    {
        // UI Initialization Code
    }

    @Override
    public void Initialize(ServiceRunnerChannel model)
    {
        this.model = model;

        this.attemptRetryLimit.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, this.model.attemptRetryCount));
        this.attemptFrequency.setValue(Duration.ofSeconds(this.model.attemptFrequencySeconds));

        this.createDefaultVideoRunners.setSelected(this.model.includeVideoRunners);

        // Listeners

        this.attemptRetryLimit.valueProperty().addListener((observable, oldValue, newValue) ->
        {
            this.model.attemptRetryCount = newValue;
        });
        this.attemptFrequency.getValueProperty().addListener((observable, oldValue, newValue) ->
        {
            this.model.attemptFrequencySeconds = (int)newValue.toSeconds();
        });
        this.createDefaultVideoRunners.selectedProperty().addListener((observable, oldValue, newValue) ->
        {
            this.model.includeVideoRunners = newValue;
        });

        // Margin
        this.container
            .getChildren()
            .forEach(control ->
        {
            if (control instanceof Label)
            {
                GridPane.setMargin(control, new Insets(0, 5, 0, 5));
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
}
