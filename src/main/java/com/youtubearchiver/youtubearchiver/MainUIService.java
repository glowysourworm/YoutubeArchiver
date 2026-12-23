package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.controller.MainController;
import com.youtubearchiver.youtubearchiver.controller.channel.ChannelController;
import com.youtubearchiver.youtubearchiver.controller.channel.ChannelVideoListController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoDetailsController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoLiveChatController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoPlayerController;
import com.youtubearchiver.youtubearchiver.event.LoadChannelRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadChannelVideoDetailsRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoRequestEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.ChannelSelectedVideoModel;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.MainModel;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HeaderBar;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Subscription;
import org.snapfx.SnapFX;

import java.io.IOException;
import java.util.HashMap;

/// Initializes Stage instances using the MainViewService
public class MainUIService
{
    private final ControllerFactory controllerFactory;
    private final Stage mainStage;
    private SnapFX mainSnapFX;

    // Entity Controllers:  There are relationships between controllers that must be
    //                      maintained so that load messages can be passed during user
    //                      interaction
    //
    // ChannelController:  VideoDetailsController (takes a VideoView)
    //
    private final HashMap<String, ChannelController> channelControllers;
    private final HashMap<String, VideoDetailsController> channelVideoDetailsControllers;           // by ChannelModel.id

    private final HashMap<String, VideoController> videoControllers;

    private final HashMap<String, ChannelModel> channelModels;
    private final HashMap<String, VideoModel> videoModels;

    private final HashMap<String, Stage> entityStages;
    private final HashMap<String, SnapFX> entitySnapFX;
    private final HashMap<Stage, Subscription> closeSubscriptions;
    private final HashMap<Stage, Subscription> widthSubscriptions;
    private final HashMap<Stage, Subscription> heightSubscriptions;

    // Singleton Controllers
    private MainController mainController;
    private MainModel mainModel;

    // Some UI Constants
    private final double HeaderBarHeight;

    public MainUIService(final Stage mainStage,
                         final ControllerFactory controllerFactory)
    {
        this.controllerFactory = controllerFactory;
        this.mainStage = mainStage;

        this.channelControllers = new HashMap<>();
        this.channelVideoDetailsControllers = new HashMap<>();
        this.videoControllers = new HashMap<>();

        this.channelModels = new HashMap<>();
        this.videoModels = new HashMap<>();

        this.entityStages = new HashMap<>();
        this.entitySnapFX = new HashMap<>();
        this.closeSubscriptions = new HashMap<>();
        this.widthSubscriptions = new HashMap<>();
        this.heightSubscriptions = new HashMap<>();

        // Custom Window (Stage) Header
        this.HeaderBarHeight = HeaderBar.getSystemButtonHeight(mainStage);

        // Main View
        this.mainModel = new MainModel(null, "Youtube Archiver");
        this.mainSnapFX = new SnapFX();

        // Event Aggregator
        EventAggregator.GetEvent(LoadChannelRequestEvent.class)
                       .Subscribe(this::InitializeChannelStage);

        EventAggregator.GetEvent(LoadVideoRequestEvent.class)
                       .Subscribe(this::InitializeVideoStage);

        EventAggregator.GetEvent(LoadChannelVideoDetailsRequestEvent.class)
                       .Subscribe(this::OnLoadChannelVideoDetails);
    }

