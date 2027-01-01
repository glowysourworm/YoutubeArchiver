package com.youtubearchiver.youtubearchiver.dataModel;

import YoutubeArchiverDatabase.database.model.CommentView;
import javafx.beans.property.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/// Represents the data for an (recursive) comment (thread)
public class CommentModel
{
    private CommentModel parent;
    private List<CommentModel> children;

    // Data (modifiable)
    public final String id;
    public final String userName;
    public final String userIconURL;
    public final String text;
    public final boolean isFavorited;
    public final boolean isPinned;
    public final int likeCount;
    public final boolean important;
    public final boolean unread;
    public final boolean suspicious;
    public final boolean malicious;
    public final Instant dateCreated;
    public final Instant dateModified;
    public final Instant dateDeleted;
    public final Instant dateDeletedOnline;
    public final String note;

    public CommentModel(CommentView data)
    {
        this.parent = null;
        this.children = new ArrayList<>();

        this.id = data.id;
        this.userName = data.userName;
        this.userIconURL = data.userIconURL;
        this.text = data.text;
        this.isFavorited = data.isFavorited;
        this.isPinned = data.isPinned;
        this.likeCount = data.likeCount;
        this.important = data.important;
        this.unread = data.unread;
        this.suspicious = data.suspicious;
        this.malicious = data.malicious;
        this.dateCreated = data.dateCreated;
        this.dateModified = data.dateModified;
        this.dateDeleted = data.dateDeleted;
        this.dateDeletedOnline = data.dateDeletedOnline;
        this.note = data.note;
    }

    public CommentModel getParent()
    {
        return this.parent;
    }
    public List<CommentModel> getChildren()
    {
        return this.children;
    }
    public void setParent(CommentModel parent)
    {
        this.parent = parent;
    }
    public void setChildren(List<CommentModel> children)
    {
        this.children = children;
    }
}
