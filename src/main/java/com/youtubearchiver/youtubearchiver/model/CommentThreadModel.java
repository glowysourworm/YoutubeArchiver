package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.DatabaseModel.CommentView;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverEntityBase;
import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;

import java.util.ArrayList;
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

        // Any Node:  Node -> Immediate Children
        var allNodes = new HashMap<String, CommentView>();
        var childNodes = new HashMap<String, List<CommentView>>();

        // Initialize Hash Table
        for (CommentView comment : comments)
        {
            allNodes.put(comment.GetId(), comment);
            childNodes.put(comment.GetId(), new  ArrayList<>());

            // -> Children (if parent is present)
            if (comment.getParentId() != null &&
                allNodes.containsKey(comment.getParentId()))
            {
                var children = childNodes.get(comment.getParentId());

                // -> Add (child node)
                children.add(comment);
            }
        }

        // Complete Branches:  Some of the tree won't be filled out due to the
        //                     absence of parent nodes on the first pass. So,
        //                     we'll go through it one more time; and then validate
        //                     the tree afterwards. (it may be permitted to have
        //                     an incomplete tree depending on how the model is used)
        for (CommentView comment : comments)
        {
            // -> Children (if parent is present)
            if (comment.getParentId() != null)
            {
                if (!childNodes.containsKey(comment.getParentId()))
                    throw new IllegalStateException("Comment collection has a missing parent node");

                var children = childNodes.get(comment.getParentId());

                // -> Add (child node)
                if (!children.contains(comment))
                    children.add(comment);
            }
        }

        // Populate Local Data:
        //
        // 1) Initialize Nodes
        // 2) Link Nodes
        //
        for (String commentId : allNodes.keySet())
        {
            var comment = allNodes.get(commentId);
            var parent = comment.getParentId() != null ? new CommentModel(comment) : null;

            // Parent:  Set just the parent because the child nodes will
            //          linked via the parent
            //
            var result = new CommentModel(comment);

            // -> Parent
            result.setParent(parent);

            // Final Collections
            this.allComments.put(result.id.get(), result);

            // Root Nodes
            if (parent == null)
                this.rootComments.put(result.id.get(), result);
        }

        // Link Nodes
        for (String commentId : this.allComments.keySet())
        {
            // Map child nodes from already existing result nodes
            var comment = this.allComments.get(commentId);
            var children = childNodes.get(commentId)
                                     .stream()
                                     .map(item -> this.allComments.get(item.GetId()))
                                     .toList();

            // -> Children
            comment.setChildren(children);
        }
    }
}
