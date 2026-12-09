package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Model.VideoView;
import YoutubeArchiverDatabase.Model.YoutubeChat;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.Model.VideoModel;
import com.youtubearchiver.youtubearchiver.UI.LiveChatCell;
import com.youtubearchiver.youtubearchiver.Utility.ApplicationResources;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

import java.nio.file.Path;

public class VideoController implements IYoutubeArchiverController
{
    private final Configuration configuration;

    @FXML GridPane layoutContainer;
    @FXML ListView<YoutubeChat> liveChatListView;
    @FXML StackPane mediaContainer;
    @FXML MediaView mediaView;
    @FXML ImageView imageView;

    // Data Source(s)
    private ObservableList<YoutubeChat> liveChatListSource;
    private VideoModel primaryModel;

    // Media (video player)
    private MediaPlayer mediaPlayer;
    private Image mediaThumbnail;

    private final double debounceFactor = 100.0;

    @IocConstructor
    public VideoController(Configuration configuration)
    {
        this.liveChatListSource = FXCollections.observableArrayList();
        this.configuration =  configuration;
    }

    @FXML
    private void initialize()
    {
        // Live Chat
        this.liveChatListView.setItems(this.liveChatListSource);
        this.liveChatListView.setCellFactory(data -> new LiveChatCell());

        // Media Image View:  Show thumbnail or placeholder image
        this.mediaThumbnail = FXImageFactory.GetImageResource(ApplicationResources.VideoPlaceholderImage, (int)this.mediaView.getFitWidth(), (int)this.mediaView.getFitHeight());

        this.imageView.setImage(this.mediaThumbnail);
        this.imageView.setPreserveRatio(true);

//        // Split Pane:  Media Container must share size between live chat and the player
//        this.splitPane
//            .getDividers()
//            .getFirst()
//            .positionProperty()
//            .addListener((observable, oldValue, newValue) ->
//        {
//
//            // Noise Issue:  The divider math is noisy, so this is trying to "debounce" the action
//            //               of moving the slider
//            var roundedValue = Math.round(newValue.doubleValue() * this.debounceFactor) / this.debounceFactor;
//
//            Resize(this.splitPane.getWidth() * roundedValue,
//                   this.splitPane.getWidth() * (1 - roundedValue));
//        });
//
        this.mediaContainer
            .widthProperty()
            .addListener((observable, oldValue, newValue) ->
            {
                this.mediaView.setFitWidth(newValue.doubleValue());
                this.imageView.setFitWidth(newValue.doubleValue());
            });

        this.mediaContainer
            .heightProperty()
            .addListener((observable, oldValue, newValue) ->
            {
                this.mediaView.setFitHeight(newValue.doubleValue());
                this.imageView.setFitHeight(newValue.doubleValue());
            });
    }

    public void Initialize(Object dataModel)
    {
        if (this.mediaPlayer != null)
            throw new IllegalStateException("Media player is already initialized!");

        this.primaryModel = (VideoModel)dataModel;

        var video = (VideoView)this.primaryModel.entity;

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
}
