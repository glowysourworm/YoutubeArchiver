package com.youtubearchiver.youtubearchiver.controller.channel;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverStageController;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;
import com.youtubearchiver.youtubearchiver.utility.FXImageFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HeaderBar;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.snapfx.SnapFX;
import org.snapfx.dnd.DockDropVisualizationMode;
import org.snapfx.model.DockNode;
import org.snapfx.model.DockPosition;

public class ChannelController implements IYoutubeArchiverController<ChannelView>, IYoutubeArchiverStageController
{
    @FXML private HeaderBar headerBar;
    @FXML private Node channelVideoListView;
    @FXML private Node videoDetailsView;
    @FXML private AnchorPane dockPane;
    @FXML private ImageView channelImageView;
    @FXML private Label channelTitleLabel;

    ObservableList<VideoView> videoListSource;

    private ChannelModel channelModel;

    private DockNode videoListNode;
    private DockNode videoDetailsNode;

    public ChannelController()
    {
        // Data Sources
        this.videoListSource = FXCollections.observableArrayList();
    }

    @FXML
    private void initialize()
    {
        var channel = this.channelModel.model;

        // Channel Banner
        if (channel.getImageURL() != null)
        {
            this.channelImageView.setFitWidth(80);
            this.channelImageView.setFitHeight(80);
            this.channelImageView.setImage(FXImageFactory.GetImage(channel.getImageURL(), false, true, 80, 80));
        }

        this.channelTitleLabel.setText(channel.getName());
    }

    public void Initialize(DisplayDataModelBase<ChannelView> dataModel)
    {
        this.channelModel = (ChannelModel)dataModel;

        this.videoListSource.clear();
        this.videoListSource.addAll(this.channelModel.videos);
    }
    public void InitializeStageMenu(String title, double headerBarHeight)
    {
        var menuBar = new MenuBar();

        var channelMenu = new Menu("_Channel");
        var layoutMenu = new Menu("_Layout");

        menuBar.getMenus().addAll(channelMenu, layoutMenu);

        var updateItem = FXHeaderFactory.CreateMenuItem("_Update", FontAwesome.CLOCK_O);
        var downloadItem = FXHeaderFactory.CreateMenuItem("_Download", FontAwesome.DOWNLOAD);
        var closeItem = FXHeaderFactory.CreateMenuItem("_Exit", FontAwesome.CLOSE);

        var channelItem = FXHeaderFactory.CreateMenuItem("_Channel", FontAwesome.YOUTUBE_PLAY);
        var videoListItem = FXHeaderFactory.CreateMenuItem("_Video List", FontAwesome.LIST);
        var detailsItem = FXHeaderFactory.CreateMenuItem("_Video Details", FontAwesome.INFO_CIRCLE);

        channelMenu.getItems().addAll(updateItem, downloadItem, new SeparatorMenuItem(), closeItem);
        layoutMenu.getItems().addAll(channelItem, videoListItem, detailsItem);

        FXHeaderFactory.StyleHeaderBar(title, menuBar,this.headerBar, headerBarHeight);
    }
    public void InitializeSnapFX(SnapFX snapFX)
    {
        // SnapFX Docking
        this.videoListNode = new DockNode(this.channelVideoListView, "Channel Video List");
        this.videoDetailsNode = new DockNode(this.videoDetailsView, "Video Details");

        snapFX.getDockGraph().setRoot(this.videoListNode);
        snapFX.getDockGraph().dock(this.videoDetailsNode, this.videoListNode, DockPosition.RIGHT);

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

    }
}
