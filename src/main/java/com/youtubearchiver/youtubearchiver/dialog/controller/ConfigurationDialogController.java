package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.DatabaseModel.Language;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationData;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.ui.DurationPicker;
import com.youtubearchiver.youtubearchiver.ui.FolderPickerField;
import com.youtubearchiver.youtubearchiver.ui.RevealablePasswordField;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;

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

    @FXML DurationPicker attemptFrequency;
    @FXML Spinner<Integer> attemptRetryLimit;
    @FXML CheckBox includeComments;
    @FXML CheckBox includeLiveChat;
    @FXML CheckBox includeFormatInfo;
    @FXML CheckBox includeSubtitleInfo;
    @FXML CheckBox downloadMedia;
    @FXML CheckBox downloadAsAudio;
    @FXML CheckBox embedSubtitles;
    @FXML ComboBox<String> subtitleLanguage;
    @FXML ComboBox<String> subtitleFormat;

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
    }


    /// Dialog requires the model - which is not ready until initialization is complete for the FX stack
    @Override
    public void InitializeDialog()
    {
        super.InitializeDialog();

        // Our model is now ready
        this.model = this.GetModel();

        // Language ISO / Subtitles (yt-dlp)
        var languages = this.youtubeEntityService.GetEntities(Language.class);
        var subtitleFormats = ApplicationData.GetSubtitleFormats();

        this.subtitleFormat.setItems(FXCollections.observableList(Arrays.stream(subtitleFormats).toList()));
        this.subtitleLanguage.setItems(FXCollections.observableList(languages.stream().map(Language::GetName).sorted().toList()));

        // Initialize to current language
        var currentLanguage = Locale.getDefault().getLanguage();
        var languageMatch = languages.stream().filter(item -> item.getIso6391().equals(currentLanguage)).findFirst();

        languageMatch.ifPresent(language -> this.subtitleLanguage.setValue(language.GetName()));

        this.subtitleFormat.setValue(subtitleFormats[0]);

        // Attempt Retry Limit
        this.attemptRetryLimit
            .valueProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            this.model.configuration.defaultRunnerOptions.setAttemptFrequencySeconds(newValue);
        });

        this.attemptRetryLimit
            .setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, this.model.configuration.defaultRunnerOptions.getAttemptRetryCount()));

        // Attempt Frequency
        this.attemptFrequency.durationProperty.set(Duration.ofSeconds(this.model.configuration.defaultRunnerOptions.getAttemptFrequencySeconds()));

        this.attemptFrequency
            .durationProperty
            .addListener((observable, oldValue, newValue) ->
            {
                this.model.configuration.defaultRunnerOptions.setAttemptFrequencySeconds((int)newValue.toSeconds());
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
}
