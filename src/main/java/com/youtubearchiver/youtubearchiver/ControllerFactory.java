package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import javafx.stage.Stage;

public class ControllerFactory
{
    private final Configuration applicationConfiguration;
    private final MainViewService mainViewService;
    private final Stage primaryStage;

    public ControllerFactory(Configuration configuration, MainViewService mainViewService, Stage primaryStage)
    {
        this.applicationConfiguration = configuration;
        this.mainViewService = mainViewService;
        this.primaryStage = primaryStage;
    }

    /// Method to create controller(s) with default constructors.  TODO: Lookup dependency injection framework
    /// @param type Class type for the controller
    /// @return Initialized controller of type IYoutubeArchiverController
    /// @param <T> Type of controller
    /// @throws Exception Unable to construct type, or the configuration was not yet set (see SetConfiguration)
    public <T extends IYoutubeArchiverController> IYoutubeArchiverController CreateController(Class<?> type) throws Exception
    {
        if (applicationConfiguration == null)
            throw new Exception("Application configuration not yet set");

        try
        {
            for (var constructor : type.getConstructors())
            {
                if (constructor.getParameterTypes().length == 0)
                {
                    var controller = (IYoutubeArchiverController)constructor.newInstance((Object[])null);

                    controller.Initialize(applicationConfiguration);
                    controller.SetUI(this.primaryStage, this.mainViewService);

                    return controller;
                }
            }
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error constructing (controller) type:  " + type.getName(), e));
            throw e;
        }

        throw new Exception("Unable to create controller of type:  " + type.getName());
    }
}
