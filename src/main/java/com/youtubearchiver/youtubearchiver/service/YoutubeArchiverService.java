package com.youtubearchiver.youtubearchiver.service;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.event.DatabaseChangedEvent;
import YoutubeArchiverDatabase.event.DatabaseChangedEventData;
import YoutubeArchiverDatabase.event.EventAggregator;
import YoutubeArchiverDatabase.model.shellRunner.event.YoutubeDownloaderRequest;
import YoutubeArchiverDatabase.service.model.EntityPagedRequest;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.model.shellRunner.event.YoutubeChannelIdResult;
import YoutubeArchiverDatabase.service.*;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.YoutubeDownloaderBrowserType;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.YoutubeDownloaderRunType;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import YoutubeArchiverDatabase.utility.StringUtility;
import YoutubeArchiverDatabase.database.model.*;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.service.YoutubeEntityService;
import com.youtubearchiver.youtubearchiver.MainUIService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.service.DialogSequenceService;
import com.youtubearchiver.youtubearchiver.event.LoadEntityTreeCountCompletedEvent;
import com.youtubearchiver.youtubearchiver.event.eventModel.EntityTreeCountResult;
import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import com.youtubearchiver.youtubearchiver.model.*;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeCellData;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityTreeCountModel;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;
import com.youtubearchiver.youtubearchiver.utility.FXTask;
import com.youtubearchiver.youtubearchiver.utility.FXTaskHelper;
import javafx.application.Platform;

import java.util.HashMap;

/// Primary data (model) service for the application:  stateful cache of database data; prepares
/// data "model" pieces (see DisplayDataModelBase); handles database triggers; handles eviction of
/// cache and data persistence needed to supply data model.
public class YoutubeArchiverService
{
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeServiceRunner youtubeServiceRunner;
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeDownloaderService youtubeDownloaderService;
    private final YoutubeGoogleService youtubeGoogleService;
    private final DialogSequenceService dialogSequenceService;
    private final MainUIService mainUIService;

    private final HashMap<String, ChannelModel> loadedChannels;
    private final HashMap<String, CommentThreadModelVideo> loadedVideoComments;      // By Video Id
    private final HashMap<String, CommentThreadModelUser> loadedUserComments;        // By User Id
    private final HashMap<String, UserModel> loadedUsers;
    private final HashMap<String, VideoModel> loadedVideos;

    String databaseChangedToken;
    private boolean databaseChanged;

    @IocConstructor
    public YoutubeArchiverService(YoutubeArchiverConfiguration configuration,
                                  YoutubeEntityService youtubeEntityService,
                                  YoutubeServiceRunner youtubeServiceRunner,
                                  YoutubeDownloaderService youtubeDownloaderService,
                                  YoutubeGoogleService youtubeGoogleService,
                                  DialogSequenceService dialogSequenceService,
                                  MainUIService mainUIService)
    {
        this.configuration = configuration;
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeServiceRunner = youtubeServiceRunner;
        this.youtubeDownloaderService = youtubeDownloaderService;
        this.youtubeGoogleService = youtubeGoogleService;
        this.dialogSequenceService = dialogSequenceService;
        this.mainUIService = mainUIService;

        this.loadedChannels = new HashMap<>();
        this.loadedVideoComments = new HashMap<>();
        this.loadedUserComments = new HashMap<>();
        this.loadedUsers = new HashMap<>();
        this.loadedVideos = new HashMap<>();

        this.databaseChanged = false;

        this.databaseChangedToken = EventAggregator.GetEvent(DatabaseChangedEvent.class)
                                                   .Subscribe(result ->
        {
            Platform.runLater(() -> this.OnDatabaseChanged(result));
        });
    }

