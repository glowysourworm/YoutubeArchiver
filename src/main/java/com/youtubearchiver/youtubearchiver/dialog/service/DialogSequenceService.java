package com.youtubearchiver.youtubearchiver.dialog.service;

import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import YoutubeArchiverDatabase.service.YoutubeEntityMapper;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.AddChannelDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.AddVideoDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.ConfirmationDialogModel;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogSequenceResult;

/// Component that performs shared dialog sequences related to normal user
/// interaction:  Video Actions; Channel Actions; User Actions; etc...
public class DialogSequenceService
{
    private final YoutubeArchiverConfiguration configuration;
    private final YoutubeArchiverEntityService youtubeEntityService;
    private final DialogService dialogService;

    @IocConstructor
    public DialogSequenceService(YoutubeArchiverConfiguration configuration,
                                 YoutubeArchiverEntityService youtubeEntityService,
                                 DialogService dialogService)
    {
        this.configuration = configuration;
        this.youtubeEntityService = youtubeEntityService;
        this.dialogService = dialogService;
    }

    /// Shows video request dialog; and verifies existing video. Returns the result along with the
    /// input video ID
    public DialogSequenceResult<AddVideoDialogModel> GetVideoDialogSequence()
    {
        try
        {
            // User Input:  Video URL (or ID)
            var videoDialogData = ShowAddUpdateVideoDialog();

            if (videoDialogData == null)
                return new DialogSequenceResult<>(false, videoDialogData);

            // Alrady Exists
            if (videoDialogData.isExisting())
            {
                if (ShowConfirmation("Video media file already exists", "Would you like to apply these setting and execute its service runner?"))
                    return new DialogSequenceResult<>(true, videoDialogData);

                else
                    return new DialogSequenceResult<>(false, videoDialogData);
            }

            return new DialogSequenceResult<>(true, videoDialogData);
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    public DialogSequenceResult<AddChannelDialogModel> GetChannelDialogSequence()
    {
        try
        {
            // User Input:  Channel URL (or @ChannelName)
            var dialogData = ShowAddUpdateChannelDialog();

            if (dialogData == null)
                return new DialogSequenceResult<>(false, null);

            if (dialogData.isExisting())
            {
                if (ShowConfirmation("Channel already exists", "Would you like to apply these settings and execute this service runner?"))
                    return new DialogSequenceResult<>(true, dialogData);

                else
                    return new DialogSequenceResult<>(false, dialogData);
            }

            return new DialogSequenceResult<>(true, dialogData);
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
            var model = new ConfirmationDialogModel(message, title);

            this.dialogService.ShowModalDialog(model);

            return model.getConfirm();
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }


    /// Returns video and service runner information from user interactive dialog
    /// @throws IllegalStateException Related to illegal dialog events
    private AddVideoDialogModel ShowAddUpdateVideoDialog() throws IllegalStateException
    {
        try
        {
            // Default Runner (gets modified by the dialog based on queries for the videoId)
            var initialRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultVideoRunner, null);

            // Model
            var model = new AddVideoDialogModel(initialRunner, "Add Youtube Video");

            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // -> Result
            if (model.getConfirm())
                return model;

            return null;
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }

    /// Returns channel and service runner information from user interactive dialog
    /// @throws IllegalStateException Related to illegal dialog events
    private AddChannelDialogModel ShowAddUpdateChannelDialog() throws IllegalStateException
    {
        try
        {
            // Default Runner (gets modified by the dialog based on queries for the videoId)
            var initialRunner = YoutubeEntityMapper.CreateNew(this.configuration.defaultChannelRunner, null);

            // Model
            var model = new AddChannelDialogModel(initialRunner, "Add Youtube Channel");

            // Show Modal
            this.dialogService.ShowModalDialog(model);

            // -> Result
            if (model.getConfirm())
                return model;

            return null;
        }
        catch (Exception e)
        {
            throw new IllegalStateException("Unable to show modal dialog", e);
        }
    }
}
