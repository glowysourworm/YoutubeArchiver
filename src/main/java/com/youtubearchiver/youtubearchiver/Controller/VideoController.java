package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Model.VideoView;
import YoutubeArchiverDatabase.Model.YoutubeChat;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.Model.VideoModel;
import com.youtubearchiver.youtubearchiver.UI.LiveChatCell;
import com.youtubearchiver.youtubearchiver.Utility.ApplicationResources;
import com.youtubearchiver.youtubearchiver.Utility.FXApplicationHelpers;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.nio.file.Path;

public class VideoController implements IYoutubeArchiverController
{
    private final Configuration configuration;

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
    public VideoController(Configuration configuration)
    {
        this.liveChatListSource = FXCollections.observableArrayList();
        this.configuration =  configuration;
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

//        this.downloadContainer.setMinHeight(Region.USE_COMPUTED_SIZE);
//        this.downloadContainer.setMaxHeight(Region.USE_COMPUTED_SIZE);
//        this.downloadContainer.setMinWidth(Region.USE_COMPUTED_SIZE);
//        this.downloadContainer.setMaxWidth(Region.USE_COMPUTED_SIZE);
//
//        this.controlPanel.setMinHeight(Region.USE_COMPUTED_SIZE);
//        this.controlPanel.setMaxHeight(Region.USE_COMPUTED_SIZE);
//        this.controlPanel.setMinWidth(Region.USE_COMPUTED_SIZE);
//        this.controlPanel.setMaxWidth(Region.USE_COMPUTED_SIZE);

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
