package com.youtubearchiver.youtubearchiver.Service;

import YoutubeArchiverDatabase.Configuration;
import YoutubeArchiverDatabase.Event.EventAggregator;
import YoutubeArchiverDatabase.IYoutubeArchiverInitializer;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Model.*;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat.YoutubeLiveChat;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.YoutubeDownloaderRunType;
import com.youtubearchiver.youtubearchiver.Controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.DataModel.YoutubeDownloaderRequest;
import com.youtubearchiver.youtubearchiver.DataModel.YoutubeDownloaderResponse;
import com.youtubearchiver.youtubearchiver.Event.YoutubeChannelVideoListCompleteEvent;
import com.youtubearchiver.youtubearchiver.Event.YoutubeVideoLiveChatCompleteEvent;
import com.youtubearchiver.youtubearchiver.Event.YoutubeVideoMetadataCompleteEvent;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.Model.ChannelModel;
import com.youtubearchiver.youtubearchiver.Model.CommentThreadModel;
import com.youtubearchiver.youtubearchiver.Model.UserModel;
import com.youtubearchiver.youtubearchiver.Model.VideoModel;
import javafx.application.Platform;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/// Primary data (model) service for the application:  stateful cache of database data; prepares
/// data "model" pieces (see DisplayDataModelBase); handles database triggers; handles eviction of
/// cache and data persistence needed to supply data model.
public class YoutubeArchiverService implements IYoutubeArchiverInitializer
{
    private final MainViewService mainViewService;
    private final YoutubeEntityService youtubeEntityService;
    private final YoutubeDownloaderService youtubeDownloaderService;

    private final HashMap<String, ChannelModel> loadedChannels;
    private final HashMap<String, CommentThreadModel<YoutubeVideo>> loadedVideoComments;      // By Video Id
    private final HashMap<String, CommentThreadModel<YoutubeUser>> loadedUserComments;        // By User Id
    private final HashMap<String, UserModel> loadedUsers;
    private final HashMap<String, VideoModel> loadedVideos;

    private boolean initialized;

    @IocConstructor
    public YoutubeArchiverService(MainViewService mainViewService, YoutubeEntityService youtubeEntityService, YoutubeDownloaderService youtubeDownloaderService)
    {
        this.mainViewService = mainViewService;
        this.youtubeEntityService = youtubeEntityService;
        this.youtubeDownloaderService = youtubeDownloaderService;

        this.loadedChannels = new HashMap<>();
        this.loadedVideoComments = new HashMap<>();
        this.loadedUserComments = new HashMap<>();
        this.loadedUsers = new HashMap<>();
        this.loadedVideos = new HashMap<>();

        this.initialized = false;

        // Services:  We're going to perform some basic yt-dlp requests
        //
        // Event Subscriptions:  YoutubeChannelVideoListCompleteEvent, YoutubeVideoMetadataCompleteEvent, YoutubeVideoLiveChatCompleteEvent
        //

        EventAggregator.GetEvent(YoutubeChannelVideoListCompleteEvent.class)
                       .Subscribe((response) ->
                       {
                            // Main Thread
                            Platform.runLater(() -> OnYoutubeChannelListDownloadComplete(response));
                       });

        EventAggregator.GetEvent(YoutubeVideoMetadataCompleteEvent.class)
                       .Subscribe(response ->
                       {
                            // Main Thread
                            Platform.runLater(() -> OnYoutubeVideoMetadataComplete(response));
                       });

        EventAggregator.GetEvent(YoutubeVideoLiveChatCompleteEvent.class)
                       .Subscribe(response ->
                        {
                            // Main Thread
                            Platform.runLater(() -> OnYoutubeVideoLiveChatComplete(response));
                        });
    }

    /// Provides entities from the YoutubeEntityService (directly) as a Map.
    /// @param type Type of entity to retrieve
    /// @return Map of entities by Id
    /// @param <T> Type of database entity
    public <T extends YoutubeArchiverEntityBase> Map<String, T> GetEntities(Class<T> type)
    {
        return this.youtubeEntityService
                   .GetEntities(type)
                   .stream()
                   .collect(Collectors.toMap(YoutubeArchiverEntityBase::GetId, item -> (T)item));
    }

