package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

public class VideoDetailsController implements IYoutubeArchiverController<VideoView>
{
    @FXML private GridPane videoPropertyGrid;
    @FXML private ScrollPane videoPropertyScrollPane;
    @FXML private Text videoIdText;
    @FXML private Text videoChannelIdText;
    @FXML private Text videoTitleText;
    @FXML private Text videoFullTitleText;
    @FXML private Hyperlink videoImageUrlText;
    @FXML private Text videoDurationText;
    @FXML private Text videoLikeCountText;
    @FXML private Text videoCommentCountText;
    @FXML private CheckBox videoIsLiveCB;
    @FXML private CheckBox videoWasLiveCB;
    @FXML private Text videoFileNameText;
    @FXML private CheckBox videoDownloadedAsAudioCB;
    @FXML private CheckBox videoApiCreatedCB;
    @FXML private CheckBox videoDeletedCB;
    @FXML private CheckBox videoDeletedOnlineCB;
    @FXML private Text videoDateCreatedText;
    @FXML private Text videoDateModifiedText;
    @FXML private Text videoDateDeletedText;
    @FXML private Text videoDateDeletedOnlineText;
    @FXML private Text videoDescriptionText;

    private VideoView selectedVideo;

    public VideoDetailsController()
    {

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

    private void SetSelectedVideo(VideoView video)
    {
        this.selectedVideo = video;

        this.videoApiCreatedCB.setSelected(video.getApiCreated());
        this.videoChannelIdText.setText(video.getChannelId());
        this.videoCommentCountText.setText(video.getCommentCount() != null ? video.getCommentCount().toString() : "");
        this.videoDateCreatedText.setText(video.getDateCreated() != null ? video.getDateCreated().toString() : "");
        this.videoDateModifiedText.setText(video.getDateModified() != null ? video.getDateModified().toString() : "");
        //this.videoDateDeletedText.setText(video.getDateDeleted().toString());
        //this.videoDateDeletedOnlineText.setText(video.getDateDeletedOnline() != null ? video.getDateDeletedOnline().toString() : "");
        //this.videoDeletedCB.setSelected(video.getDeleted());
        //this.videoDeletedOnlineCB.setSelected(video.getDeletedOnline());
        //this.videoDescriptionText.setText(video.getDescription());
        this.videoDownloadedAsAudioCB.setSelected(video.getIsAudioOnlyDownload());
        this.videoDurationText.setText(video.getDuration() != null ? video.getDuration().toString() : "");
        //this.videoFileNameText.setText(video.getFileName());
        this.videoIdText.setText(video.getId());
        this.videoImageUrlText.setText(video.getImageURL());
        this.videoIsLiveCB.setSelected(video.getIsLive());
        this.videoLikeCountText.setText(video.getLikeCount() != null ? video.getLikeCount().toString() : "");
        this.videoTitleText.setText(video.getTitle());
        this.videoWasLiveCB.setSelected(video.getWasLive());

        SetVideoPropertyGridWidth();
    }

    public void SetVideoPropertyGridWidth()
    {
        this.videoDescriptionText.setWrappingWidth(this.videoPropertyScrollPane.getWidth() -
                                                   this.videoPropertyGrid.getColumnConstraints()
                                                                         .getFirst()
                                                                         .getMaxWidth() - 20);  // Extra padding
    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(DisplayDataModelBase<VideoView> model)
    {

    }
    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {

    }
}
