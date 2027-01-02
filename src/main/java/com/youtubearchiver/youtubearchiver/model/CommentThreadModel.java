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
        var allCommentViews = new HashMap<String, CommentView>();

        this.rootComments.clear();
        this.allComments.clear();

        // Initialize Hash Table
        for (CommentView comment : comments)
        {
            var commentModel = new CommentModel(comment);

            allCommentViews.put(comment.id,comment);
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
            if (comment.parentId != null)
            {
                // Recurse Upwards
                LinkCommentsRecurse(comment, allCommentViews);
            }
        }
    }

    private void LinkCommentsRecurse(CommentView commentView, HashMap<String, CommentView> allCommentViews)
    {
        CommentModel parentComment = commentView.parentId != null ? this.allComments.get(commentView.parentId) : null;

        if (parentComment != null)
        {
            var comment = this.allComments.get(commentView.id);

            // Recurse (already visited)
            if (comment.getParent() != null)
            {
                // Recurse
                LinkCommentsRecurse(allCommentViews.get(commentView.parentId),  allCommentViews);
                return;
            }

            // -> Parent
            comment.setParent(parentComment);

            // -> Children
            parentComment.getChildren().add(comment);

            // Recurse
            LinkCommentsRecurse(allCommentViews.get(commentView.parentId),  allCommentViews);
        }
    }
}
