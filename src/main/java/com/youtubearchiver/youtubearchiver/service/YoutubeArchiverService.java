package com.youtubearchiver.youtubearchiver.service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.*;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.Model.SearchFilterModel;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedRequest;
import YoutubeArchiverDatabase.Service.ServiceModel.ServiceRunnerResult;
import YoutubeArchiverDatabase.Service.YoutubeEntityMapper;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Service.YoutubeServiceRunner;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import YoutubeArchiverDatabase.Utility.StringUtility;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerChannelCompleteEvent;
import com.youtubearchiver.youtubearchiver.event.ServiceRunnerVideoCompleteEvent;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.CommentThreadModel;
import com.youtubearchiver.youtubearchiver.model.UserModel;
import com.youtubearchiver.youtubearchiver.model.VideoModel;
import com.youtubearchiver.youtubearchiver.utility.FXHeaderFactory;

import java.util.HashMap;

/// Primary data (model) service for the application:  stateful cache of database data; prepares
/// data "model" pieces (see DisplayDataModelBase); handles database triggers; handles eviction of
/// cache and data persistence needed to supply data model.
public class YoutubeArchiverService
{
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeServiceRunner youtubeServiceRunner;
    private final YoutubeEntityService youtubeEntityService;

    private final HashMap<String, ChannelModel> loadedChannels;
    private final HashMap<String, CommentThreadModel<YoutubeVideo>> loadedVideoComments;      // By Video Id
    private final HashMap<String, CommentThreadModel<YoutubeUser>> loadedUserComments;        // By User Id
    private final HashMap<String, UserModel> loadedUsers;
    private final HashMap<String, VideoModel> loadedVideos;

    private boolean initialized;

    @IocConstructor
    public YoutubeArchiverService(YoutubeArchiverConfiguration configuration, YoutubeEntityService youtubeEntityService, YoutubeServiceRunner youtubeServiceRunner)
    {
        this.configuration = configuration;
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeServiceRunner = youtubeServiceRunner;

        this.loadedChannels = new HashMap<>();
        this.loadedVideoComments = new HashMap<>();
        this.loadedUserComments = new HashMap<>();
        this.loadedUsers = new HashMap<>();
        this.loadedVideos = new HashMap<>();

        this.initialized = false;

        this.youtubeServiceRunner.AddListener_Video(this::OnYoutubeVideoComplete);
        this.youtubeServiceRunner.AddListener_Channel(this::OnYoutubeChannelComplete);
    }

    public void ExecuteVideoServiceRunner(String videoId, boolean canUseDefault)
    {
        var serviceRunner = this.youtubeEntityService.GetServiceRunner(videoId);
        var isDefault = serviceRunner == null;

        // Default Runner:  Clone and set targetId
        if (isDefault)
        {
            serviceRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultVideoRunner, videoId);

            // Persist Runner
            this.youtubeEntityService.AddUpdateEntity(serviceRunner);
        }

        this.youtubeServiceRunner.RunAsync_Video(serviceRunner, videoId);
    }
    public void ExecuteVideoServiceRunner(VideoView video, boolean canUseDefault)
    {
        ExecuteVideoServiceRunner(video.id, canUseDefault);
    }
    public void ExecuteChannelServiceRunner(String channelId, boolean canUseDefault)
    {
        var serviceRunner = this.youtubeEntityService.GetServiceRunner(channelId);
        var isDefault = serviceRunner == null;

        // Default Runner:  Clone and set targetId
        if (isDefault)
        {
            serviceRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultChannelRunner, channelId);

            // Persist Runner
            this.youtubeEntityService.AddUpdateEntity(serviceRunner);
        }

        this.youtubeServiceRunner.RunAsync_Channel(serviceRunner, channelId);
    }
    public void ExecuteChannelServiceRunner(ChannelView channelView, boolean canUseDefault)
    {
        ExecuteChannelServiceRunner(channelView.id, canUseDefault);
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

    public CommentThreadModel<YoutubeVideo> GetCommentsForVideoModel(String id)
    {
        if (!this.loadedVideoComments.containsKey(id))
            LoadCommentsForVideo(id);

        if (!this.loadedVideoComments.containsKey(id))
            throw new IllegalArgumentException("Video with id " + id + " not found");

        return this.loadedVideoComments.get(id);
    }

    public CommentThreadModel<YoutubeUser> GetCommentsForUserModel(String id)
    {
        if (!this.loadedUserComments.containsKey(id))
            LoadCommentsForUser(id);

        if (!this.loadedUserComments.containsKey(id))
            throw new IllegalArgumentException("User with id " + id + " not found");

        return this.loadedUserComments.get(id);
    }

    /// Initializes the component with the application configuration
    ///
    /// @param configuration Application configuration
    public void Initialize(YoutubeArchiverConfiguration configuration)
    {
        // At the moment the queries will come from the controllers
        // to populate the entity model.
        this.initialized = true;
    }

    /// Returns true if the component has already been initialized
    ///
    /// @return true / false indicating initialization
    public boolean IsInitialized()
    {
        return this.initialized;
    }

    private void LoadChannel(String id)
    {
        try
        {
            var entity = this.youtubeEntityService.GetEntity(ChannelView.class, id);
            var label = String.format("Youtube Archiver Channel (%1s)", StringUtility.Truncate(entity.GetName(), FXHeaderFactory.MaxHeaderLength));
            var request = new EntityPagedRequest<>(VideoView.class, SearchFilterModel.Default(),1,Integer.MAX_VALUE);
            var result = this.youtubeEntityService.GetChannelVideos(request, id);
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
            var request = new EntityPagedRequest<>(CommentView.class, SearchFilterModel.Default(), 1, Integer.MAX_VALUE);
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

    private void OnYoutubeVideoComplete(ServiceRunnerResult<VideoView> result)
    {
        // -> Publish UI-side Event
        EventAggregator.GetEvent(ServiceRunnerVideoCompleteEvent.class)
                       .Publish(result);
    }

    private void OnYoutubeChannelComplete(ServiceRunnerResult<ChannelView> result)
    {
        // -> Publish UI-side Event
        EventAggregator.GetEvent(ServiceRunnerChannelCompleteEvent.class)
                       .Publish(result);
    }
}
