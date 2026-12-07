package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import YoutubeArchiverDatabase.Logging.LogLevel;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import com.youtubearchiver.youtubearchiver.Dialog.Service.DialogService;
import com.youtubearchiver.youtubearchiver.Event.*;
import com.youtubearchiver.youtubearchiver.Service.YoutubeArchiverService;
import com.youtubearchiver.youtubearchiver.Service.YoutubeDownloaderService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;

public class MainApplication extends Application 
{
    /// Primary configuration file for the application (user-end)
    private final static String CONFIGURATION_FILE = "youtube-archiver.json";
    private final static String CONFIGURATION_YOUTUBE_DATA_DIR_DEFAULT = "youtube-data";

    /// Primary (user-end) configuration for the application
    private Configuration configuration;

    // Main Scene (passed in at the "start" method)
    private Scene mainScene;

    // Initialization (here)
    private boolean initializationError;

    // Application Components:  (IOC components)
    private ControllerFactory controllerFactory;
    private MainViewService mainViewService;
    private DialogService dialogService;
    private YoutubeEntityService youtubeEntityService;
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
        EventAggregator.RegisterEvent(new LoadUserCommentsTabEvent());
        EventAggregator.RegisterEvent(new LoadUserTabEvent());
        EventAggregator.RegisterEvent(new LoadVideoCommentsTabEvent());
        EventAggregator.RegisterEvent(new LoadVideoTabEvent());
        EventAggregator.RegisterEvent(new LogMessageEvent());
        EventAggregator.RegisterEvent(new DatabaseChangedEvent());
        EventAggregator.RegisterEvent(new YoutubeEntityResultEvent());
        EventAggregator.RegisterEvent(new YoutubeAudioDownloadCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeChannelVideoListCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeVideoCommentsCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeVideoLiveChatCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeVideoDescriptionCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeVideoDownloadCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeVideoMetadataCompleteEvent());
        EventAggregator.RegisterEvent(new YoutubeVideoSubtitlesCompleteEvent());

        // *** Log4j Initialization Complete ***

        this.initializationError = false;

        // Read Configuration
        try (var fileBuffer = new FileReader(CONFIGURATION_FILE))
        {
            ApplicationHelpers.Log(LogMessage.Info("Reading Configuration File:  " + CONFIGURATION_FILE));

            // Create Mapper
            var mapper = ApplicationHelpers.CreateMapper(false);

            var fileContents = fileBuffer.readAllAsString();

            // Read Configuration (local)
            this.configuration = mapper.reader()
                                       .forType(Configuration.class)
                                       .readValue(fileContents);

            // Verify data
            // ApplicationHelpers.Log(LogMessage.Info("Youtube Archiver Configuration:  " + this.configuration));

            // Defaults
            if (this.configuration.youtubeDataDirectory.isBlank())
            {
                this.configuration.youtubeDataDirectory = CONFIGURATION_YOUTUBE_DATA_DIR_DEFAULT;
                ApplicationHelpers.Log(new LogMessage(String.format("Youtube Data Directory (not found):  defaulting to %1s", this.configuration.youtubeDataDirectory), LogLevel.Error, null));
            }

            // Data Directories:  youtubeDataDirectory
            var youtubeDataDirectory = ApplicationHelpers.ResolvePath(this.configuration.youtubeDataDirectory);

            if (!Files.exists(youtubeDataDirectory))
                Files.createDirectory(youtubeDataDirectory);
        }
        catch (IOException e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error reading youtube-archiver.json (please check run directory)", e));
            ApplicationHelpers.Log(LogMessage.Info("Default configuration loaded..."));

            // Default Configuration
            this.configuration = new Configuration();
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

        this.controllerFactory = new ControllerFactory(this.configuration);
        this.mainViewService = new MainViewService(this.controllerFactory);
        this.dialogService = new DialogService(this.controllerFactory, mainStage);
        this.youtubeDownloaderService = new YoutubeDownloaderService();
        this.youtubeEntityService = new YoutubeEntityService();
        this.youtubeArchiverService = new YoutubeArchiverService(this.mainViewService,this.youtubeEntityService, this.youtubeDownloaderService);

        IocContainer.Set(Configuration.class, this.configuration);
        IocContainer.Set(ControllerFactory.class, this.controllerFactory);
        IocContainer.Set(MainViewService.class, this.mainViewService);
        IocContainer.Set(DialogService.class, this.dialogService);
        IocContainer.Set(YoutubeDownloaderService.class, this.youtubeDownloaderService);
        IocContainer.Set(YoutubeEntityService.class, this.youtubeEntityService);
        IocContainer.Set(YoutubeArchiverService.class, this.youtubeArchiverService);

        // Initialize Services
        this.youtubeDownloaderService.Initialize(this.configuration);
        this.youtubeEntityService.Initialize(this.configuration);
        this.youtubeArchiverService.Initialize(this.configuration);

        // -> Main View (load)
        var parent = this.mainViewService.LoadMainView(null);

        // Create Scene
        this.mainScene = new Scene(parent, 800, 600);
        mainStage.setTitle("Youtube Archiver");
        mainStage.setScene(this.mainScene);
        mainStage.setMinWidth(600);
        mainStage.setMinHeight(400);

        // -> Show() (main window)
        mainStage.show();
    }
}
