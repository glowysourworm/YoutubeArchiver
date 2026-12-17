package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogStyleClassNames;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.utility.FXTooltipFactory;
import javafx.application.HostServices;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

import java.time.ZoneOffset;

public class VideoDetailsController implements IYoutubeArchiverController<VideoView>
{
    private final HostServices hostServices;

    @FXML private GridPane videoPropertyGrid;
    @FXML private ScrollPane videoPropertyScrollPane;

    // Main Fields
    @FXML Text videoIdText;
    @FXML Text videoChannelIdText;
    @FXML Text videoTitleText;
    @FXML Text videoFullTitleText;
    @FXML Hyperlink videoImageUrlText;
    @FXML Text videoDurationText;
    @FXML Text videoLikeCountText;
    @FXML Text videoViewCountText;
    @FXML Text videoCommentCountText;
    @FXML CheckBox videoIsLiveCB;
    @FXML CheckBox videoWasLiveCB;
    @FXML Text videoCategories;
    @FXML Text videoTags;

    // Media Fields
    @FXML Text videoMediaFile;
    @FXML CheckBox videoMediaDownloadedAsAudio;
    @FXML Text videoDescriptionFile;
    @FXML Text videoSubtitlesFile;
    @FXML Text videoFormatsFile;
    @FXML Text videoFormatId;
    @FXML Text videoFormatName;
    @FXML Text videoFormatExtension;

    // Record Fields
    @FXML CheckBox videoApiCreatedCB;
    @FXML CheckBox videoImportantCB;
    @FXML CheckBox videoSuspiciousCB;
    @FXML CheckBox videoMaliciousCB;
    @FXML CheckBox videoDeletedCB;
    @FXML CheckBox videoDeletedOnlineCB;
    @FXML Text videoDateCreatedText;
    @FXML Text videoDateModifiedText;
    @FXML Text videoDateDeletedText;
    @FXML Text videoDateDeletedOnlineText;


    public final ObjectProperty<VideoView> selectedVideoProperty;

    @IocConstructor
    public VideoDetailsController(HostServices hostServices)
    {
        this.hostServices = hostServices;
        this.selectedVideoProperty = new SimpleObjectProperty<VideoView>();
    }



    @FXML
    public void initialize()
    {
        this.videoPropertyScrollPane
            .widthProperty().addListener(listener ->
                                         {
                                             //SetVideoPropertyGridWidth();
                                         });

        this.videoPropertyScrollPane.setFitToWidth(true);
        this.videoPropertyScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }
    public void SetSelectedVideo(VideoView video)
    {
        // Update Property
        this.selectedVideoProperty.set(video);

        // Main Fields
        this.videoIdText.setText(video.getId());
        this.videoChannelIdText.setText(video.getChannelId());
        this.videoTitleText.setText(video.getTitle());
        this.videoFullTitleText.setText(video.getFullTitle());
        this.videoImageUrlText.setText(video.getImageURL());
        this.videoImageUrlText.setUserData(video.getImageURL());
        this.videoDurationText.setText(DateTimeHelpers.FormatLocalTime(video.getDuration(), "HH:mm:ss", ZoneOffset.UTC));
        this.videoLikeCountText.setText(video.getLikeCount() == null ? "(Unknown)" : video.getLikeCount().toString());
        this.videoViewCountText.setText(video.getViewCount() == null ? "(Unknown)" : video.getViewCount().toString());
        this.videoCommentCountText.setText(video.getCommentCount() == null ? "(Unknown)" : video.getCommentCount().toString());
        this.videoIsLiveCB.setSelected(video.getIsLive());
        this.videoWasLiveCB.setSelected(video.getWasLive());
        this.videoCategories.setText(video.getId());
        this.videoTags.setText(video.getId());

        // Media Fields
        this.videoMediaFile.setText(video.getMediaFileName());
        this.videoMediaDownloadedAsAudio.setSelected(video.getIsAudioOnlyDownload());
        this.videoDescriptionFile.setText(video.getDescriptionFileName());
        this.videoSubtitlesFile.setText(video.getSubtitlesFileName());
        this.videoFormatsFile.setText(video.getFormatsFileName());
        this.videoFormatId.setText(video.getFormatId());
        this.videoFormatName.setText(video.getFormatName());
        this.videoFormatExtension.setText(video.getFormatExtension());

        // Record Fields
        this.videoApiCreatedCB.setSelected(video.getApiCreated());
        this.videoImportantCB.setSelected(video.getImportant());
        this.videoSuspiciousCB.setSelected(video.getSuspicious());
        this.videoMaliciousCB.setSelected(video.getMalicious());
        this.videoDeletedCB.setSelected(video.getDateDeleted() != null);
        this.videoDeletedOnlineCB.setSelected(video.getDateDeletedOnline() != null);
        this.videoDateCreatedText.setText(DateTimeHelpers.FormatDate(video.getDateCreated(), DateTimeHelpers.EuropeanStandardFormat, ZoneOffset.UTC));
        this.videoDateModifiedText.setText(DateTimeHelpers.FormatDate(video.getDateModified(), DateTimeHelpers.EuropeanStandardFormat, ZoneOffset.UTC));
        this.videoDateDeletedText.setText(DateTimeHelpers.FormatDate(video.getDateDeleted(), DateTimeHelpers.EuropeanStandardFormat, ZoneOffset.UTC));
        this.videoDateDeletedOnlineText.setText(DateTimeHelpers.FormatDate(video.getDateDeletedOnline(), DateTimeHelpers.EuropeanStandardFormat, ZoneOffset.UTC));

        SetVideoPropertyGridWidth();
        ReInitializePropertyGrid();
    }

    private void ReInitializePropertyGrid()
    {
        // Property Grid Controls
        for (var control : this.videoPropertyGrid.getChildren())
        {
            // Label
            if (control.getClass() == Label.class)
            {
                ((Label) control).setPadding(new Insets(3));
            }

            // Text
            else if (control.getClass() == Text.class)
            {
                // Tooltips
                var tooltip = FXTooltipFactory.CreateTooltip(((Text)control).getText());

                // TODO: TOOLTIPS NOT SHOWING UP
                ((Text)control).setPickOnBounds(true);
                ((Text)control).setMouseTransparent(false);

                Tooltip.install(control, tooltip);

                // -> Dialog Hook (readonly text field)
                if (control.getStyleClass()
                           .contains(DialogStyleClassNames.ReadonlyTextDialog))
                {

                }

                // -> Dialog Hook (readonly text field, CTRL + Click Navigation)
                else if (control.getStyleClass()
                                .contains(DialogStyleClassNames.ReadonlyFileTextDialog))
                {

                }
            }

            // Checkbox
            else if (control.getClass() == CheckBox.class)
            {

            }

            // Hyperlink
            else if (control.getClass() == Hyperlink.class)
            {
                ((Hyperlink)control).setOnAction(event ->
                 {
                     // Host Services:  Navigate to URL (opens a browser)
                     this.hostServices.showDocument(((Hyperlink)control).getUserData().toString());
                 });
            }
        }
    }

    public void SetVideoPropertyGridWidth()
    {
//        this.videoDescriptionText.setWrappingWidth(this.videoPropertyScrollPane.getWidth() -
//                                                   this.videoPropertyGrid.getColumnConstraints()
//                                                                         .getFirst()
//                                                                         .getMaxWidth() - 20);  // Extra padding
    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(DisplayDataModelBase<VideoView> model)
    {
        SetSelectedVideo(model.model);
    }
    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {

    }
}
