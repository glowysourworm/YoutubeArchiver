package com.youtubearchiver.youtubearchiver.ui.customControl;

/// Custom Control:  A custom "control" will handle its own FXML loading and releasing
/// independently of any other controller (patterns). The FXML should be loaded and
/// controls released using these method calls - so that other controllers or services
/// may call them to manage the application.
public interface ICustomControl<T>
{
    /// Loads and initializes the control's FXML. It is assumed that the control
    /// is self contained:  1) It provides its own controller (usually as itself);
    /// and 2) It can be instantiated and released without any other tending to its
    /// UI components.
    void LoadFXML();

    /// Provides an initialize function that passes the model to the control
    void Initialize(T model);

    /// Provides an update to the model - resetting the UI
    void Update(T model);

    /// Disposes of any referenced controls or components held by the control
    void Dispose();
}
