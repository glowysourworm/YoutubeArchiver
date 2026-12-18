package com.youtubearchiver.youtubearchiver.ui;

/// Represents entity types in the tree. Each type will be associated with a set of
/// actions that the user may perform to manage data.
public enum EntityTreeType
{
    /// All Entities:  Mark Read, Total Data Usage (disk space)
    Root,

    /// Channels:  Mark Read, Total Data Usage (disk space)
    Channels,

    /// My Channels:  Total Data Usage (disk space)
    MyChannels,

    /// Subscribed Channels:  Mark Read, Total Data Usage (disk space)
    SubscribedChannels,

    /// Channel Groups:  Mark Read, Total Data Usage (disk space)
    ChannelGroups,

    /// Videos: Mark Read, Total Data Usage (disk space)
    Videos,

    /// My Videos: Total Data Usage (disk space)
    MyVideos,

    /// Subscribed Videos: Mark Read, Total Data Usage (disk space)
    SubscribedVideos,

    /// Users: Total Data Usage (disk space)
    Users,

    /// My Users: Total Data Usage (disk space)
    MyUsers,

    /// User Groups: Total Data Usage (disk space)
    UserGroups,

    /// Live Chats: Mark As Read, Total Data Usage (disk space)
    LiveChats,

    /// Comments: Mark As Read, Total Data Usage (disk space)
    Comments,

    /// Comments History: Mark As Read, Total Data Usage (disk space)
    CommentsHistory,

    /// Comments Local: Mark As Read, Total Data Usage (disk space)
    CommentsLocal
}
