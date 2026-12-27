package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.ExitApplicationEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HeaderBar;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.snapfx.SnapFX;
import org.snapfx.dnd.DockDropVisualizationMode;
import org.snapfx.model.DockNode;
import org.snapfx.model.DockPosition;
import org.snapfx.model.DockSplitPane;

public class MainController implements IYoutubeArchiverController, IYoutubeArchiverStageController
{
    // Configuration, UI Services
    protected final YoutubeArchiverConfiguration configuration;
    protected final DialogService dialogService;

    @FXML private HeaderBar headerBar;
    @FXML private Node entityView;
    @FXML private Node entityListView;
    @FXML private Node systemOutputView;
    @FXML private AnchorPane rootPane;

    // SnapFX
    private DockNode entityNode;
    private DockNode entityListNode;
    private DockNode systemOutputNode;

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

    public void InitializeStageMenu(String title, double headerBarHeight)
    {
        // Create Menu Bar:  This goes in the HeaderBar
        var menuBar = new MenuBar();
        var fileMenu = new Menu("_File");
        var viewMenu = new Menu("_View");
        var helpMenu = new Menu("_Help");

        menuBar.getMenus().addAll(fileMenu, viewMenu, helpMenu);

        // Create Menu Items
        var configurationItem = FXHeaderFactory.CreateMenuItem("_Configuration", FontAwesome.GEAR);
        var exitItem = FXHeaderFactory.CreateMenuItem("_Exit", FontAwesome.CLOSE);

        var entityTreeItem = FXHeaderFactory.CreateMenuItem("_Database", FontAwesome.DATABASE);
        var entityListItem = FXHeaderFactory.CreateMenuItem("_Search", FontAwesome.SEARCH);
        var serviceRunnerItem = FXHeaderFactory.CreateMenuItem("_Service Runners", FontAwesome.SPINNER);
        var outputItem = FXHeaderFactory.CreateMenuItem("_Output", FontAwesome.TERMINAL);

        var aboutItem = FXHeaderFactory.CreateMenuItem("_About", FontAwesome.INFO_CIRCLE);
        var documentationItem = FXHeaderFactory.CreateMenuItem("_Documentation", FontAwesome.BOOK);

        configurationItem.setOnAction(event -> OnConfigurationClicked());
        exitItem.setOnAction(event -> OnExitClicked());

        entityTreeItem.setOnAction(event -> OnViewEntityTreeClicked());
        entityListItem.setOnAction(event -> OnViewEntityListClicked());
        serviceRunnerItem.setOnAction(event -> OnViewServiceRunnersClicked());
        outputItem.setOnAction(event -> OnViewOutputClicked());

        aboutItem.setOnAction(event -> OnAboutClicked());
        documentationItem.setOnAction(event -> OnDocumentationClicked());

        fileMenu.getItems().addAll(configurationItem, new SeparatorMenuItem(), exitItem);
        viewMenu.getItems().addAll(entityTreeItem, entityListItem, serviceRunnerItem, outputItem);
        helpMenu.getItems().addAll(aboutItem, documentationItem);

        // Complete Header Bar:  Adds the title, a brand icon, and the menu bar. Adjusts
        // to match for each window
        FXHeaderFactory.StyleHeaderBar(title, menuBar, this.headerBar, headerBarHeight);
    }

    public void InitializeSnapFX(final SnapFX snapFX)
    {
        // SnapFX Docking
        this.entityListNode = new DockNode(this.entityListView, "Search");
        this.entityNode = new DockNode(this.entityView, "Database (local)");
        this.systemOutputNode = new DockNode(this.systemOutputView, "System");

        this.entityListNode.setCloseable(false);
        this.entityNode.setCloseable(false);
        this.systemOutputNode.setCloseable(false);

        this.entityListNode.setFloatable(false);
        this.systemOutputNode.setFloatable(false);
        this.entityNode.setFloatable(false);

//        this.entityNode.setIcon(ApplicationIconFactory.GetFontIconImage(FontAwesome.DATABASE));
//        this.entityListNode.setIcon(ApplicationIconFactory.GetFontIconImage(FontAwesome.SEARCH));
//        this.systemOutputNode.setIcon(ApplicationIconFactory.GetFontIconImage(FontAwesome.TERMINAL));

        // Make entity list the primary root (seems to take up most width)
        snapFX.getDockGraph().setRoot(this.entityListNode);
        snapFX.getDockGraph().dock(this.systemOutputNode, this.entityListNode, DockPosition.BOTTOM);
        snapFX.getDockGraph().dock(this.entityNode, this.entityListNode, DockPosition.LEFT);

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

    public void StageResizeSnapFX(final SnapFX snapFX)
    {
        // TODO: Verify layout is correct!
        var splitter = (DockSplitPane)snapFX.getDockGraph().getRoot();
        splitter.setDividerPosition(0, 0.25);
    }

    public void Initialize(Object dataModel)
    {

    }
    public void ReInitializeData()
    {

    }
    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {

    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {

    }
    private void OnViewEntityTreeClicked()
    {

    }
    private void OnViewEntityListClicked()
    {

    }
    private void OnViewServiceRunnersClicked()
    {

    }
    private void OnViewOutputClicked()
    {
        this.systemOutputNode.getContent().requestFocus();
    }
    private void OnConfigurationClicked()
    {
        try
        {
            var model = new ConfigurationDialogModel(this.configuration, ApplicationViewNames.ConfigurationDialogView, "Configuration", "");

            this.dialogService.ShowModalDialog(model);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error opening configuration dialog: " + e.getMessage(), e);
        }
    }
    private void OnAboutClicked()
    {

    }
    private void OnDocumentationClicked()
    {

    }
    private void OnExitClicked()
    {
        // -> Exit (sequence)
        EventAggregator.GetEvent(ExitApplicationEvent.class)
                       .Publish(false);
    }

    public void Dispose()
    {

    }
}
