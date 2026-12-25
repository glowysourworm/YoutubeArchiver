package com.youtubearchiver.youtubearchiver.dialog.service;

import YoutubeArchiverDatabase.DatabaseModel.ChannelView;
import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Model.SearchFilterModel;
import YoutubeArchiverDatabase.Service.YoutubeEntityService;
import YoutubeArchiverDatabase.Utility.YoutubeUrlParser;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfirmationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogSequenceResult;
import com.youtubearchiver.youtubearchiver.dialog.model.TextFieldDialogModel;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

/// Component that performs shared dialog sequences related to normal user
/// interaction:  Video Actions; Channel Actions; User Actions; etc...
public class DialogSequenceService
{
    private final YoutubeEntityService youtubeEntityService;
    private final DialogService dialogService;

    @IocConstructor
    public DialogSequenceService(YoutubeEntityService youtubeEntityService, DialogService dialogService)
    {
        this.youtubeEntityService = youtubeEntityService;
        this.dialogService = dialogService;
    }

    /// Shows video request dialog; and verifies existing video. Returns the result along with the
    /// input video ID
    public DialogSequenceResult<String> GetVideoDialogSequence()
    {
        try
        {
            // User Input:  Video URL (or ID)
            var videoId = GetVideoId();

            if (videoId == null)
                return new DialogSequenceResult<>(false, null);

            // Check Existing Video
            var existingVideo = this.youtubeEntityService.GetEntity(VideoView.class, videoId);

            // Check Is Downloaded
            if (existingVideo != null && existingVideo.isDownloaded)
            {
                // TODO: Navigate to video option
                if (ShowConfirmation("Video media file already exists", "Would you like to re-download this video?"))
                    return new DialogSequenceResult<>(true, videoId);

                else
                    return new DialogSequenceResult<>(false, videoId);
            }

            return new DialogSequenceResult<>(true, videoId);
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    public DialogSequenceResult<String> GetChannelNameDialogSequence()
    {
        try
        {
            // User Input:  Channel URL (or @ChannelName)
            var channelName = GetChannelName();

            if (channelName == null)
                return new DialogSequenceResult<>(false, null);

            // Check Existing Channel
            var existingChannel = this.youtubeEntityService.GetEntityWhere(ChannelView.class, SearchFilterModel.FromEquals("name", channelName));

            if (existingChannel != null)
            {
                // TODO: Navigate to video option
                if (ShowConfirmation("Channel already exists", "Would you like to overwrite this channel?"))
                    return new DialogSequenceResult<>(true, channelName);

                else
                    return new DialogSequenceResult<>(false, channelName);
            }

            return new DialogSequenceResult<>(true, channelName);
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    /// Shows a confirmation dialog
    /// @param title Title of the dialog
    /// @param message Primary message
    /// @return Confirmed (true / false)
    private boolean ShowConfirmation(String title, String message)
    {
        try
        {
            var model = new ConfirmationDialogModel(message, title, "Select OK to confirm");

            this.dialogService.ShowModalDialog(model);

            return model.getConfirm();
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }


    /// Returns video ID from user input (either URL or raw video ID)
    /// @return Video ID from a url parser
    /// @throws IllegalStateException Related to illegal dialog events
    private String GetVideoId() throws IllegalStateException
    {
        try
        {
            // Model
            var model = new TextFieldDialogModel(ApplicationViewNames.TextFieldDialogView,
                                                 "",
                                                 "Video URL",
                                                 "Add Youtube Video",
                                                 "Copy the video URL from the Youtube video you wish to import here");
            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // Youtube Url Parser
            var parser = new YoutubeUrlParser();

            // -> Result
            if (model.getConfirm() && parser.ParseVideoId(model.GetText()))
                return parser.GetResult();

            return null;
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    /// Returns channel name (@ChannelName) from user input (either URL or raw channel name)
    /// @return Channel name from a url parser
    /// @throws IllegalStateException Related to illegal dialog events
    private String GetChannelName() throws IllegalStateException
    {
        try
        {
            // Model
            var model = new TextFieldDialogModel(ApplicationViewNames.TextFieldDialogView,
                                                 "",
                                                 "Channel URL",
                                                 "Add Youtube Channel",
                                                 "Copy the channel URL for the Youtube channel you wish to import here");
            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // Youtube Url Parser
            var parser = new YoutubeUrlParser();

            // -> Result
            if (model.getConfirm() && parser.ParseChannelName(model.GetText()))
                return parser.GetResult();

            return null;
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }
}
