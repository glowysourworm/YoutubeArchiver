package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.event.LogMessageEvent;
import YoutubeArchiverDatabase.model.service.YoutubeArchiverConfigurationService;
import YoutubeArchiverDatabase.service.*;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import YoutubeArchiverDatabase.service.databaseSession.YoutubeArchiverSessionFactory;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogService;
import com.youtubearchiver.youtubearchiver.event.*;
import com.youtubearchiver.youtubearchiver.service.YoutubeArchiverService;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class MainApplication extends Application 
{
    /// Primary (user-end) configuration for the application
    private YoutubeArchiverConfiguration configuration;

    // Initialization (here)
    private boolean initializationError;

    // Application Components:  (IOC components)
    private ControllerFactory controllerFactory;
    private MainUIService mainUIService;
    private DialogService dialogService;
    private DialogSequenceService dialogSequenceService;
    private YoutubeGoogleService youtubeGoogleService;
    private YoutubeArchiverEntityService youtubeArchiverEntityService;
    private YoutubeServiceRunner youtubeServiceRunner;
    private YoutubeDownloaderService youtubeDownloaderService;
    private YoutubeArchiverService youtubeArchiverService;
    private YoutubeArchiverConfigurationService youtubeArchiverConfigurationService;

    @Override
    public void init() throws Exception
    {
        // Base class initialization
        super.init();

        // Event Aggregator:  Experimenting with event aggregator pattern.. The observable
        //                    pattern will work here as well.
        //
        EventAggregator.RegisterEvent(new LoadChannelRequestEvent());
        EventAggregator.RegisterEvent(new LoadChannelVideoDetailsRequestEvent());
        EventAggregator.RegisterEvent(new LoadEntityListEvent());
        EventAggregator.RegisterEvent(new LoadUserCommentsRequestEvent());
        EventAggregator.RegisterEvent(new LoadUserRequestEvent());
        EventAggregator.RegisterEvent(new LoadVideoCommentsRequestEvent());
        EventAggregator.RegisterEvent(new LoadVideoRequestEvent());
        EventAggregator.RegisterEvent(new LoadEntityTreeCountCompletedEvent());
        EventAggregator.RegisterEvent(new LogMessageEvent());
        EventAggregator.RegisterEvent(new DatabaseChangedEvent());
        EventAggregator.RegisterEvent(new ReInitializeDataEvent());
        EventAggregator.RegisterEvent(new ExitApplicationEvent());

        // Log Initialization:  PRIMARY CONSOLE OUTPUT!
        EventAggregator.GetEvent(LogMessageEvent.class)
                       .Subscribe(message ->
        {
            System.out.println(message.FormatForTerminalOutput());
        });

        // Shutdown Sequence:  Confirmation Dialog; Layout Save(s); Configuration Save;
        //                     Controller Shutdown / Dispose (may involve database interaction);
        //                     Application Exit
        EventAggregator.GetEvent(ExitApplicationEvent.class)
                       .Subscribe(error ->
        {
            System.exit(error ? 1 : 0);
        });

        // Configuration Service:  Initialize with command line (configuration file)
        var configurationFile = !getParameters().getRaw().isEmpty() ? getParameters().getRaw().getFirst() : null;

        // Configuration Service:  Validate file and resolve absolute path
        this.youtubeArchiverConfigurationService = new YoutubeArchiverConfigurationService(configurationFile);

        // Read Configuration
        this.configuration = this.youtubeArchiverConfigurationService.Open();

        // Validate
        this.initializationError = (this.configuration == null);
    }

    @Override
    public void start(Stage mainStage) throws Exception
    {
        // Initialization Result:  Can now be shown to the user
        if (this.initializationError)
        {
            Exit("Initialization Error", "Please check database configuration");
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
        this.mainUIService = new MainUIService(mainStage, this.controllerFactory);
        this.dialogService = new DialogService(this.controllerFactory, mainStage);

        this.youtubeDownloaderService = new YoutubeDownloaderService();
        this.youtubeArchiverEntityService = new YoutubeArchiverEntityService();
        this.youtubeGoogleService = new YoutubeGoogleService();
        this.youtubeServiceRunner = new YoutubeServiceRunner(this.configuration, this.youtubeDownloaderService, this.youtubeArchiverEntityService);
        this.dialogSequenceService = new DialogSequenceService(this.youtubeArchiverEntityService, this.dialogService);
        this.youtubeArchiverService = new YoutubeArchiverService(this.configuration,
                                                                 this.youtubeArchiverEntityService,
                                                                 this.youtubeServiceRunner,
                                                                 this.youtubeDownloaderService,
                                                                 this.youtubeGoogleService,
                                                                 this.dialogSequenceService,
                                                                 this.mainUIService);

        IocContainer.Set(HostServices.class, getHostServices());
        IocContainer.Set(YoutubeArchiverConfiguration.class, this.configuration);
        IocContainer.Set(ControllerFactory.class, this.controllerFactory);
        IocContainer.Set(MainUIService.class, this.mainUIService);
        IocContainer.Set(DialogService.class, this.dialogService);
        IocContainer.Set(DialogSequenceService.class, this.dialogSequenceService);
        IocContainer.Set(YoutubeDownloaderService.class, this.youtubeDownloaderService);
        IocContainer.Set(YoutubeServiceRunner.class, this.youtubeServiceRunner);
        IocContainer.Set(YoutubeArchiverEntityService.class, this.youtubeArchiverEntityService);
        IocContainer.Set(YoutubeGoogleService.class, this.youtubeGoogleService);
        IocContainer.Set(YoutubeArchiverService.class, this.youtubeArchiverService);
        IocContainer.Set(YoutubeArchiverConfigurationService.class, this.youtubeArchiverConfigurationService);

        // Initialize Services
        var initialized = YoutubeArchiverSessionFactory.Initialize(this.configuration);
        initialized = this.youtubeGoogleService.Initialize(this.configuration);
        initialized &= this.youtubeDownloaderService.Initialize(this.configuration);
        initialized &= this.youtubeArchiverEntityService.Initialize(this.configuration);

        // Initialize Main Stage -> Show Main Stage
        if (!initialized || !this.mainUIService.InitializeMainStage())
        {
            Exit("Initialization Error", "Please check database configuration");
        }
    }

    private void Exit(String title, String message)
    {
        var alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(message);
        alert.showAndWait();

        System.exit(1);
    }
}
