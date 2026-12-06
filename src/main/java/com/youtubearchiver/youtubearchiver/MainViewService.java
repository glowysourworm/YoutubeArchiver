package com.youtubearchiver.youtubearchiver;

import com.youtubearchiver.youtubearchiver.Controller.Interface.IYoutubeArchiverController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

public class MainViewService
{
    private final ControllerFactory controllerFactory;

    public MainViewService(ControllerFactory controllerFactory)
    {
        this.controllerFactory = controllerFactory;
    }

    public Parent LoadMainView(Object dataModel) throws IOException, IllegalStateException
    {
        return LoadImpl("main-view.fxml", dataModel);
    }

    public Parent LoadChannelView(Object dataModel) throws IOException, IllegalStateException
    {
        return LoadImpl("channel-view.fxml", dataModel);
    }

    public Parent LoadVideoView(Object dataModel) throws IOException, IllegalStateException
    {
        return LoadImpl("video-view.fxml", dataModel);
    }

    private Parent LoadImpl(String viewName, Object dataModel) throws IOException
    {
        // FXML Loader
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource(viewName));

        // -> Set Controller Factory
        fxmlLoader.setControllerFactory(type ->
        {
            var controller = CreateControllerImpl((Class<? extends IYoutubeArchiverController>)type);

            // -> Initialize
            controller.Initialize(dataModel);

            return controller;
        });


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
