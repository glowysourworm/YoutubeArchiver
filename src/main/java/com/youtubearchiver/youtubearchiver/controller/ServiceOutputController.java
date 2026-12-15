package com.youtubearchiver.youtubearchiver.controller;

import YoutubeArchiverDatabase.DatabaseModel.ServiceRunner;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerLog;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TabPane;
import org.snapfx.SnapFX;

public class ServiceOutputController implements IYoutubeArchiverController<Object>
{
    @FXML private ListView<ServiceRunner> serviceRunnerLV;
    @FXML private ListView<ServiceRunnerLog> serviceRunnerLogLV;
    @FXML private TabPane serviceTabs;

    @IocConstructor
    public ServiceOutputController()
    {
    }

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    ///
    /// @param model The data model for the controller
    @Override
    public void Initialize(DisplayDataModelBase<Object> model)
    {

    }

    public void InitializeSnapFX(SnapFX snapFX)
    {

    }

    /// Allows controller to unhook any listeners and dispose of other data hooks
    @Override
    public void Dispose()
    {

    }
}