    public boolean InitializeMainStage()
    {
        // Procedure:  Docking with SnapFX
        //
        // 1) Use MainUIService pattern to initialize the MainModel
        // 2) Get the cached controller and call InitializeFX
        //
        // The @FXML functions will have already been called. The primary
        // docking setup procedure is the InitializeFX method.
        //

        try
        {
            var parent = LoadMainView();

            // Create Scene
            var mainScene = new Scene(parent, 800, 600);
            mainStage.setScene(mainScene);
            mainStage.setMinWidth(800);
            mainStage.setMinHeight(600);

            // TODO: Handle Close Sequence (Dispose for main controller)

            // Custom Header: Extended
            mainStage.initStyle(StageStyle.EXTENDED);

            // -> Initialize Stage Menu (custom window header)
            this.mainController.InitializeStageMenu("Youtube Archiver", this.HeaderBarHeight);

            // -> Initialize SnapFX
            this.mainController.InitializeSnapFX(this.mainSnapFX);

            // SnapFX -> Initialize
            this.mainSnapFX.initialize(this.mainStage);

            // SnapFX -> Resize
            this.mainStage.heightProperty().addListener(this::OnMainStageResize);
            this.mainStage.widthProperty().addListener(this::OnMainStageResize);

            // -> Show() (main window)
            mainStage.show();
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error initializing main stage:  " + e.getMessage(), e);
            return false;
        }

        return true;
    }

    public boolean InitializeChannelStage(ChannelModel channelModel)
    {
        // Procedure:  Docking with SnapFX
        //
        // 1) Use MainUIService pattern to initialize the MainModel
        // 2) Get the cached controller and call InitializeFX
        //
        // The @FXML functions will have already been called. The primary
        // docking setup procedure is the InitializeFX method.
        //

        try
        {
            // Channel View:  Caches ChannelController, and ChannelModel
            var parent = LoadChannelView(channelModel);

            // Create Scene
            var scene = new Scene(parent, 800, 600);
            var stage = new Stage();
            var snapFX = new SnapFX();

            stage.setScene(scene);
            stage.setMinWidth(800);
            stage.setMinHeight(600);

            // Close Event Subscription
            var subscription = stage.onCloseRequestProperty()
                                    .subscribe(obs -> OnEntityStageCloseRequest(channelModel, stage));

            // Custom Header: Extended
            stage.initStyle(StageStyle.EXTENDED);

            // -> Initialize Stage Menu (custom window header)
            this.channelControllers.get(channelModel.id).InitializeStageMenu(channelModel.header, this.HeaderBarHeight);

            // -> Initialize SnapFX
            this.channelControllers.get(channelModel.id).InitializeSnapFX(snapFX);

            // SnapFX -> Initialize
            snapFX.initialize(stage);

            // SnapFX -> Resize
            this.heightSubscriptions.put(stage, stage.heightProperty().subscribe(() -> OnChannelStageResize(channelModel.id)));
            this.widthSubscriptions.put(stage, stage.widthProperty().subscribe(() -> OnChannelStageResize(channelModel.id)));

            // Show Channel Window!
            stage.show();

            // Cache Stage
            this.entityStages.put(channelModel.id, stage);
            this.entitySnapFX.put(channelModel.id, snapFX);

            return true;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error initializing main stage:  " + e.getMessage(), e);
            return false;
        }
    }
    public boolean InitializeVideoStage(VideoModel videoModel)
    {
        // Procedure:  Docking with SnapFX
        //
        // 1) Use MainViewService pattern to initialize the MainModel
        // 2) Get the cached controller and call InitializeFX
        //
        // The @FXML functions will have already been called. The primary
        // docking setup procedure is the InitializeFX method.
        //

        try
        {
            // Channel View:  Caches ChannelController, and ChannelModel
            var parent = LoadVideoView(videoModel);

            // Create Scene
            var scene = new Scene(parent, 800, 600);
            var stage = new Stage();
            var snapFX = new SnapFX();

            stage.setTitle("Youtube Archiver Video");
            stage.setScene(scene);
            stage.setMinWidth(800);
            stage.setMinHeight(600);

            // Close Event Subscription
            var subscription = stage.onCloseRequestProperty()
                                    .subscribe(obs -> OnEntityStageCloseRequest(videoModel, stage));

            this.closeSubscriptions.put(stage, subscription);

            // Custom Header: Extended
            stage.initStyle(StageStyle.EXTENDED);

            // -> Initialize Stage Menu (custom window header)
            this.videoControllers.get(videoModel.id).InitializeStageMenu(videoModel.header, this.HeaderBarHeight);

            // IStageController -> InitializeSnapFX
            this.videoControllers.get(videoModel.id).InitializeSnapFX(snapFX);

            // SnapFX -> Initialize
            snapFX.initialize(stage);

            // SnapFX -> Resize
            this.heightSubscriptions.put(stage,stage.heightProperty().subscribe(() -> OnVideoStageResize(videoModel.id)));
            this.widthSubscriptions.put(stage,stage.widthProperty().subscribe(() -> OnVideoStageResize(videoModel.id)));

            // Show Video Window!
            stage.show();

            // Cache Stage
            this.entityStages.put(videoModel.id, stage);
            this.entitySnapFX.put(videoModel.id, snapFX);

            return true;
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error initializing main stage:  " + e.getMessage(), e);
            return false;
        }
    }

