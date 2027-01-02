package com.youtubearchiver.youtubearchiver.ui.customControl;

import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.exception.UnhandledTypeException;
import YoutubeArchiverDatabase.utility.DateTimeHelpers;
import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.controller.event.MediaPlayerEvent;
import com.youtubearchiver.youtubearchiver.ui.customControl.event.VideoControlEvent;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import com.youtubearchiver.youtubearchiver.utility.FXTooltipFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.time.temporal.ChronoUnit;

public class VideoControlPanel extends AnchorPane implements ICustomControl<VideoView>
{
    @FXML FontIcon downloadButton;
    @FXML ToggleButton playButton;
    @FXML ToggleButton stopButton;
    @FXML ToggleButton pauseButton;
    @FXML ToggleButton volumeButton;
    @FXML ToggleButton liveChatButton;
    @FXML ToggleButton commentsButton;
    @FXML Slider playbackSlider;
    @FXML Slider volumeSlider;
    @FXML Text playbackTimeText;
    @FXML HBox volumeControls;

    public VideoControlPanel()
    {

    }

    @FXML
    public void initialize()
    {
        // Media UI
        this.volumeControls.setPadding(new Insets(5));

        // Override Styles
        this.volumeButton.getStyleClass().clear();
        this.playButton.getStyleClass().clear();
        this.stopButton.getStyleClass().clear();
        this.pauseButton.getStyleClass().clear();
        this.liveChatButton.getStyleClass().clear();
        this.commentsButton.getStyleClass().clear();

        this.playButton.setOnAction(this::Play);
        this.pauseButton.setOnAction(this::Pause);
        this.stopButton.setOnAction(this::Stop);
        this.liveChatButton.setOnAction(this::ToggleLiveChat);
        this.commentsButton.setOnAction(this::ToggleComments);

        // Control Panel
        Tooltip.install(this.liveChatButton, FXTooltipFactory.CreateTooltip("Toggle Live Chat"));
        Tooltip.install(this.commentsButton, FXTooltipFactory.CreateTooltip("Toggle Comments"));
    }
    @Override
    public void LoadFXML()
    {
        var loader = new FXMLLoader(
                MainApplication.class.getResource(ApplicationViewNames.VideoControlPanelView));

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
    @Override
    public void Initialize(VideoView model)
    {

    }
    @Override
    public void Update(VideoView model)
    {

    }
    public void SetFromMediaPlayer(MediaPlayerEvent event)
    {
        var currentTime = java.time.Duration.of((long)event.eventData.currentTime.toMillis(), ChronoUnit.MILLIS);
        var totalTime = java.time.Duration.of((long)event.eventData.currentTime.toMillis(), ChronoUnit.MILLIS);

        this.playbackSlider.setValue(event.eventData.currentTime.toSeconds() / event.eventData.totalTime.toSeconds());
        this.playbackTimeText.setText(DateTimeHelpers.FormatTimeDuration(currentTime) + " / " +
                                      DateTimeHelpers.FormatTimeDuration(totalTime));

        switch (event.eventData.mediaStatus)
        {
            case UNKNOWN:
            case READY:
            case STALLED:
            case HALTED:
            break;
            case PAUSED:
            {
                this.pauseButton.setSelected(true);
                this.playButton.setSelected(false);
                this.stopButton.setSelected(false);
            }
            break;
            case PLAYING:
            {
                this.pauseButton.setSelected(false);
                this.playButton.setSelected(true);
                this.stopButton.setSelected(false);
            }
            break;
            case STOPPED:
            {
                this.pauseButton.setSelected(false);
                this.playButton.setSelected(false);
                this.stopButton.setSelected(true);
            }
            break;
            case DISPOSED:
            {
                this.pauseButton.setSelected(false);
                this.playButton.setSelected(false);
                this.stopButton.setSelected(false);
            }
            break;
            default:
                throw new UnhandledTypeException("Unhandled media player status: " +  event.eventData.mediaStatus);
        }
    }
    private void ToggleComments(ActionEvent actionEvent)
    {
        this.fireEvent(VideoControlEvent.ToggleComments(this.commentsButton.isSelected()));
    }
    private void ToggleLiveChat(ActionEvent actionEvent)
    {
        this.fireEvent(VideoControlEvent.ToggleLiveChat(this.liveChatButton.isSelected()));
    }
    private void Stop(ActionEvent actionEvent)
    {
        this.fireEvent(VideoControlEvent.ChangeState(false, true, false));
    }
    private void Pause(ActionEvent actionEvent)
    {
        this.fireEvent(VideoControlEvent.ChangeState(false, false, true));
    }
    private void Play(ActionEvent actionEvent)
    {
        this.fireEvent(VideoControlEvent.ChangeState(true, false, false));
    }

    public void Dispose()
    {

    }
}
