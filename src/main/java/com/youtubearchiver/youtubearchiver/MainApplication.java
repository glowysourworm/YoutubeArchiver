package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerType;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerTypes;
import YoutubeArchiverDatabase.Service.YoutubeDownloaderService;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Service.YoutubeServiceRunner;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.*;
import com.youtubearchiver.youtubearchiver.model.MainModel;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.snapfx.SnapFX;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;

public class MainApplication extends Application 
{
    /// Primary configuration file for the application (user-end)
    private final static String CONFIGURATION_FILE = "youtube-archiver.json";
    private final static String CONFIGURATION_YOUTUBE_DATA_DIR_DEFAULT = "youtube-data";

    /// Primary (user-end) configuration for the application
    private YoutubeArchiverConfiguration configuration;

    // Main Scene (passed in at the "start" method)
    private Scene mainScene;
    private SnapFX mainSnapFX;

    // Initialization (here)
    private boolean initializationError;

    // Application Components:  (IOC components)
    private ControllerFactory controllerFactory;
    private MainViewService mainViewService;
    private DialogService dialogService;
    private DialogSequenceService dialogSequenceService;
    private YoutubeEntityService youtubeEntityService;
    private YoutubeServiceRunner youtubeServiceRunner;
    private YoutubeDownloaderService youtubeDownloaderService;
    private YoutubeArchiverService youtubeArchiverService;

    @Override
    public void init() throws Exception
    {
        // Base class initialization
        super.init();

        // Event Aggregator:  Experimenting with event aggregator pattern.. The observable
        //                    pattern will work here as well.
        //
        EventAggregator.RegisterEvent(new LoadChannelTabEvent());
        EventAggregator.RegisterEvent(new LoadEntityListEvent());
        EventAggregator.RegisterEvent(new LoadUserCommentsTabEvent());
        EventAggregator.RegisterEvent(new LoadUserTabEvent());
        EventAggregator.RegisterEvent(new LoadVideoCommentsTabEvent());
        EventAggregator.RegisterEvent(new LoadVideoTabEvent());
        EventAggregator.RegisterEvent(new LogMessageEvent());
        EventAggregator.RegisterEvent(new DatabaseChangedEvent());
        EventAggregator.RegisterEvent(new ServiceRunnerVideoCompleteEvent());
        EventAggregator.RegisterEvent(new ServiceRunnerChannelCompleteEvent());

        // Log Initialization:  PRIMARY CONSOLE OUTPUT!
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(message ->
        {
            System.out.println(message.FormatForTerminalOutput());
        });

        this.initializationError = false;

        // Read Configuration
        try (var fileBuffer = new FileReader(CONFIGURATION_FILE))
        {
            ApplicationLog.System().Info("Reading Configuration File:  " + CONFIGURATION_FILE).Publish();

            // Create Mapper
            var mapper = ApplicationHelpers.CreateMapper(false);

            var fileContents = fileBuffer.readAllAsString();

            // Read Configuration (local)
            this.configuration = mapper.reader()
                                       .forType(YoutubeArchiverConfiguration.class)
                                       .readValue(fileContents);
            // Defaults
            if (this.configuration.youtubeDataDirectory.isBlank())
            {
                this.configuration.youtubeDataDirectory = CONFIGURATION_YOUTUBE_DATA_DIR_DEFAULT;
                ApplicationLog.System()
                              .Error("Youtube Data Directory (not found):  defaulting to %1s")
                              .FormatWith(this.configuration.youtubeDataDirectory)
                              .Publish();
            }

            // Service Runner Defaults:  The configuration service runner types have to be loaded after
            //                           the entity service is initialized

            // Data Directories:  youtubeDataDirectory
            var youtubeDataDirectory = ApplicationHelpers.ResolvePath(this.configuration.youtubeDataDirectory);

            if (!Files.exists(youtubeDataDirectory))
                Files.createDirectory(youtubeDataDirectory);
        }
        catch (IOException e)
        {
            ApplicationLog.System().Error("Error reading youtube-archiver.json (please check run directory)", e).Publish();
            ApplicationLog.System().Info("Default configuration loaded...").Publish();

            // Default Configuration
            this.configuration = new YoutubeArchiverConfiguration();
        }
    }

