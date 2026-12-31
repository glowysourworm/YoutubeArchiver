package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.ServiceRunnerChannel;
import YoutubeArchiverDatabase.exception.UnhandledTypeException;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlFormatter;
import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlType;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.AddChannelDialogModel;
import com.youtubearchiver.youtubearchiver.ui.YoutubeUrlTextField;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerChannelControl;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class AddChannelDialogController extends DialogControllerBase<AddChannelDialogModel>
{
    private final YoutubeArchiverEntityService youtubeArchiverEntityService;

    @FXML ServiceRunnerChannelControl serviceRunnerControl;
    @FXML YoutubeUrlTextField youtubeChannelUrl;
    @FXML Label resultMessage;

    AddChannelDialogModel model;

    ServiceRunnerChannel currentServiceRunner;
    ChannelView currentChannel;
    String validChannelName;

    @IocConstructor
    public AddChannelDialogController(YoutubeArchiverEntityService youtubeArchiverEntityService)
    {
        this.youtubeArchiverEntityService = youtubeArchiverEntityService;
        this.validChannelName = null;
    }

    @FXML
    public void initialize()
    {
        this.serviceRunnerControl.LoadFXML();

        this.youtubeChannelUrl.informationTooltip.set("Please copy and paste Youtube's channel URL into the text field above.");

        this.youtubeChannelUrl
            .urlDataProperty
            .addListener((observable, oldValue, newValue) ->
        {
             var message = "Please copy and paste Youtube's channel URL into the text field above.";

             // Valid Channel Name
             if (newValue != null)
             {
                 // RESULT!
                 this.validChannelName = newValue;

                 currentChannel = this.youtubeArchiverEntityService
                                      .GetEntityWhere(ChannelView.class,
                                                      SearchFilterModel.FromEquals(ChannelView.class, "name", newValue));

                 // Existing Video
                 if (currentChannel != null)
                 {
                     message = String.format("Youtube channel Id=(%1s) already exists in your data library.", currentChannel.id);

                     this.resultMessage.setText("Existing Channel");

                     currentServiceRunner = this.youtubeArchiverEntityService
                             .GetEntityWhere(ServiceRunnerChannel.class,
                                             SearchFilterModel.FromEquals(ServiceRunnerChannel.class, "channelId", newValue));

                     // Update
                     if (currentServiceRunner != null)
                     {
                         this.serviceRunnerControl.Update(currentServiceRunner);

                         message = String.format("Youtube channel Id=(%1s) already exists in your data library. The service runner has been created for this channel.",
                                                 currentChannel.id);
                     }
                 }
                 else
                 {
                     message = String.format("Youtube channel Id=(%1s) will be added to your data library.", newValue);
                 }
             }

             // Invalid Video ID
             else
             {
                 this.currentServiceRunner = null;
                 this.currentChannel = null;

                 this.resultMessage.setText("Channel URL Invalid");
             }

             this.youtubeChannelUrl.informationTooltip.set(message);
        });
    }

    @Override
    public void Initialize(AddChannelDialogModel dataModel)
    {
        super.Initialize(dataModel);

        this.model = (AddChannelDialogModel) dataModel;

        this.serviceRunnerControl.Initialize(this.model.getServiceRunner());
    }

    @Override
    public void ProcessResult(ButtonType buttonType)
    {
        switch (buttonType.getButtonData())
        {
            case OK_DONE:
            {
                if (this.currentServiceRunner != null)
                {
                    this.model.setChannelId(this.currentServiceRunner.channelId);
                    this.model.setServiceRunner(this.currentServiceRunner);
                }

                if (this.validChannelName != null)
                {
                    this.model.setExisting(this.currentChannel != null);
                    this.model.setChannelName(this.currentChannel != null ? this.currentChannel.name : this.validChannelName);
                    this.model.setUrlType(this.validChannelName != null ? YoutubeUrlType.ChannelName : null);
                    this.model.setChannelUrl(this.validChannelName != null ? YoutubeUrlFormatter.GetYoutubeChannelUrl_Name(this.currentChannel.name) : null);
                }
            }
            break;
            case CANCEL_CLOSE:
                break;
            default:
                throw new UnhandledTypeException("Unhandled button type: " + buttonType.getButtonData().name());
        }
    }
}