    public void DisableUI()
    {
        this.mainStage.getScene().setCursor(Cursor.WAIT);
        this.mainStage.getScene().getRoot().setDisable(true);

        for (var stage : this.entityStages.values())
        {
            stage.getScene().getRoot().setDisable(true);
        }
    }
    public void EnableUI()
    {
        this.mainStage.getScene().setCursor(Cursor.DEFAULT);
        this.mainStage.getScene().getRoot().setDisable(false);

        for (var stage : this.entityStages.values())
        {
            stage.getScene().getRoot().setDisable(false);
        }
    }
    private void OnMainStageResize(Observable observable)
    {
        Platform.runLater(() ->
        {
            this.mainController.StageResizeSnapFX(this.mainSnapFX);
        });
    }
    private void OnChannelStageResize(String modelId)
    {
        Platform.runLater(() ->
        {
            // Snap FX Instance
            var snapFX = this.entitySnapFX.get(modelId);

            // Channel Controller -> Resize Docker
            this.channelControllers.get(modelId).StageResizeSnapFX(snapFX);
        });
    }
    private void OnVideoStageResize(String modelId)
    {
        Platform.runLater(() ->
        {
            // Snap FX Instance
            var snapFX = this.entitySnapFX.get(modelId);

            // Channel Controller -> Resize Docker
            this.videoControllers.get(modelId).StageResizeSnapFX(snapFX);
        });
    }
    private void OnEntityStageCloseRequest(VideoModel model,  Stage stage)
    {
        // This fires during subscription (not sure why.. probably related to creating the weak reference)
        if (!this.closeSubscriptions.containsKey(stage))
            return;

        // Close Sequence
        //
        // 1) Remove from local collections
        // 2) Call Controller Dispose
        // 3) Unhook stage listener
        //

        // Model
        this.videoModels.remove(model.id);

        // Controller
        var controller = this.videoControllers.remove(model.id);

        // -> Dispose
        controller.Dispose();

        // Unhook
        var subscription = this.closeSubscriptions.remove(stage);
        var height = this.heightSubscriptions.remove(stage);
        var width = this.widthSubscriptions.remove(stage);

        // Lets memory go for the stage.
        subscription.unsubscribe();
        height.unsubscribe();
        width.unsubscribe();
    }
    private void OnEntityStageCloseRequest(ChannelModel model,  Stage stage)
    {
        // This fires during subscription (not sure why.. probably related to creating the weak reference)
        if (!this.closeSubscriptions.containsKey(stage))
            return;

        // Close Sequence
        //
        // 1) Remove from local collections
        // 2) Call Controller Dispose
        // 3) Unhook stage listener
        //

        // Model
        this.channelModels.remove(model.id);

        // Controller
        var controller = this.channelControllers.remove(model.id);

        // -> Dispose
        controller.Dispose();

        // Unhook
        var subscription = this.closeSubscriptions.remove(stage);
        var height = this.heightSubscriptions.remove(stage);
        var width = this.widthSubscriptions.remove(stage);

        // Lets memory go for the stage.
        subscription.unsubscribe();
        height.unsubscribe();
        width.unsubscribe();
    }

    private Parent LoadMainView() throws IOException, IllegalStateException
    {
        try
        {
            // FXML Loader (main-view.fxml)
            var fxmlLoader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.MainView));

