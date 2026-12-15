package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.model.UserModel;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.snapfx.SnapFX;
import org.snapfx.model.DockNode;
import org.snapfx.model.DockPosition;

public class MainController implements IYoutubeArchiverController<Object>
{
    // Configuration, UI Services
    protected final YoutubeArchiverConfiguration configuration;
    protected final MainViewService mainViewService;
    protected final DialogService dialogService;

    // UI Elements (main-view.fxml)
    //@FXML private TabPane mainTabPane;

    @FXML private Node entityView;
    @FXML private Node entityListView;
    @FXML private AnchorPane rootPane;


    // UI Handling:  SnapFX Docking needs to be saved to file
    private final SnapFX snapFX;

    // SnapFX
    private DockNode entityNode;
    private DockNode entityListNode;

    @IocConstructor
    public MainController(YoutubeArchiverConfiguration configuration,
                          MainViewService mainViewService,
                          DialogService dialogService)
    {
        this.configuration = configuration;
        this.mainViewService = mainViewService;
        this.dialogService = dialogService;

        // Must wait for fxml code to compile (see @FXML initialize)

        this.snapFX = new SnapFX();
    }

    @FXML
    protected void initialize()
    {
        // SnapFX Docking
        this.entityNode = new DockNode(this.entityView, "Youtube Archiver (local)");
        this.entityListNode = new DockNode(this.entityListView, "Youtube Entities");

        this.snapFX.getDockGraph().setRoot(this.entityNode);
        this.snapFX.getDockGraph().dock(this.entityListNode, this.entityNode, DockPosition.RIGHT);

        //this.snapFX.setLocked(true);

        this.snapFX.initialize(this.mainViewService.GetPrimaryStage());

        // Build layout and set inside AnchorPane
        var layout = this.snapFX.buildLayout();

        AnchorPane.setRightAnchor(layout, 0.0);
        AnchorPane.setTopAnchor(layout, 0.0);
        AnchorPane.setLeftAnchor(layout, 0.0);
        AnchorPane.setBottomAnchor(layout, 0.0);

        this.rootPane.getChildren().add(layout);

        // Event Aggregator
        EventAggregator.GetEvent(LoadChannelTabEvent.class).Subscribe(this::OnTabLoaded);
        EventAggregator.GetEvent(LoadVideoTabEvent.class).Subscribe(this::OnTabLoaded);
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    public void OnConfigurationClicked(ActionEvent actionEvent) throws Exception
    {
        var model = new ConfigurationDialogModel(this.configuration, "configuration-dialog-view.fxml", "Configuration", "");

        this.dialogService.ShowModalDialog(model);
    }
    public void OnAboutClicked(ActionEvent actionEvent)
    {

    }
    public void OnDocumentationClicked(ActionEvent actionEvent)
    {

    }

    private <T> void OnTabLoaded(DisplayDataModelBase<T> data)
    {
        try
        {
            // Video
            if (data.getClass().getSimpleName().equals(VideoModel.class.getSimpleName()))
            {
                var stage = new  Stage();
                var scene = new Scene(data.GetView());

                // Dispose
                stage.onCloseRequestProperty().addListener(obs -> data.GetController().Dispose());

                stage.setTitle(data.header);
                stage.initOwner(this.mainViewService.GetPrimaryStage());
                stage.setScene(scene);
                stage.show();
            }

            // Channel
            else if (data.getClass().getSimpleName().equals(ChannelModel.class.getSimpleName()))
            {
                var stage = new  Stage();
                var scene = new Scene(data.GetView());

                stage.initOwner(this.mainViewService.GetPrimaryStage());

                // Dispose
                stage.onCloseRequestProperty().addListener(obs -> data.GetController().Dispose());

                stage.setTitle(data.header);
                stage.show();
            }

            // User
            else if (data.getClass().getSimpleName().equals(UserModel.class.getSimpleName()))
            {
//                var view = this.mainViewService.loadUser`((ChannelModel)data.model);
//                var dockNode = this.snapFX.dock(view, data.header);
//
//                // Keep these for running disposal code
//                this.channelNodes.add(dockNode);
            }

            else
                ApplicationLog.System().Error("Unhandled entity type:  " + data.model.getClass().getSimpleName()).Publish();
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error loading entity view:  " + e.getMessage(), e).Publish();
        }
    }

    public void Dispose()
    {

    }
}
