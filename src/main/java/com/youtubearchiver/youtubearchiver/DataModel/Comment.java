package com.youtubearchiver.youtubearchiver.DataModel;

import YoutubeArchiverDatabase.Model.LocalComment;
import YoutubeArchiverDatabase.Model.YoutubeComment;
import javafx.beans.property.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/// Represents the data for an (recursive) comment (thread)
public class Comment
{
    private Comment parent;
    private List<Comment> children;

    // Data (modifiable)
    public final ReadOnlyStringProperty id;
    public final SimpleStringProperty text;
    public final ReadOnlyObjectProperty<Instant> dateCreated;
    public final SimpleObjectProperty<Instant> dateModified;
    public final ReadOnlyObjectProperty<Instant> dateDeletedOnline;
    public final ReadOnlyBooleanProperty deleted;
    public final ReadOnlyBooleanProperty deletedOnline;
    public final SimpleBooleanProperty isSuspicious;
    public final SimpleBooleanProperty isMalicious;
    public final ReadOnlyBooleanProperty isApiCreated;
    public final ReadOnlyBooleanProperty isLocal;

    // Field(s) have been modified
    public final SimpleBooleanProperty isDirty;

    public Comment(LocalComment data)
    {
        this.parent = null;
        this.children = new ArrayList<>();

        this.id = new ReadOnlyStringWrapper(data.getId());
        this.text = new SimpleStringProperty(data.getText());

        this.dateCreated = new ReadOnlyObjectWrapper<Instant>(data.getDateCreated());
        this.dateModified = new SimpleObjectProperty<Instant>(data.getDateModified());
        this.dateDeletedOnline = new ReadOnlyObjectWrapper<Instant>(null);
        this.deleted = new  ReadOnlyBooleanWrapper(data.getDeleted());
        this.deletedOnline = new  ReadOnlyBooleanWrapper(data.getDeletedOnline());
        this.isSuspicious = new  SimpleBooleanProperty(data.getSuspicious());
        this.isMalicious = new  SimpleBooleanProperty(data.getMalicious());
        this.isApiCreated = new  ReadOnlyBooleanWrapper(false);
        this.isLocal = new  ReadOnlyBooleanWrapper(true);

        this.isDirty = new  SimpleBooleanProperty(false);
    }

    public Comment(YoutubeComment data)
    {
        this.parent = null;
        this.children = new ArrayList<>();

        this.id = new ReadOnlyStringWrapper(data.getId());
        this.text = new SimpleStringProperty(data.getText());

        this.dateCreated = new ReadOnlyObjectWrapper<Instant>(data.getDateCreated());
        this.dateModified = new SimpleObjectProperty<Instant>(data.getDateModified());
        this.dateDeletedOnline = new ReadOnlyObjectWrapper<Instant>(data.getDateDeletedOnline());
        this.deleted = new  ReadOnlyBooleanWrapper(data.getDeleted());
        this.deletedOnline = new  ReadOnlyBooleanWrapper(data.getDeletedOnline());
        this.isSuspicious = new  SimpleBooleanProperty(false);
        this.isMalicious = new  SimpleBooleanProperty(false);
        this.isApiCreated = new  ReadOnlyBooleanWrapper(data.getApiCreated());
        this.isLocal = new  ReadOnlyBooleanWrapper(false);

        this.isDirty = new  SimpleBooleanProperty(false);
    }

    public Comment getParent()
    {
        return this.parent;
    }
    public List<Comment> getChildren()
    {
        return this.children;
    }
    public void setParent(Comment parent)
    {
        this.parent = parent;
    }
    public void setChildren(List<Comment> children)
    {
        this.children = children;
    }
}
