package com.youtubearchiver.youtubearchiver.service;

import YoutubeArchiverDatabase.Configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeUser;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeVideo;
import YoutubeArchiverDatabase.Logging.LogMessage;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.MainViewService;
import com.youtubearchiver.youtubearchiver.model.ChannelModel;
import com.youtubearchiver.youtubearchiver.model.CommentThreadModel;
import com.youtubearchiver.youtubearchiver.model.UserModel;
import com.youtubearchiver.youtubearchiver.model.VideoModel;

import java.util.HashMap;

/// Primary data (model) service for the application:  stateful cache of database data; prepares
/// data "model" pieces (see DisplayDataModelBase); handles database triggers; handles eviction of
/// cache and data persistence needed to supply data model.
public class YoutubeArchiverService
{
    private final MainViewService mainViewService;
    private final YoutubeEntityService youtubeEntityService;

    private final HashMap<String, ChannelModel> loadedChannels;
    private final HashMap<String, CommentThreadModel<YoutubeVideo>> loadedVideoComments;      // By Video Id
    private final HashMap<String, CommentThreadModel<YoutubeUser>> loadedUserComments;        // By User Id
    private final HashMap<String, UserModel> loadedUsers;
    private final HashMap<String, VideoModel> loadedVideos;

    private boolean initialized;

    @IocConstructor
    public YoutubeArchiverService(MainViewService mainViewService, YoutubeEntityService youtubeEntityService)
    {
        this.mainViewService = mainViewService;
        this.youtubeEntityService = youtubeEntityService;

        this.loadedChannels = new HashMap<>();
        this.loadedVideoComments = new HashMap<>();
        this.loadedUserComments = new HashMap<>();
        this.loadedUsers = new HashMap<>();
        this.loadedVideos = new HashMap<>();

        this.initialized = false;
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

//    // Youtube Channel Video List -> (Add/Update YoutubeChannel, get video metadata)
//    private void OnYoutubeChannelListDownloadComplete(YoutubeDownloaderResponse<List<String>> response)
//    {
//        // Request Failed
//        if (!response.result)
//            return;
//
//        // Send requests for individual video metadata
//        for (var videoId : response.payload)
//        {
//            var request = new YoutubeDownloaderRequest();
//            request.videoId = videoId;
//            request.runType = YoutubeDownloaderRunType.VideoMetadata;
//
//            // -> Async Request (Video Metadata)
//            this.youtubeDownloaderService.ExecuteRequestAsync(request);
//        }
//    }
//
//    // Youtube Video Metadata -> (Add/Update YoutubeChannel) (Add/Update YoutubeVideo)
//    //                        -> Youtube Video Live Chat (Runner)
//    private void OnYoutubeVideoMetadataComplete(YoutubeDownloaderResponse<YoutubeVideoMetadata> response)
//    {
//        // Request Failed
//        if (!response.result)
//            return;
//
//        this.youtubeEntityService.ApplyMetadataResult(response.payload);
//
//        // TODO: Find better way to manage event chains.. Maybe there should be a centralized workflow for
//        //       each download feature (which we're not done with)
//
//        // -> Youtube Video Live Chat
//        if (response.payload.was_live ||
//            response.payload.is_live)
//        {
//            var request = new YoutubeDownloaderRequest();
//            request.videoId = response.payload.id;
//            request.runType = YoutubeDownloaderRunType.VideoLiveChat;
//
//            // -> Async Request (Video Metadata)
//            this.youtubeDownloaderService.ExecuteRequestAsync(request);
//        }
//    }
//
//    // Youtube Live Chat -> (Add/Update YoutubeChat(s))
//    private void OnYoutubeVideoLiveChatComplete(YoutubeDownloaderResponse<YoutubeLiveChat> response)
//    {
//        // Request Failed
//        if (!response.result)
//            return;
//
//        this.youtubeEntityService.ApplyLiveChatResult(response.payload);
//    }
}
