package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.AnchorPane;
import org.snapfx.SnapFX;
import org.snapfx.dnd.DockDropVisualizationMode;
import org.snapfx.model.DockNode;
import org.snapfx.model.DockPosition;

public class MainController implements IYoutubeArchiverController<Object>, IYoutubeArchiverStageController
{
    // Configuration, UI Services
    protected final YoutubeArchiverConfiguration configuration;
    protected final DialogService dialogService;

    @FXML private Node entityView;
    @FXML private Node entityListView;
    @FXML private Node primaryOutputView;
    @FXML private Node serviceOutputView;
    @FXML private AnchorPane rootPane;

    // SnapFX
    private DockNode entityNode;
    private DockNode entityListNode;
    private DockNode primaryOutputNode;
    private DockNode serviceOutputNode;

    @IocConstructor
    public MainController(YoutubeArchiverConfiguration configuration,
                          DialogService dialogService)
    {
        this.configuration = configuration;
        this.dialogService = dialogService;

        // Must wait for fxml code to compile (see @FXML initialize)
    }

    @FXML
    protected void initialize()
    {
    }

    public void InitializeSnapFX(final SnapFX snapFX)
    {
        // SnapFX Docking
        this.entityNode = new DockNode(this.entityView, "Youtube Archiver (local)");
        this.entityListNode = new DockNode(this.entityListView, "Youtube Entities");
        this.primaryOutputNode = new DockNode(this.primaryOutputView, "System Output");
        this.serviceOutputNode = new DockNode(this.serviceOutputView, "Service Runners");

        snapFX.getDockGraph().setRoot(this.entityNode);
        snapFX.getDockGraph().dock(this.entityListNode, this.entityNode, DockPosition.RIGHT);
        snapFX.getDockGraph().dock(this.primaryOutputNode, this.entityNode, DockPosition.BOTTOM);
        snapFX.getDockGraph().dock(this.serviceOutputNode, this.primaryOutputNode, DockPosition.RIGHT);

        snapFX.setDropVisualizationMode(DockDropVisualizationMode.DEFAULT);

        // Build layout and set inside AnchorPane
        var layout = snapFX.buildLayout();

        AnchorPane.setRightAnchor(layout, 0.0);
        AnchorPane.setBottomAnchor(layout, 0.0);
        AnchorPane.setTopAnchor(layout, 0.0);
        AnchorPane.setLeftAnchor(layout, 0.0);

        this.rootPane.getChildren().clear();
        this.rootPane.getChildren().add(layout);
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

    public void Dispose()
    {

    }
}
