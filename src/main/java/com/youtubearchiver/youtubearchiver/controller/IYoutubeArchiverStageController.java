package com.youtubearchiver.youtubearchiver.controller;

import org.snapfx.SnapFX;

/// Interface for a controller that is the root of a separate window.
public interface IYoutubeArchiverStageController
{
    /// Allows controllers to provide a setup for SnapFX. This will be inside of a new window so the
    /// controller must provide a layout for the window.
    /// @param snapFX Primary application SnapFX instance
    void InitializeSnapFX(final SnapFX snapFX);
}
