package com.youtubearchiver.youtubearchiver.dialog.controller;

import YoutubeArchiverDatabase.database.model.ServiceRunnerVideo;
import YoutubeArchiverDatabase.database.model.VideoView;
import YoutubeArchiverDatabase.exception.UnhandledTypeException;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.service.YoutubeArchiverEntityService;
import com.youtubearchiver.youtubearchiver.controller.IocConstructor;
import com.youtubearchiver.youtubearchiver.dialog.model.AddVideoDialogModel;
import com.youtubearchiver.youtubearchiver.ui.YoutubeUrlTextField;
import com.youtubearchiver.youtubearchiver.ui.customControl.ServiceRunnerVideoControl;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class AddVideoDialogController extends DialogControllerBase<AddVideoDialogModel>
{
    private final YoutubeArchiverEntityService youtubeArchiverEntityService;

    @FXML ServiceRunnerVideoControl serviceRunnerControl;
    @FXML YoutubeUrlTextField youtubeVideoUrl;
    @FXML Label resultMessage;

    AddVideoDialogModel model;

    ServiceRunnerVideo currentServiceRunner;
    VideoView currentVideo;

    @IocConstructor
    public AddVideoDialogController(YoutubeArchiverEntityService youtubeArchiverEntityService)
    {
        this.youtubeArchiverEntityService = youtubeArchiverEntityService;
    }

    @FXML
    public void initialize()
    {
        this.serviceRunnerControl.LoadFXML();

        this.youtubeVideoUrl.informationTooltip.set("Please copy and paste Youtube's video URL into the text field above.");

        this.youtubeVideoUrl
            .urlDataProperty
            .addListener((observable, oldValue, newValue) ->
        {
            var message = "Please copy and paste Youtube's video URL into the text field above.";

             // Valid Video ID
             if (newValue != null)
             {
                 currentVideo = this.youtubeArchiverEntityService.GetEntity(VideoView.class, newValue);

                 // Existing Video
                 if (currentVideo != null)
                 {
                     message = String.format("Youtube video Id=(%1s) already exists in your data library.", currentVideo.id);

                     this.resultMessage.setText("Existing Video");

                     currentServiceRunner = this.youtubeArchiverEntityService
                             .GetEntityWhere(ServiceRunnerVideo.class,
                                             SearchFilterModel.FromEquals(ServiceRunnerVideo.class,"videoId",newValue));

                     // Update
                     if (currentServiceRunner != null)
                     {
                         this.serviceRunnerControl.Update(currentServiceRunner);

                         message = String.format("Youtube video Id=(%1s) already exists in your data library. The service runner has been created for this video.",
                                                 currentVideo.id);
                     }
                 }
                 else
                 {
                     message = String.format("Youtube video Id=(%1s) will be added to your data library.", newValue);

                     this.resultMessage.setText("Video URL Valid!");
                 }
             }

             // Invalid Video ID
             else
             {
                 this.currentServiceRunner = null;
                 this.currentVideo = null;

                 this.resultMessage.setText("Video URL Invalid");
             }

             this.youtubeVideoUrl.informationTooltip.set(message);
        });
    }

    @Override
    public void Initialize(AddVideoDialogModel dataModel)
    {
        super.Initialize(dataModel);

        this.model = (AddVideoDialogModel) dataModel;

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
                    this.model.setVideoId(this.currentServiceRunner.videoId);
                    this.model.setServiceRunner(this.currentServiceRunner);
                    this.model.setExisting(this.currentVideo != null);
                }
                else
                {
                    this.model.setVideoId(this.youtubeVideoUrl.urlDataProperty.getValue());
                    this.model.getServiceRunner().videoId = this.youtubeVideoUrl.urlDataProperty.getValue();
                    this.model.setExisting(false);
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
