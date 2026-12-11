package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.VideoView;
import YoutubeArchiverDatabase.Model.YoutubeChat;
import YoutubeArchiverDatabase.Model.YoutubeVideo;
import YoutubeArchiverDatabase.Model.YoutubeVideoExtension;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.Service.EventModel.YoutubeDownloaderResponse;
import YoutubeArchiverDatabase.Service.YoutubeDownloaderService;
import YoutubeArchiverDatabase.Service.YoutubeServiceRunner;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.Dialog.Model.ConfirmationDialogModel;
import com.youtubearchiver.youtubearchiver.Dialog.Service.DialogService;
import com.youtubearchiver.youtubearchiver.Model.VideoModel;
import com.youtubearchiver.youtubearchiver.Service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.UI.LiveChatCell;
import com.youtubearchiver.youtubearchiver.Utility.ApplicationResources;
import com.youtubearchiver.youtubearchiver.Utility.FXApplicationHelpers;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.nio.file.Path;

public class VideoController implements IYoutubeArchiverController<VideoModel>
{
    private final Configuration configuration;
    private final DialogService dialogService;
    private final YoutubeServiceRunner youtubeServiceRunner;
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final YoutubeArchiverService youtubeArchiverService;

    @FXML AnchorPane layoutRoot;
    @FXML GridPane layoutContainer;
    @FXML ListView<YoutubeChat> liveChatListView;
    @FXML GridPane controlPanel;
    @FXML RowConstraints controlPanelRow;
    @FXML StackPane mediaContainer;
    @FXML MediaView mediaView;
    @FXML ImageView imageView;
    @FXML FontIcon downloadButton;
    @FXML FontIcon playButton;
    @FXML FontIcon stopButton;
    @FXML FontIcon pauseButton;
    @FXML FontIcon volumeButton;
    @FXML Slider playbackSlider;
    @FXML Slider volumeSlider;
    @FXML Text playbackTimeText;
    @FXML HBox volumeControls;

    // Data Source(s)
    private ObservableList<YoutubeChat> liveChatListSource;
    private VideoModel primaryModel;

    // Media (video player)
    private MediaPlayer mediaPlayer;
    private Image mediaThumbnail;

    @IocConstructor
    public VideoController(Configuration configuration,
                           YoutubeServiceRunner youtubeServiceRunner,
                           YoutubeDownloaderService youtubeDownloaderService,
                           YoutubeArchiverService youtubeArchiverService,
                           DialogService dialogService)
    {
        this.liveChatListSource = FXCollections.observableArrayList();
        this.youtubeArchiverService = youtubeArchiverService;
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeServiceRunner = youtubeServiceRunner;
        this.configuration = configuration;
        this.dialogService = dialogService;

        this.youtubeDownloaderService.AddListener_VideoDownloadComplete(this::OnYoutubeVideoDownloadComplete);
        //this.youtubeServiceRunner.AddListener_VideoMetadata(this::OnYoutubeVideoDownloadComplete);
    }

    @FXML
    private void initialize()
    {
        // Media UI
        this.downloadButton.setIconCode(FontAwesome.DOWNLOAD);
        this.playButton.setIconCode(FontAwesome.PLAY);
        this.stopButton.setIconCode(FontAwesome.STOP);
        this.pauseButton.setIconCode(FontAwesome.PAUSE);
        this.volumeButton.setIconCode(FontAwesome.VOLUME_UP);

        this.volumeControls.setPadding(new Insets(5));

        this.controlPanel.setBackground(Background.fill(Color.rgb(0,0,255)));

        // Live Chat
        this.liveChatListView.setItems(this.liveChatListSource);
        this.liveChatListView.setCellFactory(data -> new LiveChatCell());

        // Media Image View:  Show thumbnail or placeholder image
        this.mediaThumbnail = FXImageFactory.GetImageResource(ApplicationResources.VideoPlaceholderImage, (int)this.mediaView.getFitWidth(), (int)this.mediaView.getFitHeight());

        this.imageView.setImage(this.mediaThumbnail);
        this.imageView.setPreserveRatio(true);

        this.layoutContainer
            .layoutBoundsProperty()
            .addListener((observable, oldValue, newValue) ->
            {
                var width = newValue.getWidth() - this.liveChatListView.getWidth();
                var aspectRatio = this.imageView.getImage().getWidth() / this.imageView.getImage().getHeight();
                var height = width / aspectRatio;

                var resizeWidth = width;
                var resizeHeight = 0.0;

                // Grow
                if (height <= newValue.getHeight() - this.controlPanelRow.getMinHeight())
                {
                    resizeHeight = height;
                }

                // Shrink
                else
                {
                    resizeHeight = newValue.getHeight() - this.controlPanelRow.getMinHeight();
                    resizeWidth = aspectRatio * resizeHeight;
                }

                this.mediaContainer.resize(resizeWidth, resizeHeight);

                this.mediaView.setFitWidth(resizeWidth);
                this.imageView.setFitWidth(resizeWidth);

                this.mediaView.setFitHeight(resizeHeight);
                this.imageView.setFitHeight(resizeHeight);

                this.controlPanelRow.setPrefHeight(FXApplicationHelpers.DebounceUI(newValue.getHeight() - resizeHeight));
            });
    }

