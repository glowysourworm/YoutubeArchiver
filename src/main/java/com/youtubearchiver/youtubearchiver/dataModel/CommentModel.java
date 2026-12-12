package com.youtubearchiver.youtubearchiver.dataModel;

import YoutubeArchiverDatabase.DatabaseModel.*;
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
    public final ReadOnlyStringProperty id;
    public final SimpleStringProperty text;
    public final ReadOnlyObjectProperty<Instant> dateCreated;
    public final SimpleObjectProperty<Instant> dateModified;
    //public final ReadOnlyObjectProperty<Instant> dateDeletedOnline;
    //public final SimpleBooleanProperty isSuspicious;
    //public final SimpleBooleanProperty isMalicious;
    public final ReadOnlyBooleanProperty isApiCreated;
    public final ReadOnlyBooleanProperty isLocal;

    // Field(s) have been modified
    public final SimpleBooleanProperty isDirty;

    public CommentModel(LocalComment data, TrackedEntity trackedEntity)
    {
        this.parent = null;
        this.children = new ArrayList<>();

        this.id = new ReadOnlyStringWrapper(data.GetId());
        this.text = new SimpleStringProperty(data.getText());

        this.dateCreated = new ReadOnlyObjectWrapper<Instant>(trackedEntity.getDateCreated());
        this.dateModified = new SimpleObjectProperty<Instant>(trackedEntity.getDateModified());
        //this.dateDeletedOnline = new ReadOnlyObjectWrapper<Instant>(null);
        //this.isSuspicious = new  SimpleBooleanProperty(data.getTrackedentity().getsus);
        //this.isMalicious = new  SimpleBooleanProperty(data.getMalicious());
        this.isApiCreated = new  ReadOnlyBooleanWrapper(false);
        this.isLocal = new  ReadOnlyBooleanWrapper(true);

        this.isDirty = new  SimpleBooleanProperty(false);
    }

    public CommentModel(CommentView data)
    {
        this.parent = null;
        this.children = new ArrayList<>();

        this.id = new ReadOnlyStringWrapper(data.GetId());
        this.text = new SimpleStringProperty(data.getText());

        this.dateCreated = new ReadOnlyObjectWrapper<Instant>(data.getDateCreated());
        this.dateModified = new SimpleObjectProperty<Instant>(data.getDateModified());
        //this.dateDeletedOnline = new ReadOnlyObjectWrapper<Instant>(data.getDateDeletedOnline());
        //this.isSuspicious = new  SimpleBooleanProperty(false);
        //this.isMalicious = new  SimpleBooleanProperty(false);
        this.isApiCreated = new  ReadOnlyBooleanWrapper(data.getApiCreated());
        this.isLocal = new  ReadOnlyBooleanWrapper(false);

        this.isDirty = new  SimpleBooleanProperty(false);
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
