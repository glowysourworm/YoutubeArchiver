package com.youtubearchiver.youtubearchiver.controller.video;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverStageController;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.utility.FXMenuItemFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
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

    public void InitializeStageMenu(String title)
    {
        var menuBar = new MenuBar();

        var videoMenu = new Menu("_Video");
        var layoutMenu = new Menu("_Layout");

        menuBar.getMenus().addAll(videoMenu, layoutMenu);

        var updateItem = FXMenuItemFactory.CreateItem("_Update", FontAwesome.CLOCK_O);
        var downloadItem = FXMenuItemFactory.CreateItem("_Download", FontAwesome.DOWNLOAD);
        var closeItem = FXMenuItemFactory.CreateItem("_Exit", FontAwesome.CLOSE);

        var videoItem = FXMenuItemFactory.CreateItem("_Video", FontAwesome.YOUTUBE_PLAY);
        var liveChatItem = FXMenuItemFactory.CreateItem("_Live Chat", FontAwesome.COMMENTS);
        var commentsItem = FXMenuItemFactory.CreateItem("_Comments", FontAwesome.COMMENT_O);
        var descriptionItem = FXMenuItemFactory.CreateItem("_Description", FontAwesome.PENCIL_SQUARE);
        var detailsItem = FXMenuItemFactory.CreateItem("_Details", FontAwesome.INFO_CIRCLE);

        videoMenu.getItems().addAll(updateItem, downloadItem, new SeparatorMenuItem(), closeItem);
        layoutMenu.getItems().addAll(videoItem, liveChatItem, commentsItem, descriptionItem, detailsItem);

        var container = new HBox(new Label(title), menuBar);

        HeaderBar.setAlignment(container, Pos.CENTER_LEFT);
        HeaderBar.setMargin(container, new Insets(0, 8, 0, 8));

        this.headerBar.getStyleClass().add("menu-bar");
        this.headerBar.setLeft(container);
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
