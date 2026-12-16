package com.youtubearchiver.youtubearchiver.controller;

import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;

public interface IYoutubeArchiverController<T>
{
    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    /// @param model The data model for the controller
    void Initialize(DisplayDataModelBase<T> model);

    /// Allows controller to unhook any listeners and dispose of other data hooks
    void Dispose();
}
