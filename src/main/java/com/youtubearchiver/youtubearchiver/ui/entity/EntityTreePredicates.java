package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterTerm;

import java.util.Arrays;

public class EntityTreePredicates
{
    public static <T extends YoutubeArchiverViewBase> SearchFilterModel From(EntityTreeType treeType)
    {
        switch (treeType)
        {
            case Root: return SearchFilterModel.Default();
            case Channels: return  SearchFilterModel.Default();
            case MyChannels: return  SearchFilterModel.FromEquals("owned", true);
            case SubscribedChannels: return  SearchFilterModel.FromEquals("subscribed", true);
            case Videos: return  SearchFilterModel.Default();
            case MyVideos: return  SearchFilterModel.FromEquals("owned", true);
            case SubscribedVideos: return  SearchFilterModel.FromEquals("subscribed", true);
            case Users: return  SearchFilterModel.Default();
            case MyUsers: return  SearchFilterModel.FromEquals("owned", true);
            case LiveChats: return  SearchFilterModel.Default();
            case Comments: return  SearchFilterModel.Default();
            default:
                throw new IllegalArgumentException("Invalid tree type: " +  treeType);
        }
    }
    public static <T extends YoutubeArchiverViewBase> SearchFilterModel From(EntityTreeType treeType, SearchFilterTerm...extraTerms)
    {
        var result = From(treeType);

        result.searchTerms.addAll(Arrays.stream(extraTerms).toList());

        return result;
    }
}
