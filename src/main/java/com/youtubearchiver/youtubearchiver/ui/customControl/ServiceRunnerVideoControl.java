package com.youtubearchiver.youtubearchiver.ui.customControl;

import YoutubeArchiverDatabase.database.model.Language;
import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import YoutubeArchiverDatabase.utility.ApplicationData;
import com.youtubearchiver.youtubearchiver.IocContainer;
import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.ui.DurationPicker;
import com.youtubearchiver.youtubearchiver.ui.FilePickerField;
import com.youtubearchiver.youtubearchiver.ui.FolderPickerField;
import com.youtubearchiver.youtubearchiver.ui.NumberSpinner;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;

/// Custom control (with its own FXML) that loads and edits a ServiceRunner object in an AnchorPane
public class ServiceRunnerVideoControl extends AnchorPane implements ICustomControl<ServiceRunnerVideo>
{
    // Readonly Services
    private YoutubeArchiverEntityService youtubeEntityService;
    private ServiceRunnerVideo model;

    @FXML GridPane container;
    @FXML DurationPicker attemptFrequency;
    @FXML NumberSpinner attemptRetryLimit;
    @FXML CheckBox includeComments;
    @FXML CheckBox includeDescription;
    @FXML CheckBox includeLiveChat;
    @FXML CheckBox includeFormatInfo;
    @FXML CheckBox includeSubtitleInfo;
    @FXML CheckBox downloadMedia;
    @FXML CheckBox downloadAsAudio;
    @FXML CheckBox embedSubtitles;
    @FXML ComboBox<String> subtitleLanguage;
    @FXML ComboBox<String> subtitleFormat;

    public ServiceRunnerVideoControl()
    {
        this.youtubeEntityService = IocContainer.Get(YoutubeArchiverEntityService.class);
    }

    /// Loads and initializes the custom control
    public void LoadFXML()
    {
        var loader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.ServiceRunnerVideoControlView));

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
    public void Initialize(ServiceRunnerVideo model)
    {
        this.model = model;

        // Language ISO / Subtitles (yt-dlp)
        var languages = this.youtubeEntityService.GetEntities(Language.class);
        var subtitleFormats = ApplicationData.GetSubtitleFormats();

        this.subtitleFormat.setItems(FXCollections.observableList(Arrays.stream(subtitleFormats).toList()));
        this.subtitleLanguage.setItems(FXCollections.observableList(languages.stream().map(Language::GetName).sorted().toList()));

        // Initialize to current language
        var currentLanguage = Locale.getDefault().getLanguage();
        var languageMatch = languages.stream().filter(item -> item.iso6391.equals(currentLanguage)).findFirst();

        languageMatch.ifPresent(language -> this.subtitleLanguage.setValue(language.GetName()));

        this.subtitleFormat.setValue(subtitleFormats[0]);

        this.attemptRetryLimit.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, this.model.attemptRetryCount));
        this.attemptFrequency.setValue(Duration.ofSeconds(this.model.attemptFrequencySeconds));

        this.includeComments.setSelected(this.model.includeComments);
        this.includeDescription.setSelected(this.model.includeDescription);
        this.includeLiveChat.setSelected(this.model.includeLiveChat);
        this.includeFormatInfo.setSelected(this.model.includeFormats);
        this.includeSubtitleInfo.setSelected(this.model.includeSubtitles);
        this.downloadMedia.setSelected(this.model.includeMediaFile);
        this.downloadAsAudio.setSelected(this.model.audioOnly);
        this.embedSubtitles.setSelected(this.model.embedSubtitles);

        // Listeners

        this.attemptRetryLimit.valueProperty().addListener((observable, oldValue, newValue) ->
                                                           {
                                                               this.model.attemptRetryCount = newValue;
                                                           });
        this.attemptFrequency.getValueProperty().addListener((observable, oldValue, newValue) ->
                                                           {
                                                               this.model.attemptFrequencySeconds = (int)newValue.toSeconds();
                                                           });
        this.includeComments.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                            {
                                                                this.model.includeComments = newValue;
                                                            });
        this.includeDescription.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                            {
                                                                this.model.includeDescription = newValue;
                                                            });
        this.includeLiveChat.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                            {
                                                                this.model.includeLiveChat = newValue;
                                                            });
        this.includeFormatInfo.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                              {
                                                                  this.model.includeFormats = newValue;
                                                              });
        this.includeSubtitleInfo.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                                {
                                                                    this.model.includeSubtitles = newValue;
                                                                });
        this.downloadMedia.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                          {
                                                              this.model.includeMediaFile = newValue;
                                                          });
        this.downloadAsAudio.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                            {
                                                                this.model.audioOnly = newValue;
                                                            });
        this.embedSubtitles.selectedProperty().addListener((observable, oldValue, newValue) ->
                                                           {
                                                               this.model.embedSubtitles = newValue;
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
