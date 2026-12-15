package com.youtubearchiver.youtubearchiver;

import com.youtubearchiver.youtubearchiver.controller.ChannelController;
import com.youtubearchiver.youtubearchiver.controller.MainController;
import com.youtubearchiver.youtubearchiver.controller.VideoController;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;

public class MainViewService
{
    private final ControllerFactory controllerFactory;
    private Stage primaryStage;
    private Scene primaryScene;

    private final HashMap<ChannelController, Parent> channelViews;
    private final HashMap<VideoController, Parent> videoViews;

    private Parent mainView;
    private MainController mainController;

    public MainViewService(ControllerFactory controllerFactory)
    {
        this.controllerFactory = controllerFactory;
        this.channelViews = new HashMap<>();
        this.videoViews = new HashMap<>();

    }

    public Scene GetPrimaryScene()
    {
        return this.primaryScene;
    }
    public Stage GetPrimaryStage()
    {
        return this.primaryStage;
    }

    public void Set(Stage primaryStage, Scene primaryScene)
    {
        this.primaryStage = primaryStage;
        this.primaryScene = primaryScene;
    }

    public Parent LoadMainView(DisplayDataModelBase<Object> dataModel) throws IOException, IllegalStateException
    {
        try
        {
            // FXML Loader (main-view.fxml)
            var fxmlLoader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.MainView));

            // Controller Factory
            this.mainController = (MainController)this.controllerFactory.CreateController(MainController.class);
            this.mainController.Initialize(dataModel);

            // (Model) Set Controller
            dataModel.SetController(this.mainController);

            // -> Set Controller Factory
            fxmlLoader.setControllerFactory(type -> this.CreateControllerImpl(this.mainController, type));

            // Load Control Tree (instantiates controllers)
            this.mainView = (Parent)fxmlLoader.load();

            this.mainView.getScene();

            return this.mainView;
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }

    public Parent LoadChannelView(ChannelModel model) throws IOException, IllegalStateException
    {
        try
        {
            // FXML Loader (main-view.fxml)
            var fxmlLoader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.ChannelView));

            // Controller Factory
            var controller = (ChannelController)this.controllerFactory.CreateController(ChannelController.class);

            // Initialize Controller
            controller.Initialize(model);

            // (Model) Set Controller
            model.SetController(controller);

            // -> Set Controller Factory
            fxmlLoader.setControllerFactory(type -> this.CreateControllerImpl(controller, type));

            // Load Control Tree (instantiates controllers)
            var view = (Parent)fxmlLoader.load();

            // Cache View / Model
            this.channelViews.put(controller, view);

            return view;
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }

    public Parent LoadVideoView(VideoModel model) throws IOException, IllegalStateException
    {
        try
        {
            // FXML Loader (main-view.fxml)
            var fxmlLoader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.VideoView));

            // Controller Factory
            var controller = (VideoController)this.controllerFactory.CreateController(VideoController.class);

            // Initialize Controller
            controller.Initialize(model);

            // (Model) Set Controller
            model.SetController(controller);

            // -> Set Controller Factory
            fxmlLoader.setControllerFactory(type -> this.CreateControllerImpl(controller, type));

            // Load Control Tree (instantiates controllers)
            var view = (Parent)fxmlLoader.load();

            // Cache View / Controller
            this.videoViews.put(controller, view);

            return view;
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }

    /// Method will return the primary view's controller unless the above code requests
    /// another (nested) view's controller - in which case the controller factory will create
    /// an instance. NOTE*** NESTED VIEWS WILL NOT BE CACHED!
    private Object CreateControllerImpl(Object defaultController, Class<?> type)
    {
        if (type.equals(defaultController.getClass()))
            return defaultController;
        try
        {
            return this.controllerFactory.CreateController(type);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }
}
