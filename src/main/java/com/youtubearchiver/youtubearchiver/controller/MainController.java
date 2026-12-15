package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.snapfx.SnapFX;
import org.snapfx.dnd.DockDropVisualizationMode;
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
    @FXML private Node primaryOutputView;
    @FXML private Node serviceOutputView;
    @FXML private AnchorPane rootPane;


    // UI Handling:  SnapFX Docking needs to be saved to file
    private final SnapFX snapFX;

    // SnapFX
    private DockNode entityNode;
    private DockNode entityListNode;
    private DockNode primaryOutputNode;
    private DockNode serviceOutputNode;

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
        this.primaryOutputNode = new DockNode(this.primaryOutputView, "System Output");
        this.serviceOutputNode = new DockNode(this.serviceOutputView, "Service Runners");

        this.entityNode.setFloatable(true);
        this.entityListNode.setFloatable(true);
        this.primaryOutputNode.setFloatable(true);
        this.serviceOutputNode.setFloatable(true);

        this.snapFX.getDockGraph().setRoot(this.entityNode);
        this.snapFX.getDockGraph().dock(this.entityListNode, this.entityNode, DockPosition.RIGHT);
        this.snapFX.getDockGraph().dock(this.primaryOutputNode, this.entityNode, DockPosition.BOTTOM);
        this.snapFX.getDockGraph().dock(this.serviceOutputNode, this.primaryOutputNode, DockPosition.RIGHT);

        this.snapFX.setDropVisualizationMode(DockDropVisualizationMode.ALL_ZONES);

        //this.snapFX.setLocked(true);

        // Build layout and set inside AnchorPane
        var layout = this.snapFX.buildLayout();

        AnchorPane.setRightAnchor(layout, 0.0);
        AnchorPane.setBottomAnchor(layout, 0.0);
        AnchorPane.setTopAnchor(layout, 0.0);
        AnchorPane.setLeftAnchor(layout, 0.0);

        this.rootPane.getChildren().clear();
        this.rootPane.getChildren().add(layout);
        this.snapFX.initialize(this.mainViewService.GetPrimaryStage());

        // Event Aggregator
        EventAggregator.GetEvent(LoadChannelTabEvent.class)
                       .Subscribe(this::OnTabLoaded);
        EventAggregator.GetEvent(LoadVideoTabEvent.class)
                       .Subscribe(this::OnTabLoaded);
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    public void OnConfigurationClicked(ActionEvent actionEvent) throws Exception
    {
        var model = new ConfigurationDialogModel(this.configuration, "configuration-dialog-view.fxml", "Configuration",
                                                 "");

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
            var stage = new Stage();
            var scene = new Scene(data.GetView());

            // Dispose
            stage.addEventHandler(WindowEvent.WINDOW_CLOSE_REQUEST, handler ->
            {
                // Dispose:  Controller will persist with the view. See ControllerFactory
                //           for where this occurs.

                // Detach View (it may be reused)
                scene.setRoot(new Region());
                stage.setScene(null);
            });

            stage.setTitle(data.header);
            stage.initOwner(this.mainViewService.GetPrimaryStage());
            stage.setScene(scene);
            stage.show();
        }
        catch (Exception e)
        {
            ApplicationLog.System()
                          .Error("Error loading entity view:  " + e.getMessage(), e)
                          .Publish();
        }
    }

    public void Dispose()
    {

    }
}
