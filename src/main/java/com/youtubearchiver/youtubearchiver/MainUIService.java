package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.exception.UnhandledTypeException;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverController;
import com.youtubearchiver.youtubearchiver.controller.IYoutubeArchiverStageController;
import com.youtubearchiver.youtubearchiver.controller.MainController;
import com.youtubearchiver.youtubearchiver.controller.channel.ChannelController;
import com.youtubearchiver.youtubearchiver.controller.comment.CommentThreadController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoDetailsController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoLiveChatController;
import com.youtubearchiver.youtubearchiver.controller.video.VideoPlayerController;
import com.youtubearchiver.youtubearchiver.event.LoadChannelRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadChannelVideoDetailsRequestEvent;
import com.youtubearchiver.youtubearchiver.event.LoadVideoRequestEvent;
import com.youtubearchiver.youtubearchiver.event.ReInitializeDataEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.ChannelSelectedVideoModel;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.MainModel;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.application.Platform;
import javafx.beans.Observable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.HeaderBar;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Subscription;
import org.snapfx.SnapFX;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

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
    // These controller are all associated with a single model instance. The key is the
    // unique model ID.
    //
    private final HashMap<String, List<IYoutubeArchiverController>> mainControllers;
    private final HashMap<String, List<IYoutubeArchiverController>> channelControllers;
    private final HashMap<String, List<IYoutubeArchiverController>> videoControllers;

    private final HashMap<String, ChannelModel> channelModels;
    private final HashMap<String, VideoModel> videoModels;

    private final HashMap<String, Stage> entityStages;
    private final HashMap<String, SnapFX> entitySnapFX;
    private final HashMap<Stage, Subscription> closeSubscriptions;
    private final HashMap<Stage, Subscription> widthSubscriptions;
    private final HashMap<Stage, Subscription> heightSubscriptions;
    private final HashMap<Stage, Subscription> maximizedSubscriptions;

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

        this.mainControllers = new HashMap<>();
        this.channelControllers = new HashMap<>();
        this.videoControllers = new HashMap<>();

        this.channelModels = new HashMap<>();
        this.videoModels = new HashMap<>();

        this.entityStages = new HashMap<>();
        this.entitySnapFX = new HashMap<>();
        this.closeSubscriptions = new HashMap<>();
        this.widthSubscriptions = new HashMap<>();
        this.heightSubscriptions = new HashMap<>();
        this.maximizedSubscriptions = new HashMap<>();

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

        EventAggregator.GetEvent(ReInitializeDataEvent.class)
                       .Subscribe(this::BroadcastDatabaseUpdate);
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
            this.mainControllers.put(this.mainModel.id, new ArrayList<>());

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
            this.mainStage.maximizedProperty().addListener(this::OnMainStageResize);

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
            this.channelControllers.put(channelModel.id, new ArrayList<>());

            // Channel View:  Caches ChannelController, and ChannelModel
            var parent = LoadChannelView(channelModel);

            // Create Scene
            var scene = new Scene(parent, 800, 600);
            var stage = new Stage();
            var snapFX = new SnapFX();

            var controller = GetController(channelModel.id, ChannelController.class);

            if (controller == null)
                throw new IllegalStateException("Channel Controller not found");

            stage.setScene(scene);
            stage.setMinWidth(800);
            stage.setMinHeight(600);

            // Close Event Subscription
            var subscription = stage.onCloseRequestProperty()
                                    .subscribe(obs -> OnEntityStageCloseRequest(channelModel, stage));

            // Custom Header: Extended
            stage.initStyle(StageStyle.EXTENDED);

            // -> Initialize Stage Menu (custom window header)
            controller.InitializeStageMenu(channelModel.header, this.HeaderBarHeight);

            // -> Initialize SnapFX
            controller.InitializeSnapFX(snapFX);

            // SnapFX -> Initialize
            snapFX.initialize(stage);

            // SnapFX -> Resize
            this.heightSubscriptions.put(stage, stage.heightProperty().subscribe(() -> OnChannelStageResize(channelModel.id)));
            this.widthSubscriptions.put(stage, stage.widthProperty().subscribe(() -> OnChannelStageResize(channelModel.id)));
            this.maximizedSubscriptions.put(stage,stage.maximizedProperty().subscribe(() -> OnChannelStageResize(channelModel.id)));
            this.closeSubscriptions.put(stage, subscription);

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
            this.videoControllers.put(videoModel.id, new ArrayList<>());

            // Channel View:  Caches ChannelController, and ChannelModel
            var parent = LoadVideoView(videoModel);

            // Create Scene
            var scene = new Scene(parent, 800, 600);
            var stage = new Stage();
            var snapFX = new SnapFX();
            var controller = GetController(videoModel.id, VideoController.class);

            if (controller == null)
                throw new IllegalStateException("Video Controller not found");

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
            controller.InitializeStageMenu(videoModel.header, this.HeaderBarHeight);

            // IStageController -> InitializeSnapFX
            controller.InitializeSnapFX(snapFX);

            // SnapFX -> Initialize
            snapFX.initialize(stage);

            // SnapFX -> Resize
            this.heightSubscriptions.put(stage,stage.heightProperty().subscribe(() -> OnVideoStageResize(videoModel.id)));
            this.widthSubscriptions.put(stage,stage.widthProperty().subscribe(() -> OnVideoStageResize(videoModel.id)));
            this.maximizedSubscriptions.put(stage,stage.maximizedProperty().subscribe(() -> OnVideoStageResize(videoModel.id)));
            this.closeSubscriptions.put(stage, subscription);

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

    /// Returns controller for the specified model - which must derive from DisplayDataModelBase (whose id is a key for
    /// the controllers of a given stage)
    /// @param controllerType Controller type - must be a controller for the stage's main view
    /// @param modelId Model id property from the DisplayDataModelBase
    /// @param <T> Type of controller
    public <T extends IYoutubeArchiverController> T GetController(Class<T> controllerType, String modelId)
    {
        if (this.videoControllers.containsKey(modelId))
        {
            for (var controller : this.videoControllers.get(modelId))
            {
                if (controller.getClass().equals(controllerType))
                    return (T)controller;
            }
        }
        if (this.channelControllers.containsKey(modelId))
        {
            for (var controller : this.channelControllers.get(modelId))
            {
                if (controller.getClass().equals(controllerType))
                    return (T)controller;
            }
        }
        if (this.mainControllers.containsKey(modelId))
        {
            for (var controller : this.mainControllers.get(modelId))
            {
                if (controller.getClass().equals(controllerType))
                    return (T)controller;
            }
        }

        throw new IllegalArgumentException("Controller not found for type: " + controllerType.getSimpleName());
    }

    public void BeginUpdate(YoutubeArchiverServiceEvent event)
    {
        this.mainController.BeginUpdate(event);

        for (var list : this.videoControllers.values())
        {
            list.forEach(controller -> controller.BeginUpdate(event));
        }
        for (var list : this.channelControllers.values())
        {
            list.forEach(controller -> controller.BeginUpdate(event));
        }
        for (var list : this.mainControllers.values())
        {
            list.forEach(controller -> controller.BeginUpdate(event));
        }
    }
    public void EndUpdate(YoutubeArchiverServiceEvent event)
    {
        this.mainController.EndUpdate(event);

        for (var list : this.videoControllers.values())
        {
            list.forEach(controller -> controller.EndUpdate(event));
        }
        for (var list : this.channelControllers.values())
        {
            list.forEach(controller -> controller.EndUpdate(event));
        }
        for (var list : this.mainControllers.values())
        {
            list.forEach(controller -> controller.EndUpdate(event));
        }
    }
    public void BroadcastDatabaseUpdate(Boolean dummy)
    {
        this.mainController.ReInitializeData();

        for (var list : this.videoControllers.values())
        {
            list.forEach(IYoutubeArchiverController::ReInitializeData);
        }
        for (var list : this.channelControllers.values())
        {
            list.forEach(IYoutubeArchiverController::ReInitializeData);
        }
        for (var list : this.mainControllers.values())
        {
            list.forEach(IYoutubeArchiverController::ReInitializeData);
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
            this.channelControllers.get(modelId).forEach(controller ->
            {
                if (controller instanceof IYoutubeArchiverStageController stageController)
                    stageController.StageResizeSnapFX(snapFX);
            });
        });
    }
    private void OnVideoStageResize(String modelId)
    {
        Platform.runLater(() ->
        {
            // Snap FX Instance
            var snapFX = this.entitySnapFX.get(modelId);

            // Video Controller -> Resize Docker
            this.videoControllers.get(modelId).forEach(controller ->
            {
                if (controller instanceof IYoutubeArchiverStageController stageController)
                    stageController.StageResizeSnapFX(snapFX);
            });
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
        var list = this.videoControllers.remove(model.id);

        // -> Dispose
        list.forEach(IYoutubeArchiverController::Dispose);

        // Unhook
        var subscription = this.closeSubscriptions.remove(stage);
        var height = this.heightSubscriptions.remove(stage);
        var width = this.widthSubscriptions.remove(stage);
        var maximized = this.maximizedSubscriptions.remove(stage);

        // Lets memory go for the stage.
        subscription.unsubscribe();
        height.unsubscribe();
        width.unsubscribe();
        maximized.unsubscribe();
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
        var list = this.channelControllers.remove(model.id);

        // -> Dispose
        list.forEach(IYoutubeArchiverController::Dispose);

        // Unhook
        var subscription = this.closeSubscriptions.remove(stage);
        var height = this.heightSubscriptions.remove(stage);
        var width = this.widthSubscriptions.remove(stage);
        var maximized = this.maximizedSubscriptions.remove(stage);

        // Lets memory go for the stage.
        subscription.unsubscribe();
        height.unsubscribe();
        width.unsubscribe();
        maximized.unsubscribe();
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
            fxmlLoader.setControllerFactory(type -> {

                var nextController = (IYoutubeArchiverController) this.CreateControllerImpl(mainModel.id, (Class<? extends IYoutubeArchiverController>)  type);

                // Main Controller (child) -> Initialize
                nextController.Initialize(this.mainModel);

                // Main Controller (child) (store instance)
                mainControllers.get(mainModel.id).add(nextController);

                return nextController;
            });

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
                var nextController = (IYoutubeArchiverController) this.CreateControllerImpl(model.id, (Class<? extends IYoutubeArchiverController>) type);

                // Channel Controllers (except for the video details shared view)
                if (nextController.getClass() != VideoDetailsController.class)
                    nextController.Initialize(model);

                // Channel Controllers (store)
                this.channelControllers.get(model.id).add(nextController);

                return nextController;
            });


            // Load Control Tree (instantiates controllers)
            var view = (Parent)fxmlLoader.load();

            // Cache View / Model
            this.channelControllers.get(model.id).add(controller);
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
                var nextController = (IYoutubeArchiverController)this.CreateControllerImpl(model.id, (Class<? extends IYoutubeArchiverController>) type);

                // Video Controller (initialize)(store instance)
                if (nextController.getClass() == VideoController.class ||
                    nextController.getClass() == VideoDetailsController.class ||
                    nextController.getClass() == VideoPlayerController.class ||
                    nextController.getClass() == VideoLiveChatController.class)
                    nextController.Initialize(model);


                else if (nextController.getClass() == CommentThreadController.class)
                    nextController.Initialize(model.comments);

                else
                    throw new UnhandledTypeException("Unhandled video controller type: " +  nextController.getClass());

                // Video Controller (store instance)
                this.videoControllers.get(model.id).add(nextController);

                return nextController;
            });

            // Load Control Tree (instantiates controllers)
            var view = (Parent)fxmlLoader.load();

            // Cache View / Model
            this.videoControllers.get(model.id).add(controller);
            this.videoModels.put(model.id, model);

            return view;
        }
        catch (Exception e)
        {
            // This will contain the error detail. We need to throw
            throw new IllegalStateException(e);
        }
    }

    private <T extends IYoutubeArchiverController> Object CreateControllerImpl(String modelId, Class<T> type)
    {
        var controller = GetController(modelId, type);

        if (controller != null)
            return controller;

        try
        {
            return this.controllerFactory.CreateController(type);
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private <T extends IYoutubeArchiverController> T GetController(String modelId, Class<T> type)
    {
        if (type == MainController.class)
            return (T)this.mainController;

        // Main Controllers -> Model Matches -> ...
        if (this.mainControllers.containsKey(modelId))
        {
            for (var list : this.mainControllers.values())
            {
                var controller = list.stream()
                                     .filter(item -> item.getClass().equals(type))
                                     .findFirst()
                                     .orElse(null);

                if (controller != null)
                    return (T)controller;
            }
        }

        // Video Controllers -> Model Matches -> ...
        if (this.videoControllers.containsKey(modelId))
        {
            for (var list : this.videoControllers.values())
            {
                var controller = list.stream()
                                     .filter(item -> item.getClass().equals(type))
                                     .findFirst()
                                     .orElse(null);

                if (controller != null)
                    return (T)controller;
            }
        }

        // Channel Controllers -> Model Matches -> ...
        if (this.channelControllers.containsKey(modelId))
        {
            for (var list : this.channelControllers.values())
            {
                var controller = list.stream()
                                     .filter(item -> item.getClass().equals(type))
                                     .findFirst()
                                     .orElse(null);

                if (controller != null)
                    return (T)controller;
            }
        }

        return null;
    }

    /// Forwards requested selected video to the proper channel related controller via its model id.
    /// @param selectedVideoModel Selected video model published by a channel related controller
    private void OnLoadChannelVideoDetails(ChannelSelectedVideoModel selectedVideoModel)
    {
        if (!this.channelControllers.containsKey(selectedVideoModel.channelModelId))
            throw new IllegalArgumentException("VideoDetailsController not found for channel with model id: " +  selectedVideoModel.channelModelId);

        var controller = GetController(selectedVideoModel.channelModelId, VideoDetailsController.class);

        // This may have been the Initialize method; but the rest of that pattern
        // wasn't set up for handling other interactions. The model method has
        // other parameters meant for setting up the title and model source data.
        controller.SetSelectedVideo(selectedVideoModel.selectedVideo);
    }
}
