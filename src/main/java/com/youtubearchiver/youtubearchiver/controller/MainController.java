package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.utility.ApplicationLog;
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

        var importMenu = FXHeaderFactory.CreateMenu("_Import", FontAwesome.DOWNLOAD);
        var exportMenu = FXHeaderFactory.CreateMenu("_Export", FontAwesome.UPLOAD);

        menuBar.getMenus().addAll(fileMenu, viewMenu, helpMenu);

        // Create Menu Items
        var configurationItem = FXHeaderFactory.CreateMenuItem("_Configuration", FontAwesome.GEAR);
        var exitItem = FXHeaderFactory.CreateMenuItem("_Exit", FontAwesome.CLOSE);

        var importChannelsItem = FXHeaderFactory.CreateMenuItem("_Channels", FontAwesome.TELEVISION);
        var exportChannelsItem = FXHeaderFactory.CreateMenuItem("_Channels", FontAwesome.TELEVISION);

        importMenu.getItems().add(importChannelsItem);
        exportMenu.getItems().add(exportChannelsItem);

        var entityTreeItem = FXHeaderFactory.CreateMenuItem("_Database", FontAwesome.DATABASE);
        var entityListItem = FXHeaderFactory.CreateMenuItem("_Search", FontAwesome.SEARCH);
        var serviceRunnerItem = FXHeaderFactory.CreateMenuItem("_Service Runners", FontAwesome.SPINNER);
        var outputItem = FXHeaderFactory.CreateMenuItem("_Output", FontAwesome.TERMINAL);

        var aboutItem = FXHeaderFactory.CreateMenuItem("_About", FontAwesome.INFO_CIRCLE);
        var documentationItem = FXHeaderFactory.CreateMenuItem("_Documentation", FontAwesome.BOOK);

        configurationItem.setOnAction(event -> OnConfigurationClicked());
        importChannelsItem.setOnAction(event -> OnImportChannelsClicked());
        exportChannelsItem.setOnAction(event -> OnExportChannelsClicked());
        exitItem.setOnAction(event -> OnExitClicked());

        entityTreeItem.setOnAction(event -> OnViewEntityTreeClicked());
        entityListItem.setOnAction(event -> OnViewEntityListClicked());
        serviceRunnerItem.setOnAction(event -> OnViewServiceRunnersClicked());
        outputItem.setOnAction(event -> OnViewOutputClicked());

        aboutItem.setOnAction(event -> OnAboutClicked());
        documentationItem.setOnAction(event -> OnDocumentationClicked());

        fileMenu.getItems().addAll(configurationItem, importMenu, exportMenu, new SeparatorMenuItem(), exitItem);
        viewMenu.getItems().addAll(entityTreeItem, entityListItem, serviceRunnerItem, outputItem);
        helpMenu.getItems().addAll(aboutItem, documentationItem);

        // Complete Header Bar:  Adds the title, a brand icon, and the menu bar. Adjusts
        // to match for each window
        FXHeaderFactory.StyleHeaderBar(title, menuBar, this.headerBar, headerBarHeight);
    }

    public void InitializeSnapFX(final SnapFX snapFX)
    {
        // SnapFX Docking
        this.entityNode = new DockNode(this.entityView, "Database (local)");
        this.entityListNode = new DockNode(this.entityListView, "Search");
        this.systemOutputNode = new DockNode(this.systemOutputView, "System");

        this.entityNode.setCloseable(false);
        this.entityListNode.setCloseable(false);
        this.systemOutputNode.setCloseable(false);

        this.entityNode.setFloatable(false);
        this.entityListNode.setFloatable(false);
        this.systemOutputNode.setFloatable(false);

//        this.entityNode.setIcon(ApplicationIconFactory.GetFontIconImage(FontAwesome.DATABASE));
//        this.entityListNode.setIcon(ApplicationIconFactory.GetFontIconImage(FontAwesome.SEARCH));
//        this.systemOutputNode.setIcon(ApplicationIconFactory.GetFontIconImage(FontAwesome.TERMINAL));

        // Make entity list the primary root (seems to take up most width)
        snapFX.getDockGraph().setRoot(this.entityNode);
        snapFX.getDockGraph().dock(this.systemOutputNode, this.entityNode, DockPosition.BOTTOM);
        snapFX.getDockGraph().dock(this.entityListNode, this.entityNode, DockPosition.RIGHT);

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
        var splitter = (DockSplitPane)snapFX.getDockGraph().getRoot();

        // Splitter Resizing:  The splitters are set depending on what the user changes; but the default configuration will
        //                     be the layout from this controller code.
        //
        // Thanks to Beowolve from SnapFX for his hard work on the docker!
        //
        // Code from issue: https://github.com/Beowolve/SnapFX/issues/17#issuecomment-8123568786
        //

        // Resize the horizontal divider
        splitter.setDividerPosition(0, 0.65);

        // Resize the vertical divider
        if (!splitter.getChildren().isEmpty() &&
             splitter.getChildren().getFirst() instanceof DockSplitPane topSplitter &&
             topSplitter.getChildren().size() == 2)
             topSplitter.setDividerPosition(0, 0.25);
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
    private void OnExportChannelsClicked()
    {

    }
    private void OnImportChannelsClicked()
    {

    }
    private void OnConfigurationClicked()
    {
        try
        {
            var model = new ConfigurationDialogModel(this.configuration, ApplicationViewNames.ConfigurationDialogView, "Configuration");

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
