package com.youtubearchiver.youtubearchiver.controller;

import com.youtubearchiver.youtubearchiver.model.DisplayDataModelBase;
import org.snapfx.SnapFX;

public interface IYoutubeArchiverController<T>
{
    /// Sets data model into controller; and applies any code that is required for the
    /// controller to initialize (prior to the FXML initialize call)
    /// @param model The data model for the controller
    void Initialize(DisplayDataModelBase<T> model);

    /// Allows controllers to provide a setup for SnapFX (this will need some framework .. like ..
    /// perform a clean layout for SnapFX for your controller)
    /// @param snapFX Primary application SnapFX instance
    void InitializeSnapFX(final SnapFX snapFX);

    /// Allows controller to unhook any listeners and dispose of other data hooks
    void Dispose();
}
