package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverStageController;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;
import javafx.event.ActionEvent;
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

public class VideoController implements IYoutubeArchiverController<VideoView>, IYoutubeArchiverStageController
{
    private final YoutubeArchiverConfiguration configuration;

    @FXML HeaderBar headerBar;
    @FXML GridPane layoutRoot;
    @FXML AnchorPane dockPane;
    @FXML Node videoLiveChatView;
    @FXML Node videoPlayerView;
    @FXML RowConstraints headerBarRow;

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

    public void InitializeStageMenu(String title, double headerBarHeight)
    {
        var menuBar = new MenuBar();

        var videoMenu = new Menu("_Video");
        var layoutMenu = new Menu("_Layout");

        menuBar.getMenus().addAll(videoMenu, layoutMenu);

        var updateItem = FXHeaderFactory.CreateMenuItem("_Update", FontAwesome.CLOCK_O);
        var downloadItem = FXHeaderFactory.CreateMenuItem("_Download", FontAwesome.DOWNLOAD);
        var closeItem = FXHeaderFactory.CreateMenuItem("_Exit", FontAwesome.CLOSE);

        var videoItem = FXHeaderFactory.CreateMenuItem("_Video", FontAwesome.YOUTUBE_PLAY);
        var liveChatItem = FXHeaderFactory.CreateMenuItem("_Live Chat", FontAwesome.COMMENTS);
        var commentsItem = FXHeaderFactory.CreateMenuItem("_Comments", FontAwesome.COMMENT_O);
        var descriptionItem = FXHeaderFactory.CreateMenuItem("_Description", FontAwesome.PENCIL_SQUARE);
        var detailsItem = FXHeaderFactory.CreateMenuItem("_Details", FontAwesome.INFO_CIRCLE);

        videoMenu.getItems().addAll(updateItem, downloadItem, new SeparatorMenuItem(), closeItem);
        layoutMenu.getItems().addAll(videoItem, liveChatItem, commentsItem, descriptionItem, detailsItem);

        FXHeaderFactory.StyleHeaderBar(title,menuBar,this.headerBar, headerBarHeight);
    }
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
    public void StageResizeSnapFX(final SnapFX snapFX)
    {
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
