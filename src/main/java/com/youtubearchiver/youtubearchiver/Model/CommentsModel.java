package com.youtubearchiver.youtubearchiver.Model;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import YoutubeArchiverDatabase.Model.YoutubeComment;
import com.youtubearchiver.youtubearchiver.DataModel.Comment;
import javafx.scene.Parent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CommentsModel<T extends YoutubeArchiverTrackedEntity> extends DisplayDataModelBase
{
    public final HashMap<String, Comment> rootComments;
    public final HashMap<String, Comment> allComments;

    public CommentsModel()
    {
        super(null, null, null);

        this.rootComments = new HashMap<>();
        this.allComments = new HashMap<>();
    }

    /// Creates a comment model by linking together the YoutubeComment entities recursively
    /// @param comments Raw comment entities (parent entity should be loaded)
    public CommentsModel(Parent view, T relatedEntity, String header, List<YoutubeComment> comments)
    {
        super(view, relatedEntity, header);

        this.rootComments = new HashMap<>();
        this.allComments = new HashMap<>();

        RebuildComments(comments);
    }

    private void RebuildComments(List<YoutubeComment> comments)
    {
        this.rootComments.clear();
        this.allComments.clear();

        // Any Node:  Node -> Immediate Children
        var allNodes = new HashMap<String, YoutubeComment>();
        var childNodes = new HashMap<String, List<YoutubeComment>>();

        // Initialize Hash Table
        for (YoutubeComment comment : comments)
        {
            allNodes.put(comment.getId(), comment);
            childNodes.put(comment.getId(), new  ArrayList<>());

            // -> Children (if parent is present)
            if (comment.getParent() != null &&
                allNodes.containsKey(comment.getParent().getId()))
            {
                var children = childNodes.get(comment.getParent().getId());

                // -> Add (child node)
                children.add(comment);
            }
        }

        // Complete Branches:  Some of the tree won't be filled out due to the
        //                     absence of parent nodes on the first pass. So,
        //                     we'll go through it one more time; and then validate
        //                     the tree afterwards. (it may be permitted to have
        //                     an incomplete tree depending on how the model is used)
        for (YoutubeComment comment : comments)
        {
            // -> Children (if parent is present)
            if (comment.getParent() != null)
            {
                if (!childNodes.containsKey(comment.getParent().getId()))
                    throw new IllegalStateException("Comment collection has a missing parent node");

                var children = childNodes.get(comment.getParent().getId());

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
            var parent = comment.getParent() != null ? new Comment(comment.getParent()) : null;

            // Parent:  Set just the parent because the child nodes will
            //          linked via the parent
            //
            var result = new Comment(comment);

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
                                     .map(item -> this.allComments.get(item.getId()))
                                     .toList();

            // -> Children
            comment.setChildren(children);
        }
    }
}