    @Override
    public void start(Stage mainStage) throws Exception
    {
        // Initialization Result:  Can now be shown to the user
        if (this.initializationError)
        {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Initialization Error:  Please check configuration");

            System.exit(1);
        }

        // IocContainer:  This will be the primary store for our application components. The
        //                reflection will handle basic big pieces that have Class<?> support -
        //                which means no nested class templates; or a way to bundle them up
        //                (a child class which hides the template complexity)
        //

        // Components:  This will be where to initialize a few primary components. These will
        //              create other pieces at runtime (for our little IOC framework)
        //

        this.mainSnapFX = new SnapFX();
        this.controllerFactory = new ControllerFactory(this.configuration);
        this.mainViewService = new MainViewService(this.controllerFactory);
        this.dialogService = new DialogService(this.controllerFactory, mainStage);

        this.youtubeDownloaderService = new YoutubeDownloaderService();
        this.youtubeEntityService = new YoutubeEntityService();
        this.youtubeServiceRunner = new YoutubeServiceRunner(this.youtubeDownloaderService, this.youtubeEntityService);
        this.youtubeArchiverService = new YoutubeArchiverService(this.configuration, this.mainViewService,this.youtubeEntityService, this.youtubeServiceRunner);

        this.dialogSequenceService = new DialogSequenceService(this.youtubeEntityService, this.dialogService);

        IocContainer.Set(SnapFX.class, this.mainSnapFX);
        IocContainer.Set(YoutubeArchiverConfiguration.class, this.configuration);
        IocContainer.Set(ControllerFactory.class, this.controllerFactory);
        IocContainer.Set(MainViewService.class, this.mainViewService);
        IocContainer.Set(DialogService.class, this.dialogService);
        IocContainer.Set(DialogSequenceService.class, this.dialogSequenceService);
        IocContainer.Set(YoutubeDownloaderService.class, this.youtubeDownloaderService);
        IocContainer.Set(YoutubeServiceRunner.class, this.youtubeServiceRunner);
        IocContainer.Set(YoutubeEntityService.class, this.youtubeEntityService);
        IocContainer.Set(YoutubeArchiverService.class, this.youtubeArchiverService);

        // Initialize Services
        this.youtubeDownloaderService.Initialize(this.configuration);
        this.youtubeEntityService.Initialize(this.configuration);
        this.youtubeArchiverService.Initialize(this.configuration);

        // Service Runner Defaults
        var serviceRunnerTypes = this.youtubeEntityService.GetEntities(ServiceRunnerType.class);

        var videoRunnerType = serviceRunnerTypes.stream().filter(item -> item.getName().equals(ServiceRunnerTypes.Video.getName())).findFirst();
        var channelRunnerType = serviceRunnerTypes.stream().filter(item -> item.getName().equals(ServiceRunnerTypes.Channel.getName())).findFirst();

        if (videoRunnerType.isEmpty() ||
            channelRunnerType.isEmpty())
        {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Initialization Error:  Service Runner Types invalid. Please check database was installed properly.");

            System.exit(1);
        }

        this.configuration.defaultVideoRunner.setServiceRunnerTypeId(videoRunnerType.get().getId());
        this.configuration.defaultChannelRunner.setServiceRunnerTypeId(channelRunnerType.get().getId());

        // Procedure:  Docking with SnapFX
        //
        // 1) Use MainViewService pattern to initialize the MainModel
        // 2) Get the cached controller and call InitializeFX
        //
        // The @FXML functions will have already been called. The primary
        // docking setup procedure is the InitializeFX method.
        //
        // This could use refactoring to make a custom Stage implementation
        // that takes care of its own SnapFX instance; and loads controllers
        // instead of the MainViewService.
        //

        // -> Main View (load)
        var model = new MainModel(null, "Youtube Archiver");
        var parent = this.mainViewService.LoadMainView(model);

        // Create Scene
        this.mainScene = new Scene(parent, 800, 600);
        mainStage.setTitle("Youtube Archiver");
        mainStage.setScene(this.mainScene);
        mainStage.setMinWidth(800);
        mainStage.setMinHeight(600);

        this.mainViewService.Set(mainStage, this.mainScene);

        model.GetController().InitializeSnapFX(this.mainSnapFX);

        // -> Show() (main window)
        mainStage.show();
    }
}
