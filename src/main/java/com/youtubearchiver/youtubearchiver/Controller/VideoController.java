package com.youtubearchiver.youtubearchiver.Controller;

import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.Utility.ApplicationResources;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.fxml.FXML;
import javafx.scene.control.SplitPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;

public class VideoController implements IYoutubeArchiverController
{
    @FXML SplitPane splitPane;
    @FXML GridPane liveChatContainer;
    @FXML StackPane mediaContainer;
    @FXML MediaView mediaView;
    @FXML ImageView imageView;

    private MediaPlayer mediaPlayer;
    private Image mediaThumbnail;

    public VideoController()
    {

    }

    @FXML
    private void initialize()
    {
        // Image View:  Show thumbnail or placeholder image
        this.mediaThumbnail = FXImageFactory.GetImageResource(ApplicationResources.VideoPlaceholderImage, (int)this.mediaView.getFitWidth(), (int)this.mediaView.getFitHeight());

        this.imageView.setImage(this.mediaThumbnail);
        this.imageView.setPreserveRatio(true);

        this.liveChatContainer.setBackground(Background.fill(Color.LIGHTBLUE));

        // Split Pane:  Media Container must share size between live chat and the player
        this.splitPane
            .getDividers()
            .getFirst()
            .positionProperty()
            .addListener((observable, oldValue, newValue) ->
        {

            // Noise Issue:  The divider math is noisy, so this is trying to "debounce" the action
            //               of moving the slider
            var roundedValue = Math.round(newValue.doubleValue() * 100.0) / 100.0;

            Resize(this.splitPane.getWidth() * roundedValue,
                   this.splitPane.getWidth() * (1 - roundedValue));
        });

        this.mediaContainer
            .widthProperty()
            .addListener((observable, oldValue, newValue) ->
            {
                // Noise Issue:  The divider math is noisy, so this is trying to "debounce" the action
                //               of moving the slider
                var dividerPosition = this.splitPane.getDividerPositions()[0];
                var roundedValue = Math.round(dividerPosition * 100.0) / 100.0;

                Resize(this.splitPane.getWidth() * roundedValue,
                       this.splitPane.getWidth() * (1 - roundedValue));
            });

        this.mediaContainer
            .heightProperty()
            .addListener((observable, oldValue, newValue) ->
            {
                // Noise Issue:  The divider math is noisy, so this is trying to "debounce" the action
                //               of moving the slider
                var dividerPosition = this.splitPane.getDividerPositions()[0];
                var roundedValue = Math.round(dividerPosition * 100.0) / 100.0;

                Resize(this.splitPane.getWidth() * roundedValue,
                       this.splitPane.getWidth() * (1 - roundedValue));
            });
    }

    public void Initialize(Object dataModel)
    {

    }

    private void Resize(double leftPaneWidth, double rightPaneWidth)
    {
        this.liveChatContainer.resize(rightPaneWidth, this.liveChatContainer.getHeight());
        this.imageView.setFitWidth(leftPaneWidth);
        this.imageView.setFitHeight(this.mediaContainer.getHeight());
    }
}
