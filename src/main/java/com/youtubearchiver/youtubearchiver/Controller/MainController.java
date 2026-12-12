package com.youtubearchiver.youtubearchiver.Controller;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.Event.LoadChannelTabEvent;
import com.youtubearchiver.youtubearchiver.Event.LoadVideoTabEvent;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.Model.DisplayDataModelBase;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Arrays;

public class MainController implements IYoutubeArchiverController<Object>
{
    // Configuration, UI Services
    protected Configuration configuration;
    protected MainViewService mainViewService;

    // UI Elements (main-view.fxml)
    @FXML private SplitPane mainSplitPane;
    @FXML private VBox bottomPane;
    @FXML private AnchorPane outputView;
    @FXML private Button toggleConsoleButton;
    @FXML private ToolBar bottomToolbar;
    @FXML private TabPane mainTabPane;

    // UI Handling
    private boolean showingOutput;
    private double dividerPosition;

    public MainController()
    {
        // Must wait for fxml code to compile (see @FXML initialize)

        // Initial value for console output
        this.showingOutput = true;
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
