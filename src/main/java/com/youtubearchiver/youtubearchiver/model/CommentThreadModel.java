package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.database.model.CommentView;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;

import java.util.HashMap;
import java.util.List;

public class CommentThreadModel<T extends YoutubeArchiverEntityBase> extends DisplayDataModelBase<T>
{
    public final HashMap<String, CommentModel> rootComments;
    public final HashMap<String, CommentModel> allComments;

    public CommentThreadModel()
    {
        super(null, null);

        this.rootComments = new HashMap<>();
        this.allComments = new HashMap<>();
    }

    /// Creates a comment model by linking together the Comment entities recursively
    /// @param comments Raw comment entities (parent entity should be loaded)
    public CommentThreadModel(T relatedEntity, String header, List<CommentView> comments)
    {
        super(relatedEntity, header);

        this.rootComments = new HashMap<>();
        this.allComments = new HashMap<>();

        RebuildComments(comments);
    }

    private void RebuildComments(List<CommentView> comments)
    {
        this.rootComments.clear();
        this.allComments.clear();

        // Initialize Hash Table
        for (CommentView comment : comments)
        {
            var commentModel = new CommentModel(comment);

            this.allComments.put(comment.GetId(), commentModel);

            if (comment.parentId == null)
                this.rootComments.put(comment.GetId(), commentModel);
        }

        // Complete Branches:  Some of the tree won't be filled out due to the
        //                     absence of parent nodes on the first pass. So,
        //                     we'll go through it one more time; and then validate
        //                     the tree afterwards. (it may be permitted to have
        //                     an incomplete tree depending on how the model is used)
        for (CommentView comment : comments)
        {
            // -> Children (if parent is present)
            if (comment.parentId != null)
            {
                var model = this.allComments.get(comment.GetId());
                var parent = this.allComments.get(comment.parentId);

                // Set Child / Set Parent
                parent.getChildren().add(model);
                model.setParent(parent);
            }
        }
    }
}
