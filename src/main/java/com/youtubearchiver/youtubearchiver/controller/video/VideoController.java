package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import com.youtubearchiver.youtubearchiver.MainUIService;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverStageController;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.controller.event.MediaPlayerEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.ui.customControl.VideoControlPanel;
import com.youtubearchiver.youtubearchiver.ui.customControl.event.VideoControlEvent;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.RowConstraints;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.snapfx.SnapFX;
import org.snapfx.dnd.DockDropVisualizationMode;
import org.snapfx.model.DockNode;
import org.snapfx.model.DockPosition;

public class VideoController implements IYoutubeArchiverController, IYoutubeArchiverStageController
{
    private final YoutubeArchiverConfiguration configuration;
    private final MainUIService mainUIService;

    @FXML HeaderBar headerBar;
    @FXML GridPane layoutRoot;
    @FXML AnchorPane dockPane;
    @FXML Node videoLiveChatView;
    @FXML Node videoPlayerView;
    @FXML Node videoCommentsView;
    @FXML VideoControlPanel videoControlPanel;
    @FXML RowConstraints headerBarRow;

    // SnapFX
    SnapFX snapFX;
    DockNode liveChatNode;
    DockNode commentsNode;
    DockNode playerNode;

    // Model
    VideoModel model;

    @IocConstructor
    public VideoController(YoutubeArchiverConfiguration configuration,  MainUIService mainUIService)
    {
        this.configuration = configuration;
        this.mainUIService = mainUIService;
    }

    @FXML
    private void initialize()
    {
        this.videoControlPanel.LoadFXML();
        this.videoControlPanel.Initialize(this.model.model);

        // UI Events
        this.layoutRoot.addEventHandler(MediaPlayerEvent.VolumeChanged, this::OnMediaPlayerEvent);
        this.layoutRoot.addEventHandler(MediaPlayerEvent.TimeChanged, this::OnMediaPlayerEvent);
        this.layoutRoot.addEventHandler(MediaPlayerEvent.StatusChanged, this::OnMediaPlayerEvent);

        this.layoutRoot.addEventHandler(VideoControlEvent.ChangeCurrentTime, this::OnVideoControlEvent);
        this.layoutRoot.addEventHandler(VideoControlEvent.ChangeState, this::OnVideoControlEvent);
        this.layoutRoot.addEventHandler(VideoControlEvent.ChangeVolume, this::OnVideoControlEvent);
        this.layoutRoot.addEventHandler(VideoControlEvent.ToggleLiveChat, this::OnVideoToggleLiveChat);
        this.layoutRoot.addEventHandler(VideoControlEvent.ToggleComments, this::OnVideoToggleComments);
    }

    public void Initialize(Object dataModel)
    {
        this.model = (VideoModel) dataModel;
    }

    public void ReInitializeData()
    {

    }

    public void InitializeStageMenu(String title, double headerBarHeight)
    {
        var menuBar = new MenuBar();

        var videoMenu = new Menu("_Video");
        var viewMenu = new Menu("_View");

        menuBar.getMenus()
               .addAll(videoMenu, viewMenu);

        var updateItem = FXHeaderFactory.CreateMenuItem("_Update", FontAwesome.CLOCK_O);
        var downloadItem = FXHeaderFactory.CreateMenuItem("_Download", FontAwesome.DOWNLOAD);
        var closeItem = FXHeaderFactory.CreateMenuItem("_Exit", FontAwesome.CLOSE);

        var videoItem = FXHeaderFactory.CreateMenuItem("_Video", FontAwesome.YOUTUBE_PLAY);
        var liveChatItem = FXHeaderFactory.CreateMenuItem("_Live Chat", FontAwesome.COMMENTS_O);
        var commentsItem = FXHeaderFactory.CreateMenuItem("_Comments", FontAwesome.COMMENT_O);
        var descriptionItem = FXHeaderFactory.CreateMenuItem("_Description", FontAwesome.PENCIL_SQUARE);
        var detailsItem = FXHeaderFactory.CreateMenuItem("_Details", FontAwesome.INFO_CIRCLE);

        videoItem.setOnAction(event -> ToggleView(this.playerNode));
        liveChatItem.setOnAction(event -> ToggleView(this.liveChatNode));
        commentsItem.setOnAction(event -> ToggleView(this.commentsNode));

        videoMenu.getItems().addAll(updateItem, downloadItem, new SeparatorMenuItem(), closeItem);
        viewMenu.getItems().addAll(videoItem, liveChatItem, commentsItem, descriptionItem, detailsItem);

        FXHeaderFactory.StyleHeaderBar(title, menuBar, this.headerBar, headerBarHeight);
    }

    public void InitializeSnapFX(SnapFX snapFX)
    {
        // SnapFX Instance
        this.snapFX = snapFX;

        // SnapFX Docking
        this.playerNode = new DockNode(this.videoPlayerView, "Video Player");
        this.liveChatNode = new DockNode(this.videoLiveChatView, "Live Chat");
        this.commentsNode = new DockNode(this.videoCommentsView, "Comments");

        snapFX.getDockGraph().setRoot(this.playerNode);
        snapFX.getDockGraph().dock(this.liveChatNode, this.playerNode, DockPosition.RIGHT);
        snapFX.getDockGraph().dock(this.commentsNode, this.playerNode, DockPosition.BOTTOM);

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

    public void StageResizeSnapFX(final SnapFX snapFX)
    {
    }

    private void ToggleView(DockNode node)
    {
        if (this.snapFX.getHiddenNodes().contains(node))
            this.snapFX.restore(node);
        else
            this.snapFX.hide(node);
    }

    private void OnMediaPlayerEvent(MediaPlayerEvent event)
    {
        this.videoControlPanel.SetFromMediaPlayer(event);
    }
    private void OnVideoControlEvent(VideoControlEvent event)
    {
        this.mainUIService
            .GetController(VideoPlayerController.class, this.model.id)
            .ApplyVideoControlEvent(event);
    }
    private void OnVideoToggleComments(VideoControlEvent event)
    {
        this.ToggleView(this.commentsNode);
    }
    private void OnVideoToggleLiveChat(VideoControlEvent event)
    {
        this.ToggleView(this.liveChatNode);
    }
    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {
    }
    public void Dispose()
    {
        this.layoutRoot.removeEventHandler(MediaPlayerEvent.TimeChanged, this::OnMediaPlayerEvent);
        this.layoutRoot.removeEventHandler(MediaPlayerEvent.StatusChanged, this::OnMediaPlayerEvent);

        this.layoutRoot.removeEventHandler(VideoControlEvent.ChangeCurrentTime, this::OnVideoControlEvent);
        this.layoutRoot.removeEventHandler(VideoControlEvent.ChangeState, this::OnVideoControlEvent);
        this.layoutRoot.removeEventHandler(VideoControlEvent.ChangeVolume, this::OnVideoControlEvent);
        this.layoutRoot.removeEventHandler(VideoControlEvent.ToggleLiveChat, this::OnVideoToggleLiveChat);
        this.layoutRoot.removeEventHandler(VideoControlEvent.ToggleComments, this::OnVideoToggleComments);
    }
}