    /// Provides entity from the YoutubeEntityService (directory)
    /// @param type Type of entity
    /// @param id Id of the entity
    /// @return The entity (from the local database)
    /// @param <T> Type of entity
    public <T extends YoutubeArchiverEntityBase> T GetEntity(Class<T> type, String id)
    {
        return this.youtubeEntityService.GetEntity(type, id);
    }

    /// Returns count for specified entity
    /// @param type Type of database entity
    /// @return Count of the number of rows in the entity table
    /// @param <T> Type of entity
    public <T extends YoutubeArchiverEntityBase> int GetEntityCount(Class<T> type)
    {
        return this.youtubeEntityService.GetEntityCount(type);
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

    public <T extends YoutubeArchiverEntityBase> boolean UpdateEntity(T entity)
    {
        return this.youtubeEntityService.UpdateEntity(entity);
    }

    /// Initializes the component with the application configuration
    ///
    /// @param configuration Application configuration
    public void Initialize(Configuration configuration)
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
            var entity = this.youtubeEntityService.GetEntity(YoutubeChannel.class, id);
            var label = String.format("Channel (%1s)", entity.GetName());
            var videos = this.youtubeEntityService.GetChannelVideos(id);
            var model = new ChannelModel(entity, label, videos);
            var view = this.mainViewService.LoadChannelView(model);

            model.SetView(view);

            this.loadedChannels.put(id, model);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error loading channel (or involved view)", e));
        }
    }
    private void LoadVideo(String id)
    {
        try
        {
            var entity = this.youtubeEntityService.GetEntity(VideoView.class, id);
            var label = String.format("Video (%1s)", entity.GetName());
            var comments = this.youtubeEntityService.GetVideoComments(id);
            var liveChat = this.youtubeEntityService.GetVideoLiveChat(id);
            var model = new VideoModel(entity, label, comments, liveChat);
            var view = this.mainViewService.LoadVideoView(model);

            model.SetView(view);

            this.loadedVideos.put(id, model);
        }
        catch (Exception e)
        {
            ApplicationHelpers.Log(LogMessage.Error("Error loading channel (or involved view)", e));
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

    // Youtube Channel Video List -> (Add/Update YoutubeChannel, get video metadata)
    private void OnYoutubeChannelListDownloadComplete(YoutubeDownloaderResponse<List<String>> response)
    {
        // Request Failed
        if (!response.result)
            return;

        // Send requests for individual video metadata
        for (var videoId : response.payload)
        {
            var request = new YoutubeDownloaderRequest();
            request.videoId = videoId;
            request.runType = YoutubeDownloaderRunType.VideoMetadata;

            // -> Async Request (Video Metadata)
            this.youtubeDownloaderService.ExecuteRequestAsync(request);
        }
    }

    // Youtube Video Metadata -> (Add/Update YoutubeChannel) (Add/Update YoutubeVideo)
    //                        -> Youtube Video Live Chat (Runner)
    private void OnYoutubeVideoMetadataComplete(YoutubeDownloaderResponse<YoutubeVideoMetadata> response)
    {
        // Request Failed
        if (!response.result)
            return;

        this.youtubeEntityService.ApplyMetadataResult(response.payload);

        // TODO: Find better way to manage event chains.. Maybe there should be a centralized workflow for
        //       each download feature (which we're not done with)

        // -> Youtube Video Live Chat
        if (response.payload.wasLive ||
            response.payload.isLive)
        {
            var request = new YoutubeDownloaderRequest();
            request.videoId = response.payload.id;
            request.runType = YoutubeDownloaderRunType.VideoLiveChat;

            // -> Async Request (Video Metadata)
            this.youtubeDownloaderService.ExecuteRequestAsync(request);
        }
    }

    // Youtube Live Chat -> (Add/Update YoutubeChat(s))
    private void OnYoutubeVideoLiveChatComplete(YoutubeDownloaderResponse<YoutubeLiveChat> response)
    {
        // Request Failed
        if (!response.result)
            return;

        this.youtubeEntityService.ApplyLiveChatResult(response.payload);
    }
}