    public void Initialize(VideoModel model)
    {
        if (this.mediaPlayer != null)
            throw new IllegalStateException("Media player is already initialized!");

        this.primaryModel = model;

        var video = this.primaryModel.model;

        // Video Media
        if (video.getIsDownloaded())
        {
            var path = Path.of(this.configuration.youtubeDataDirectory, video.getFileName());

            var mediaUrl = path.toFile().toURI().toString();

            var media = new Media(mediaUrl);
            this.mediaPlayer = new MediaPlayer(media);
            this.mediaView.setMediaPlayer(mediaPlayer);
        }

        this.liveChatListSource.clear();
        this.liveChatListSource.addAll(this.primaryModel.liveChat);
    }

    private void Resize(double leftPaneWidth, double rightPaneWidth)
    {
        //this.liveChatContainer.resize(rightPaneWidth, this.liveChatContainer.getHeight());
        this.imageView.setFitWidth(leftPaneWidth);
        this.imageView.setFitHeight(this.mediaContainer.getHeight());
    }
    public void OnPlaceholderMouseClicked(MouseEvent mouseEvent)
    {
        // Play Video
        if (mouseEvent.getButton() == MouseButton.PRIMARY &&
            mouseEvent.getClickCount() == 1)
        {
            var video = (VideoView)this.primaryModel.model;

            // Play
            if (video.getIsDownloaded())
            {

            }

            // Download Dialog
            else
            {
                try
                {
                    this.dialogService.ShowModalDialog(new ConfirmationDialogModel("confirmation-dialog-view.fxml",
                                                                                   "Video Download Requested:  " + video.getTitle(),
                                                                                   "Youtube Video Download (yt-dlp)",
                                                                                   "Downloading this video will execute the yt-dlp service to fetch the video from its online url. Would you like to download this video and add it to your local data library?"));


                    var request = new YoutubeDownloaderRequest();
                    request.videoId =  video.getId();
                    request.runType = YoutubeDownloaderRunType.VideoDownload;

                    // -> OnYoutubeVideoDownloadComplete
                    this.youtubeDownloaderService.ExecuteRequestAsync(request);
                }
                catch (Exception e)
                {
                    ApplicationHelpers.Log(LogMessage.Error("Error showing dialog", e));
                }
            }
        }
    }

    private void OnYoutubeVideoDownloadComplete(YoutubeDownloaderResponse<Path> result)
    {
        try
        {
            var video = (VideoView)this.primaryModel.model;

            var youtubeVideo = this.youtubeArchiverService.GetEntity(YoutubeVideo.class, video.getId());
            var youtubeVideoExtension = this.youtubeArchiverService.GetEntity(YoutubeVideoExtension.class, video.getId());

            if (youtubeVideo != null && youtubeVideoExtension != null)
            {
                youtubeVideoExtension.setFileName(result.payload.toString());
                this.youtubeArchiverService.AddUpdateEntity(youtubeVideoExtension);
            }

            // Play Media
            PlayMedia(result.payload);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error completing video download / update", e));
        }
    }

    private void PlayMedia(Path mediaPath)
    {
        DisposeMediaPlayer();

        var media = new Media(mediaPath.toFile().toURI().toString());
        this.playbackTimeText.setText(media.getDuration().toString());
        this.mediaPlayer = new MediaPlayer(media);
        this.mediaView.setMediaPlayer(mediaPlayer);
        this.imageView.setVisible(false);
        this.imageView.setOpacity(0);

        this.mediaPlayer
            .currentTimeProperty()
            .addListener(this::OnMediaPlayerTimeChanged);
    }
    private void OnMediaPlayerTimeChanged(Observable observable)
    {
        var media = this.mediaPlayer.getMedia();
        var currentTime = this.mediaPlayer.getCurrentTime();
        var totalTime = media.getDuration();

        this.playbackTimeText.setText(currentTime + " / " + totalTime);
        this.playbackSlider.setValue(currentTime.toSeconds() / totalTime.toSeconds());
    }

    private void DisposeMediaPlayer()
    {
        if (this.mediaPlayer != null)
        {
            this.mediaPlayer.currentTimeProperty()
                            .removeListener(this::OnMediaPlayerTimeChanged);
            this.mediaPlayer.stop();
            this.mediaPlayer.dispose();
            this.mediaPlayer = null;
        }
    }

    public void Dispose()
    {
        DisposeMediaPlayer();

        // Unhook Listeners
        this.youtubeDownloaderService.AddListener_VideoDownloadComplete(this::OnYoutubeVideoDownloadComplete);
    }
}
