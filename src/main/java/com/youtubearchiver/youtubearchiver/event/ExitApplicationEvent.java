package com.youtubearchiver.youtubearchiver.event;

import YoutubeArchiverDatabase.Event.RegisterableEvent;

/// Requests that the application be shut down. This will send a message to
/// the Main Application to begin the shutdown sequence:
///
/// Shutdown Sequence:  Confirmation Dialog; Layout Save(s); Configuration Save;
///                     Controller Shutdown / Dispose (may involve database interaction);
///                     Application Exit
public class ExitApplicationEvent extends RegisterableEvent<Boolean>
{
}
