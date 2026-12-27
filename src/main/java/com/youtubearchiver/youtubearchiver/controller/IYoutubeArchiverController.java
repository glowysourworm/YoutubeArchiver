package com.youtubearchiver.youtubearchiver.controller;

import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;

public interface IYoutubeArchiverController
{
    /// Disables the UI from making any requests to the database
    void EndUpdate(YoutubeArchiverServiceEvent event);

    /// Re-Enables the UI for making requests to the database
    void BeginUpdate(YoutubeArchiverServiceEvent event);

    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    /// @param model The data model for the controller
    void Initialize(Object model);

    /// Function that is called by the <code>MainUIService</code> when there has
    /// been a change to the data that requires refreshing the controller.
    void ReInitializeData();

    /// Allows controller to unhook any listeners and dispose of other data hooks
    void Dispose();
}
