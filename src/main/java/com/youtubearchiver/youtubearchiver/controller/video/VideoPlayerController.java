package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.exception.UnhandledTypeException;
import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.model.shellRunner.event.YoutubeDownloaderResponse;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.controller.event.MediaPlayerEvent;
import com.youtubearchiver.youtubearchiver.controller.event.MediaPlayerEventData;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.event.VideoControlEvent;
import com.youtubearchiver.youtubearchiver.utility.ApplicationResources;
import com.youtubearchiver.youtubearchiver.utility.FXImageFactory;
import javafx.beans.Observable;
import javafx.event.EventType;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

import java.nio.file.Path;

public class VideoPlayerController implements IYoutubeArchiverController
{
    private final YoutubeArchiverConfiguration configuration;

    @FXML GridPane layoutContainer;

    @FXML StackPane mediaContainer;
    @FXML MediaView mediaView;
    @FXML ImageView imageView;

    // Media (video player)
    private MediaPlayer mediaPlayer;
    private Image mediaThumbnail;
    private VideoModel videoModel;

    @IocConstructor
    public VideoPlayerController(YoutubeArchiverConfiguration configuration)
    {
        this.configuration = configuration;
    }

    @FXML
    public void initialize()
    {
        // Media Image View:  Show thumbnail or placeholder image
        this.mediaThumbnail = FXImageFactory.GetImageResource(ApplicationResources.VideoPlaceholderImage, (int)this.mediaView.getFitWidth(), (int)this.mediaView.getFitHeight());

        this.imageView.setImage(this.mediaThumbnail);
        this.imageView.setPreserveRatio(true);

        this.layoutContainer
            .layoutBoundsProperty()
            .addListener((observable, oldValue, newValue) ->
             {
                 var width = newValue.getWidth();
                 var aspectRatio = this.imageView.getImage().getWidth() / this.imageView.getImage().getHeight();
                 var height = width / aspectRatio;

                 var resizeWidth = width;
                 var resizeHeight = 0.0;

                 // Grow
                 if (height <= newValue.getHeight())
                 {
                     resizeHeight = height;
                 }

                 // Shrink
                 else
                 {
                     resizeHeight = newValue.getHeight();
                     resizeWidth = aspectRatio * resizeHeight;
                 }

                 this.mediaContainer.resize(resizeWidth, resizeHeight);

                 this.mediaView.setFitWidth(resizeWidth);
                 this.imageView.setFitWidth(resizeWidth);

                 this.mediaView.setFitHeight(resizeHeight);
                 this.imageView.setFitHeight(resizeHeight);
             });
    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(Object model)
    {
        if (this.mediaPlayer != null)
            throw new IllegalStateException("Media player is already initialized!");

        this.videoModel = (VideoModel)model;

        var video = this.videoModel.model;

        // Video Media
        if (video.isDownloaded)
        {
            var path = Path.of(this.configuration.youtubeDataDirectory, video.mediaFileName);

            var mediaUrl = path.toFile().toURI().toString();

            var media = new Media(mediaUrl);
            this.mediaPlayer = new MediaPlayer(media);
            this.mediaView.setMediaPlayer(mediaPlayer);
        }
    }
    public void ReInitializeData()
    {

    }
    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {
    }
    private void Resize(double leftPaneWidth, double rightPaneWidth)
    {
        //this.liveChatContainer.resize(rightPaneWidth, this.liveChatContainer.getHeight());
        this.imageView.setFitWidth(leftPaneWidth);
        this.imageView.setFitHeight(this.mediaContainer.getHeight());
    }
    public void ApplyVideoControlEvent(VideoControlEvent event)
    {
        if (event.getEventType() == VideoControlEvent.ChangeCurrentTime)
        {
            if (this.mediaPlayer != null)
                this.mediaPlayer.seek(event.time);
        }
        else if (event.getEventType() == VideoControlEvent.ChangeState)
        {
            if (this.mediaPlayer != null)
            {
                if (event.play)
                    this.mediaPlayer.play();

                else if (event.stop)
                    this.mediaPlayer.stop();

                else if (event.pause)
                    this.mediaPlayer.pause();

                else
                    throw new IllegalStateException("Improper video control event (player) state");
            }
        }
        else if (event.getEventType() == VideoControlEvent.ChangeVolume)
        {
            if (this.mediaPlayer != null)
                this.mediaPlayer.setVolume(event.volume);
        }
        else if (event.getEventType() == VideoControlEvent.ToggleComments)
        {
            // Nothing to do
        }
        else if (event.getEventType() == VideoControlEvent.ToggleLiveChat)
        {
            // Nothing to do
        }
        else
            throw new UnhandledTypeException("Unhandled event type:  " + event.getEventType());
    }
    public void OnPlaceholderMouseClicked(MouseEvent mouseEvent)
    {
//        // Play Video
//        if (mouseEvent.getButton() == MouseButton.PRIMARY &&
//            mouseEvent.getClickCount() == 1)
//        {
//            var video = (VideoView)this.primaryModel.model;
//
//            // Play
//            if (video.getIsDownloaded())
//            {
//
//            }
//
//            // Download Dialog
//            else
//            {
//                try
//                {
//                    this.dialogService.ShowModalDialog(new ConfirmationDialogModel("confirmation-dialog-view.fxml",
//                                                                                   "Video Download Requested:  " + video.getTitle(),
//                                                                                   "Youtube Video Download (yt-dlp)",
//                                                                                   "Downloading this video will execute the yt-dlp service to fetch the video from its online url. Would you like to download this video and add it to your local data library?"));
//
//
//                    var request = new YoutubeDownloaderRequest();
//                    request.videoId =  video.getId();
//                    request.runType = YoutubeDownloaderRunType.VideoDownload;
//
//                    // -> OnYoutubeVideoDownloadComplete
//                    this.youtubeDownloaderService.ExecuteRequestAsync(request);
//                }
//                catch (Exception e)
//                {
//                    ApplicationHelpers.Log(LogMessage.Error("Error showing dialog", e));
//                }
//            }
//        }
    }

    private void OnYoutubeVideoDownloadComplete(YoutubeDownloaderResponse<Path> result)
    {
//        try
//        {
//            var video = (VideoView)this.primaryModel.model;
//
//            var youtubeVideo = this.youtubeArchiverService.GetEntity(YoutubeVideo.class, video.getId());
//            var youtubeVideoExtension = this.youtubeArchiverService.GetEntity(YoutubeVideoExtension.class, video.getId());
//
//            if (youtubeVideo != null && youtubeVideoExtension != null)
//            {
//                youtubeVideoExtension.setMediaFileName(result.payload.toString());
//                this.youtubeArchiverService.AddUpdateEntity(youtubeVideoExtension);
//            }
//
//            // Play Media
//            PlayMedia(result.payload);
//        }
//        catch (Exception e)
//        {
//            ApplicationHelpers.Log(LogMessage.Error("Error completing video download / update", e));
//        }
    }

    private void PlayMedia(Path mediaPath)
    {
        DisposeMediaPlayer();

        var media = new Media(mediaPath.toFile().toURI().toString());
        this.mediaPlayer = new MediaPlayer(media);
        this.mediaView.setMediaPlayer(mediaPlayer);
        this.imageView.setVisible(false);
        this.imageView.setOpacity(0);

        this.mediaPlayer
            .currentTimeProperty()
            .addListener(this::OnMediaPlayerTimeChanged);

        this.mediaPlayer
            .statusProperty()
            .addListener(this::OnMediaPlayerStatusChanged);
    }

    private void OnMediaPlayerStatusChanged(Observable observable)
    {
        OnMediaPlayerChange(MediaPlayerEvent.StatusChanged);
    }

    private void OnMediaPlayerTimeChanged(Observable observable)
    {
        OnMediaPlayerChange(MediaPlayerEvent.TimeChanged);
    }

    private void OnMediaPlayerChange(EventType<MediaPlayerEvent> type)
    {
        var eventData = new MediaPlayerEventData(this.mediaPlayer.getMedia(),
                                                 this.mediaPlayer.getCurrentTime(),
                                                 this.mediaPlayer.getTotalDuration(),
                                                 this.mediaPlayer.getStatus(),
                                                 this.mediaPlayer.getVolume());

        // Fire event for (UI) listeners in this control's scope
        this.layoutContainer.fireEvent(new MediaPlayerEvent(type, eventData));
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

    public void OnLiveChatToggle(MouseEvent mouseEvent)
    {

    }

    public void OnCommentsToggle(MouseEvent mouseEvent)
    {

    }

    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {
        DisposeMediaPlayer();
    }
}
