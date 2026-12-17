package com.youtubearchiver.youtubearchiver.dialog.service;

import com.youtubearchiver.youtubearchiver.ControllerFactory;
import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.dialog.controller.DialogControllerBase;
import com.youtubearchiver.youtubearchiver.dialog.model.DialogModelBase;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class DialogService
{
    private final ControllerFactory controllerFactory;
    private final Stage primaryStage;
    private Stage dialogStage;

    private boolean showingDialogAsync;

    public DialogService(ControllerFactory controllerFactory, Stage primaryStage)
    {
        this.controllerFactory = controllerFactory;
        this.primaryStage = primaryStage;
        this.dialogStage = null;
        this.showingDialogAsync = false;
    }

    public <T extends DialogModelBase> DialogControllerBase<T> ShowDialog(T model) throws Exception
    {
        try
        {
            // Checks Dialog State
            var controller = CreateDialog(model, true);

            this.dialogStage.show();
            this.showingDialogAsync = true;

            // Controller will give access to data model
            return (DialogControllerBase<T>)controller;
        }
        catch (Exception e)
        {
            throw new IllegalStateException(e);
        }
    }
    public void ShowAlert(String message)
    {
        if (IsShowingDialogAsync())
            throw new IllegalStateException("Currently showing dialog. Please close the dialog before showing a new dialog.");

        var alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);

        alert.showAndWait();
    }
    public boolean IsShowingDialogAsync()
    {
        return this.showingDialogAsync;
    }
    public void CloseDialog()
    {
        if (this.dialogStage == null || !this.showingDialogAsync)
            throw new IllegalStateException("Not currently showing dialog. Another dialog must not have been closed properly.");

        this.dialogStage.close();
        this.dialogStage = null;
        this.showingDialogAsync = false;
    }

    public <T extends DialogModelBase> DialogControllerBase<T> ShowModalDialog(T model) throws Exception
    {
        // Checks Dialog State
        var controller = CreateDialog(model, false);

        this.dialogStage.showAndWait();
        this.dialogStage = null;

        // Controller will give access to data model
        return (DialogControllerBase<T>)controller;
    }

    private <T extends DialogModelBase> DialogControllerBase<T> CreateDialog(T model, boolean hideButtons) throws Exception
    {
        if (this.showingDialogAsync || this.dialogStage != null)
            throw new IllegalStateException("Currently showing another dialog window. Please close the current before opening another dialog.");

        // Procedure:  This is simulating an inheritance pattern for the View/Model/Controller dialog
        //             service.
        //
        //             We have to "trick" the FXMLLoader in order to do this by removing the
        //             fx:controller from the base view (see FXML file); setting the controller
        //             manually from the child class' controller; and then calling load().
        //
        // 1) Create FXMLLoader instances for each view (Parent -> Child) (They must be separate)
        // 2) Set the Child's controller factory (this will be the source of our dialog controller)
        // 3) Child -> FX Initialize
        // 3) Set the Parent's controller after from the now created Child controller
        // 4) Parent -> FX Initialize
        // 5) Set Controller's model, and (child) view (from the child loader), and call InitializeDialog()
        // 6) Add Event listeners to dialog buttons*
        // 7) Finally, set the Stage and show the dialog window as normal
        //
        //
        // NOTE*  The "base" DialogControllerBase doesn't actually operate on the FXML. This is a
        //        serious drawback.. But, this pseudo-pattern can be handled if we wire up the
        //        dialog event buttons here in this method.
        //

        var loader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.DialogViewBase));
        var loaderChild = new FXMLLoader(MainApplication.class.getResource(model.getViewName()));

        // Dialog Controller:  Must use child controller to get inheritance
        //                     along with the view "inheritance" pattern!
        //
        loaderChild.setControllerFactory(type ->
                                         {
                                             try
                                             {
                                                 return this.controllerFactory.CreateController(type);
                                             }
                                             catch (Exception e)
                                             {
                                                 throw new RuntimeException(e);
                                             }
                                         });


        var childRoot = (Parent)loaderChild.load();
        var controller = (DialogControllerBase<T>)loaderChild.getController();

        // -> Set Controller (we must override the Parent's controller) (INHERITANCE!)
        loader.setController(controller);

        // FX initialize() (the absence of the fx:controller attribute will make sure we use the one we just set)
        //
        var root = (Parent)loader.load();

        // -> Controller:  Initialization (extra step after FXML initialize)
        //                 SetDialogView (embed the child view into the parent view)
        //
        controller.SetModel(model);
        controller.SetDialogView(childRoot);
        controller.InitializeDialog();

        // Finally, show window
        this.dialogStage = new Stage();
        this.dialogStage.setTitle(model.getTitle());
        this.dialogStage.setScene(new Scene(root));
        this.dialogStage.setResizable(false);

        // Confirm / Cancel
        var okButton = root.lookup("#OkButton");
        var cancelButton=  root.lookup("#CancelButton");

        // Regular Use
        if (!hideButtons)
        {
            okButton.addEventHandler(ActionEvent.ACTION,  event ->
            {
                model.setConfirm(true);
                controller.ProcessResult(ButtonType.OK);
                dialogStage.close();
            });
            cancelButton.addEventHandler(ActionEvent.ACTION,  event ->
            {
                model.setCancel(true);
                controller.ProcessResult(ButtonType.CANCEL);
                dialogStage.close();
            });
        }

        // Loading
        else
        {
            okButton.setVisible(false);
            cancelButton.setVisible(false);

            // Prevents the stage from closing
            this.dialogStage.setOnCloseRequest(Event::consume);
        }

        // Block interaction with other windows in the app
        this.dialogStage.initModality(Modality.APPLICATION_MODAL);
        this.dialogStage.initOwner(this.primaryStage);

        // Controller will give access to data model
        return (DialogControllerBase<T>)controller;
    }
}