            // Controller Factory
            this.mainController = (MainController)this.controllerFactory.CreateController(MainController.class);
            this.mainController.Initialize(this.mainModel);

            // -> Set Controller Factory
            fxmlLoader.setControllerFactory(type -> this.CreateControllerImpl(this.mainController, type));

            // Load Control Tree (instantiates controllers)
            return (Parent)fxmlLoader.load();
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }
    private Parent LoadChannelView(ChannelModel model) throws IOException, IllegalStateException
    {
        try
        {
            // FXML Loader (main-view.fxml)
            var fxmlLoader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.ChannelView));

            // Controller Factory
            var controller = (ChannelController)this.controllerFactory.CreateController(ChannelController.class);

            // Initialize Controller
            controller.Initialize(model);

            // -> Set Controller Factory:  (see controllers under ...controller.channel)
            fxmlLoader.setControllerFactory(type ->
            {
                var nextController = this.CreateControllerImpl(controller, type);

                // ChannelVideoListController:  (requires a ChannelView)
                if (nextController.getClass() == ChannelVideoListController.class)
                    ((ChannelVideoListController)nextController).Initialize(model);

                // VideoDetailsController:  (requires a VideoView)
                if (nextController.getClass() == VideoDetailsController.class)
                    this.channelVideoDetailsControllers.put(model.id,(VideoDetailsController)nextController);

                // ... (follow pattern for ChannelView controllers)

                // For VideoView (sub-controllers) the primary will have to
                // initialize them from its code by sending events. Or, we
                // can revisit this pattern and see if this service might
                // be the best intermediary

                return nextController;
            });


            // Load Control Tree (instantiates controllers)
            var view = (Parent)fxmlLoader.load();

            // Cache View / Model
            this.channelControllers.put(model.id, controller);
            this.channelModels.put(model.id, model);

            return view;
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }
    private Parent LoadVideoView(VideoModel model) throws IOException, IllegalStateException
    {
        try
        {
            // FXML Loader (main-view.fxml)
            var fxmlLoader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.VideoView));

            // Controller Factory
            var controller = (VideoController)this.controllerFactory.CreateController(VideoController.class);

            // Initialize Controller
            controller.Initialize(model);

            // -> Set Controller Factory:  (see controllers under ...controller.video)
            fxmlLoader.setControllerFactory(type ->
            {
                var nextController = this.CreateControllerImpl(controller, type);

                // VideoDetailsController:  (requires a VideoModel)
                if (nextController.getClass() == VideoDetailsController.class)
                    ((VideoDetailsController)nextController).Initialize(model);

                // VideoLiveChatController
                else if (nextController.getClass() == VideoLiveChatController.class)
                    ((VideoLiveChatController)nextController).Initialize(model);

                // VideoPlayerController
                else if (nextController.getClass() == VideoPlayerController.class)
                    ((VideoPlayerController)nextController).Initialize(model);

                // ... (follow pattern for VideoModel controllers)

                return nextController;
            });

            // Load Control Tree (instantiates controllers)
            var view = (Parent)fxmlLoader.load();

            // Cache View / Model
            this.videoControllers.put(model.id, controller);
            this.videoModels.put(model.id, model);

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

    /// Forwards requested selected video to the proper channel related controller via its model id.
    /// @param selectedVideoModel Selected video model published by a channel related controller
    private void OnLoadChannelVideoDetails(ChannelSelectedVideoModel selectedVideoModel)
    {
        if (!this.channelVideoDetailsControllers.containsKey(selectedVideoModel.channelModelId))
            throw new IllegalArgumentException("VideoDetailsController not found for channel with model id: " +  selectedVideoModel.channelModelId);

        var controller =  this.channelVideoDetailsControllers.get(selectedVideoModel.channelModelId);

        // This may have been the Initialize method; but the rest of that pattern
        // wasn't set up for handling other interactions. The model method has
        // other parameters meant for setting up the title and model source data.
        controller.SetSelectedVideo(selectedVideoModel.selectedVideo);
    }
}
