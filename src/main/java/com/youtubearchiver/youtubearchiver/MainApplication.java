package com.youtubearchiver.youtubearchiver;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.ServiceRunnerType;
import YoutubeArchiverDatabase.Event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Event.LogMessageEvent;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerTypes;
import YoutubeArchiverDatabase.Service.*;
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
    private YoutubeEntityService youtubeEntityService;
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
        EventAggregator.RegisterEvent(new LogMessageEvent());
        EventAggregator.RegisterEvent(new DatabaseChangedEvent());
        EventAggregator.RegisterEvent(new ServiceRunnerVideoCompleteEvent());
        EventAggregator.RegisterEvent(new ServiceRunnerChannelCompleteEvent());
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
        this.mainUIService = new MainUIService(mainStage, this.controllerFactory);
        this.dialogService = new DialogService(this.controllerFactory, mainStage);

        this.youtubeDownloaderService = new YoutubeDownloaderService();
        this.youtubeEntityService = new YoutubeEntityService();
        this.youtubeGoogleService = new YoutubeGoogleService();
        this.youtubeServiceRunner = new YoutubeServiceRunner(this.configuration, this.youtubeDownloaderService, this.youtubeEntityService);
        this.dialogSequenceService = new DialogSequenceService(this.youtubeEntityService, this.dialogService);
        this.youtubeArchiverService = new YoutubeArchiverService(this.configuration,
                                                                 this.youtubeEntityService,
                                                                 this.youtubeServiceRunner,
                                                                 this.youtubeDownloaderService,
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
        IocContainer.Set(YoutubeEntityService.class, this.youtubeEntityService);
        IocContainer.Set(YoutubeGoogleService.class, this.youtubeGoogleService);
        IocContainer.Set(YoutubeArchiverService.class, this.youtubeArchiverService);
        IocContainer.Set(YoutubeArchiverConfigurationService.class, this.youtubeArchiverConfigurationService);

        // Initialize Services
        this.youtubeGoogleService.Initialize(this.configuration);
        this.youtubeDownloaderService.Initialize(this.configuration);
        this.youtubeEntityService.Initialize(this.configuration);
        this.youtubeArchiverService.Initialize(this.configuration);

        // Service Runner Defaults
        var serviceRunnerTypes = this.youtubeEntityService.GetEntities(ServiceRunnerType.class);

        var videoRunnerType = serviceRunnerTypes.stream().filter(item -> item.name.equals(ServiceRunnerTypes.Video.getName())).findFirst();
        var channelRunnerType = serviceRunnerTypes.stream().filter(item -> item.name.equals(ServiceRunnerTypes.Channel.getName())).findFirst();

        if (videoRunnerType.isEmpty() ||
            channelRunnerType.isEmpty())
        {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Initialization Error:  Service Runner Types invalid. Please check database was installed properly.");

            System.exit(1);
        }

        // Service Runner Defaults:  Type IDs Initialized
        this.configuration.defaultVideoRunner.serviceRunnerTypeId = videoRunnerType.get().id;
        this.configuration.defaultChannelRunner.serviceRunnerTypeId = channelRunnerType.get().id;

        // Initialize Main Stage -> Show Main Stage
        if (!this.mainUIService.InitializeMainStage())
            System.exit(1);
    }
}
