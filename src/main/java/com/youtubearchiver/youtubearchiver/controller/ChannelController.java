package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.ui.VideoListCell;
import com.youtubearchiver.youtubearchiver.utility.FXImageFactory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;
import org.snapfx.SnapFX;

public class ChannelController implements IYoutubeArchiverController<ChannelView>, IYoutubeArchiverStageController
{
    @FXML private ImageView channelImageView;
    @FXML private Label channelTitleLabel;
    @FXML private ListView<VideoView> videoListView;
    @FXML private SplitPane splitPane;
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

    ObservableList<VideoView> videoListSource;

    private ChannelModel channelModel;
    private VideoView selectedVideo;

    public ChannelController()
    {
        // Data Sources
        this.selectedVideo = null;
        this.videoListSource = FXCollections.observableArrayList();
    }

    @FXML
    private void initialize()
    {
        var channel = this.channelModel.model;

        // Channel Banner
        if (channel.getImageURL() != null)
        {
            this.channelImageView.setFitWidth(80);
            this.channelImageView.setFitHeight(80);
            this.channelImageView.setImage(FXImageFactory.GetImage(channel.getImageURL(), false, true, 80, 80));
        }

        this.channelTitleLabel.setText(channel.getName());

        // Video List View
        this.videoListView.setCellFactory(data -> new VideoListCell());

        // UI Listeners
        this.videoListView
            .getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            Platform.runLater(() -> this.SetSelectedVideo(newValue));
        });
        this.videoPropertyScrollPane
            .widthProperty().addListener(listener ->
        {
            SetVideoPropertyGridWidth();
        });

        this.videoListView.setItems(this.videoListSource);
        this.videoPropertyScrollPane.setFitToWidth(true);
        this.videoPropertyScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }

    public void Initialize(DisplayDataModelBase<ChannelView> dataModel)
    {
        this.channelModel = (ChannelModel)dataModel;

        this.videoListSource.clear();
        this.videoListSource.addAll(this.channelModel.videos);
    }

    /// Allows controllers to provide a setup for SnapFX. This will be inside of a new window so the
    /// controller must provide a layout for the window.
    /// @param snapFX Primary application SnapFX instance
    @Override
    public void InitializeSnapFX(SnapFX snapFX)
    {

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

    public void Dispose()
    {

    }
}
