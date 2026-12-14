package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfigurationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.StatusBar;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Arrays;

public class MainController implements IYoutubeArchiverController<Object>
{
    // Configuration, UI Services
    protected final YoutubeArchiverConfiguration configuration;
    protected final MainViewService mainViewService;
    protected final DialogService dialogService;

    // UI Elements (main-view.fxml)
    @FXML private SplitPane mainSplitPane;
    @FXML private VBox bottomPane;
    @FXML private AnchorPane outputView;
    @FXML private Button toggleConsoleButton;
    @FXML private TabPane mainTabPane;
    @FXML private StatusBar statusBar;

    // UI Handling
    private boolean showingOutput;
    private double dividerPosition;

    @IocConstructor
    public MainController(YoutubeArchiverConfiguration configuration,
                          MainViewService mainViewService,
                          DialogService dialogService)
    {
        this.configuration = configuration;
        this.mainViewService = mainViewService;
        this.dialogService = dialogService;

        // Must wait for fxml code to compile (see @FXML initialize)

        // Initial value for console output
        this.showingOutput = true;

        // Status Message
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(message ->
        {
            Platform.runLater(() -> this.statusBar.setText(message));
        });
    }

    @FXML
    protected void initialize()
    {
        // UI Handling
        this.dividerPosition = 0.0;

        // Split Pane Dividers:  Hide / Show Console requires a listener
        this.mainSplitPane
            .getDividers()
            .forEach(divider ->
        {
            // This was necessary because of the CSS handlers that don't work for locking the divider
            //
            divider.positionProperty()
                    .addListener((observable, oldValue, newValue) ->
                    {
                        // Show
                        if (this.showingOutput)
                            this.mainSplitPane.setDividerPositions(newValue.doubleValue());

                        // Hide (the divider position is probably thought of as UI coordinates)
                        else
                            this.mainSplitPane.setDividerPositions(1);
                    });
        });

        // UI Styling
        var icon = new FontIcon(FontAwesome.TERMINAL);
        icon.setStroke(Color.BLACK);
        icon.setFill(Color.BLACK);

        this.toggleConsoleButton.setGraphic(icon);

        // Event Aggregator
        EventAggregator.GetEvent(LoadChannelTabEvent.class).Subscribe(this::OnTabLoaded);
        EventAggregator.GetEvent(LoadVideoTabEvent.class).Subscribe(this::OnTabLoaded);
    }

    public void Initialize(DisplayDataModelBase<Object> dataModel)
    {

    }

    @FXML
    protected void onToggleConsoleClicked()
    {
        var nextDividerPosition = 0.0;

        // -> Hide
        if (this.showingOutput)
        {
            // Removes the console
            this.bottomPane.getChildren().remove(this.outputView);

            // Save divider position
            this.dividerPosition = Arrays.stream(this.mainSplitPane.getDividerPositions()).findFirst().getAsDouble();

            // Lock the divider
            this.showingOutput = !this.showingOutput;

            // Collapse
            nextDividerPosition = 1.0;
        }

        // -> Show
        else
        {
            // Removes the console
            this.bottomPane.getChildren().add(this.outputView);

            // Unlock the divider
            this.showingOutput = !this.showingOutput;

            // Restore
            nextDividerPosition = this.dividerPosition;
        }

        // -> Divider Position (calls handler)
        this.mainSplitPane.setDividerPositions(nextDividerPosition);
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
        var tab = new Tab(data.header);
        tab.setClosable(true);
        tab.setContent(data.GetView());

        // IYoutubeArchiverController -> Dispose()
        tab.setOnClosed(event ->
        {
            // Dispose any listener hooks or shared references
            //
            data.GetController().Dispose();
        });

        this.mainTabPane.getTabs().add(tab);
    }

    public void Dispose()
    {

    }
}
