package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverStageController;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.media.MediaPlayer;
import org.snapfx.SnapFX;
import org.snapfx.dnd.DockDropVisualizationMode;
import org.snapfx.model.DockNode;

public class VideoController implements IYoutubeArchiverController<VideoView>, IYoutubeArchiverStageController
{
    private final YoutubeArchiverConfiguration configuration;

    @FXML AnchorPane dockPane;
    @FXML Node videoLiveChatView;
    @FXML Node videoPlayerView;

    @FXML GridPane layoutContainer;

    // Data Source(s)
    private VideoModel primaryModel;

    // Media (video player)
    private MediaPlayer mediaPlayer;
    private Image mediaThumbnail;

    // SnapFX
    DockNode liveChatNode;
    DockNode playerNode;

    @IocConstructor
    public VideoController(YoutubeArchiverConfiguration configuration)
    {
        this.configuration = configuration;
    }

    @FXML
    private void initialize()
    {
    }

    public void Initialize(DisplayDataModelBase<VideoView> model)
    {

    }

    /// Allows controllers to provide a setup for SnapFX. This will be inside of a new window so the
    /// controller must provide a layout for the window.
    /// @param snapFX Primary application SnapFX instance
    @Override
    public void InitializeSnapFX(SnapFX snapFX)
    {
        // SnapFX Docking
        this.playerNode = new DockNode(this.videoPlayerView,"Video Player");
        this.liveChatNode = new DockNode(this.videoLiveChatView, "Live Chat");

        snapFX.getDockGraph().setRoot(this.playerNode);
        //snapFX.getDockGraph().dock(this.liveChatNode, this.playerNode, DockPosition.RIGHT);

        snapFX.setDropVisualizationMode(DockDropVisualizationMode.DEFAULT);

        // Build layout and set inside AnchorPane
        var layout = snapFX.buildLayout();

        AnchorPane.setRightAnchor(layout, 0.0);
        AnchorPane.setBottomAnchor(layout, 0.0);
        AnchorPane.setTopAnchor(layout, 0.0);
        AnchorPane.setLeftAnchor(layout, 0.0);

        this.dockPane.getChildren().clear();
        this.dockPane.getChildren().add(layout);
    }

    public void Dispose()
    {
        // Unhook Listeners
        //this.youtubeDownloaderService.AddListener_VideoDownloadComplete(this::OnYoutubeVideoDownloadComplete);
    }
    public void OnVideoUpdateClicked(ActionEvent actionEvent)
    {

    }
    public void OnVideoDownloadClicked(ActionEvent actionEvent)
    {

    }
    public void OnCloseClicked(ActionEvent actionEvent)
    {

    }
    public void OnVideoClicked(ActionEvent actionEvent)
    {

    }
    public void OnLiveChatClicked(ActionEvent actionEvent)
    {

    }
    public void OnCommentsClicked(ActionEvent actionEvent)
    {

    }
    public void OnDescriptionClicked(ActionEvent actionEvent)
    {

    }
    public void OnDetailsClicked(ActionEvent actionEvent)
    {

    }
    public void OnLayoutDefaultClicked(ActionEvent actionEvent)
    {

    }
}