    public void AddUpdateVideo(String videoId)
    {
        RunAsync(YoutubeArchiverServiceEvent.AddUpdateVideo, new FXTask<>((videoId_) ->
        {
            var serviceRunner = this.youtubeEntityService.GetEntityWhere(ServiceRunnerVideo.class, SearchFilterModel.FromEquals(ServiceRunnerVideo.class, "videoId", videoId_));
            var isDefault = serviceRunner == null;

            // Default Runner:  Clone and set targetId
            if (isDefault)
            {
                serviceRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultVideoRunner, videoId_);

                // Persist Runner
                this.youtubeEntityService.AddUpdateEntity(serviceRunner);
            }

            // -> Execute Service Runner
            return this.youtubeServiceRunner.RunVideo(serviceRunner);

        }, videoId));
    }
    public void AddUpdateChannel(String channelId)
    {
        RunAsync(YoutubeArchiverServiceEvent.AddUpdateChannel, new FXTask<>((channelId_) ->
        {
            var serviceRunner = this.youtubeEntityService.GetEntityWhere(ServiceRunnerChannel.class, SearchFilterModel.FromEquals(ServiceRunnerChannel.class, "channelId", channelId_));
            var isDefault = serviceRunner == null;

            // Default Runner:  Clone and set targetId
            if (isDefault)
            {
                serviceRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultChannelRunner, channelId_);

                // Persist Runner
                this.youtubeEntityService.AddUpdateEntity(serviceRunner);
            }

            // -> Execute Service Runner
            return this.youtubeServiceRunner.RunChannel(serviceRunner);

        }, channelId));
    }
    public void AddUpdateChannel_ByName()
    {
        // Executes:  Dialog Sequence, Synchronous (async/await) call to yt-dlp, Handles UI
        var channelId = GetChannelId();

        if (channelId == null)
            return;

        RunAsync(YoutubeArchiverServiceEvent.AddUpdateChannel, new FXTask<>((channelId_) ->
        {
            // -> Youtube Archiver Service (Video Service Runner)
            var serviceRunner = this.youtubeEntityService.GetEntityWhere(ServiceRunnerChannel.class, SearchFilterModel.FromEquals(ServiceRunnerChannel.class, "channelId", channelId_));
            var isDefault = serviceRunner == null;

            // Default Runner:  Clone and set targetId
            if (isDefault)
            {
                serviceRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultChannelRunner, channelId_);

                // Persist Runner
                this.youtubeEntityService.AddUpdateEntity(serviceRunner);
            }

            // -> Execute Service Runner
            return this.youtubeServiceRunner.RunChannel(serviceRunner);

        }, channelId));
    }
    public void GoogleAPI_GetSubscribedChannels()
    {
        RunAsync(YoutubeArchiverServiceEvent.AddUpdateBulk, new FXTask<>(_ ->
        {
            // Get Subscribed Channels
            var channels = this.youtubeGoogleService.GetMyChannels();

            // Adds YoutubeChannel instances using bulk insert
            return this.youtubeEntityService.AddUpdateEntitiesBulk(ChannelView.class, channels);

        }, true));
    }
    public void DeleteVideo(String videoId)
    {
        // YoutubeVideo             (soft delete)
        // YoutubeVideoExtension    (soft orphan)
        // YoutubeComment           (soft delete)
        // YoutubeChat              (soft delete)
        // LocalComment             (soft delete)
        // ServiceRunner            (soft delete)
        // OnlineEntity             (same hierarchy)
        // TrackedEntity            (same hierarchy) (actual delete setting)
    }
    public void DeleteChannel(String channelId)
    {

    }
    public void DeleteUser(String commentId)
    {

    }
    public void DeleteLocalComment(String localCommentId)
    {

    }

    private String GetChannelId()
    {
        try
        {
            // User Enters URL / Channel Name
            var dialogResult = this.dialogSequenceService.GetChannelNameDialogSequence();

            // -> Result
            if (dialogResult.result)
            {
                // We need to fetch the channel ID using the yt-dlp service
                var request = YoutubeDownloaderRequest.ChannelName(YoutubeDownloaderRunType.ChannelId,
                                                                   YoutubeDownloaderBrowserType.Firefox,
                                                                   dialogResult.userData.rawData,
                                                                   dialogResult.userData.processedData);

                var result = (YoutubeChannelIdResult)this.youtubeDownloaderService.ExecuteRequest(request);

                return result.GetChannelId();
            }
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
        return null;
    }

    public ChannelModel GetChannelModel(String id)
    {
        if (!this.loadedChannels.containsKey(id))
            LoadChannel(id);

        if (!this.loadedChannels.containsKey(id))
            throw new IllegalArgumentException("Channel with id " + id + " not found");

        return this.loadedChannels.get(id);
    }

    public VideoModel GetVideoModel(String id)
    {
        if (!this.loadedVideos.containsKey(id))
            LoadVideo(id);

        if (!this.loadedVideos.containsKey(id))
            throw new IllegalArgumentException("Video with id " + id + " not found");

        return this.loadedVideos.get(id);
    }

    public UserModel GetUserModel(String id)
    {
        if (!this.loadedUsers.containsKey(id))
            LoadUser(id);

        if (!this.loadedUsers.containsKey(id))
            throw new IllegalArgumentException("User with id " + id + " not found");

        return this.loadedUsers.get(id);
    }

    public CommentThreadModelVideo GetCommentsForVideoModel(String id)
    {
        if (!this.loadedVideoComments.containsKey(id))
            LoadCommentsForVideo(id);

        if (!this.loadedVideoComments.containsKey(id))
            throw new IllegalArgumentException("Video with id " + id + " not found");

        return this.loadedVideoComments.get(id);
    }

    public CommentThreadModelUser GetCommentsForUserModel(String id)
    {
        if (!this.loadedUserComments.containsKey(id))
            LoadCommentsForUser(id);

        if (!this.loadedUserComments.containsKey(id))
            throw new IllegalArgumentException("User with id " + id + " not found");

        return this.loadedUserComments.get(id);
    }

    public <T extends YoutubeArchiverViewBase> void GetEntityTreeCountModel(EntityTreeCellData data)
    {
        RunAsync(YoutubeArchiverServiceEvent.EntityTreeCount, new FXTask<>((input) ->
        {
            // Task Thread
            var result = new EntityTreeCountModel(input.groupType);

            var countTotal = this.youtubeEntityService.GetEntityCountWhere(input.entityType, input.query);
            var unreadTotal = this.youtubeEntityService.GetEntityCountWhere(input.entityType, input.unreadQuery);
            var importantTotal = this.youtubeEntityService.GetEntityCountWhere(input.entityType, input.importantQuery);
            var suspiciousTotal = this.youtubeEntityService.GetEntityCountWhere(input.entityType, input.suspiciousQuery);
            var maliciousTotal = this.youtubeEntityService.GetEntityCountWhere(input.entityType, input.maliciousQuery);

            result.Set(countTotal, unreadTotal, importantTotal, suspiciousTotal,  maliciousTotal, 0);

            // Success!
            Platform.runLater(() ->
            {
                EventAggregator.GetEvent(LoadEntityTreeCountCompletedEvent.class)
                               .Publish(new EntityTreeCountResult(input, result));
            });

            return result;

        }, data));
    }

    private void LoadChannel(String id)
    {
        try
        {
            var entity = this.youtubeEntityService.GetEntity(ChannelView.class, id);
            var label = String.format("Youtube Archiver Channel (%1s)", StringUtility.Truncate(entity.GetName(), FXHeaderFactory.MaxHeaderLength));
            var request = new EntityPagedRequest<>(VideoView.class, SearchFilterModel.FromEquals(VideoView.class, "channelId", id), 1, Integer.MAX_VALUE);
            var result = this.youtubeEntityService.GetEntities(request);
            var model = new ChannelModel(entity, label, result.entities);

            this.loadedChannels.put(id, model);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error loading channel (or involved view)", e).Publish();
        }
    }
    private void LoadVideo(String id)
    {
        try
        {
            var entity = this.youtubeEntityService.GetEntity(VideoView.class, id);
            var label = String.format("Youtube Archiver Video (%1s)", StringUtility.Truncate(entity.GetName(), FXHeaderFactory.MaxHeaderLength));
            var request = new EntityPagedRequest<>(CommentView.class, SearchFilterModel.Default(VideoView.class), 1, Integer.MAX_VALUE);
            var response = this.youtubeEntityService.GetVideoComments(request, id);
            var liveChat = this.youtubeEntityService.GetVideoLiveChat(id);
            var model = new VideoModel(entity, label, response.entities, liveChat);

            this.loadedVideos.put(id, model);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error loading channel (or involved view)", e).Publish();
        }
    }
    private void LoadCommentsForVideo(String videoId)
    {

    }
    private void LoadCommentsForUser(String userId)
    {

    }
    private void LoadUser(String id)
    {

    }

    /// Runs a task of a payload <code>T</code> with UI and error handling.
    private <TIn, TOut> void RunAsync(YoutubeArchiverServiceEvent event, FXTask<TIn, TOut> task)
    {
        // Disble UI
        this.mainUIService.BeginUpdate(event);

        FXTaskHelper.RunAsync(() ->
        {
            // Enable UI
            RunAsyncSuccess(event);

            // Proceed to update UI from database
            if (this.databaseChanged)
            {
                this.mainUIService.BroadcastDatabaseUpdate(true);
                this.databaseChanged = false;
            }

        },
        (e) ->
        {
            // Enable UI
            RunAsyncError(event, e);

        },task);

    }
    private void RunAsyncSuccess(YoutubeArchiverServiceEvent event)
    {
        // Enable UI
        this.mainUIService.EndUpdate(event);
    }
    private void RunAsyncError(YoutubeArchiverServiceEvent event, Throwable e)
    {
        // Enable UI
        this.mainUIService.EndUpdate(event);

        // Log Error
        ApplicationLog.System()
                      .Error("Error running async tasks: " + e.getMessage(), e)
                      .Publish();
    }

    private void OnDatabaseChanged(DatabaseChangedEventData event)
    {
        this.databaseChanged |= event.result.GetChangesMade();

        // Evict Cache
        this.loadedChannels.clear();
        this.loadedVideos.clear();
        this.loadedUsers.clear();
        this.loadedUserComments.clear();
        this.loadedVideoComments.clear();
    }
}
