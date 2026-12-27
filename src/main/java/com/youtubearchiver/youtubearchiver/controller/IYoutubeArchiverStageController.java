package com.youtubearchiver.youtubearchiver.controller;

import com.youtubearchiver.youtubearchiver.event.eventModel.YoutubeArchiverServiceEvent;
import org.snapfx.SnapFX;

/// Interface for a controller that is the root of a separate window.
public interface IYoutubeArchiverStageController
{
    /// Method to allow customization of the stage menu given the style setting of
    /// StageStyle.EXTENDED. The controller is responsible for adding the user menu
    /// to the HeaderBar before the layout provider completes the creation of the new
    /// Stage.
    void InitializeStageMenu(String title, double headerBarHeight);

    /// Allows controllers to provide a setup for SnapFX. This will be inside of a new window so the
    /// controller must provide a layout for the window.
    /// @param snapFX Primary application SnapFX instance
    void InitializeSnapFX(final SnapFX snapFX);

    /// Event that occurs when the stage resizes. This allows user code to adjust docking nodes
    /// @param snapFX Stage's SnapFX instance
    void StageResizeSnapFX(final SnapFX snapFX);

    /// Disables the UI from making any requests to the database
    void EndUpdate(YoutubeArchiverServiceEvent event);

    /// Re-Enables the UI for making requests to the database
    void BeginUpdate(YoutubeArchiverServiceEvent event);
}
