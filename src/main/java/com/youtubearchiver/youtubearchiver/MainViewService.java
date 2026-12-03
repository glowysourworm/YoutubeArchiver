package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Configuration;
import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public class MainViewService
{
    private final Configuration configuration;
    private final ControllerFactory controllerFactory;

    public MainViewService(Configuration configuration, Stage primaryStage)
    {
        this.configuration = configuration;
        this.controllerFactory = new ControllerFactory(configuration, this, primaryStage);
    }

    public Parent LoadMainView() throws IOException, IllegalStateException
    {
        return LoadImpl("main-view.fxml");
    }

    public Parent LoadChannelView() throws IOException, IllegalStateException
    {
        return LoadImpl("channel-view.fxml");
    }

    public Parent LoadVideoView() throws IOException, IllegalStateException
    {
        return LoadImpl("video-view.fxml");
    }

    private Parent LoadImpl(String viewName) throws IOException
    {
        // FXML Loader
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource(viewName));

        // -> Set Controller Factory
        fxmlLoader.setControllerFactory(type -> CreateControllerImpl((Class<? extends IYoutubeArchiverController>)type));

        // Load Control Tree (instantiates controllers)
        return (Parent)fxmlLoader.load();
    }

    public <T extends IYoutubeArchiverController> T CreateControllerImpl(Class<T> type) throws IllegalStateException
    {
        try
        {
            return (T)this.controllerFactory.CreateController(type);
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }
}
