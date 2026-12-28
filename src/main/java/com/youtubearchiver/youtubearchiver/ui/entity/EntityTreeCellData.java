package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.DatabaseModel.EntityGroup;
import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityGroupTypes;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import YoutubeArchiverDatabase.Utility.ApplicationHelpers;
import YoutubeArchiverDatabase.Utility.ApplicationLog;
import org.kordamp.ikonli.fontawesome.FontAwesome;

public class EntityTreeCellData
{
    public final String name;
    public final Class<? extends YoutubeArchiverViewBase> entityType;
    public final EntityGroupTypes groupType;
    public final FontAwesome openIcon;
    public final FontAwesome closedIcon;
    public final SearchFilterModel query;
    public final SearchFilterModel filterQuery;
    public final SearchFilterModel unreadQuery;
    public final SearchFilterModel importantQuery;
    public final SearchFilterModel suspiciousQuery;
    public final SearchFilterModel maliciousQuery;
    public long countTotal;
    public long countUnread;
    public long countImportant;
    public long countSuspicious;
    public long countMalicious;
    public double sizeInBytes;


    private EntityTreeCellData(String name,
                               Class<? extends YoutubeArchiverViewBase> entityType,
                               EntityGroupTypes groupType,
                               SearchFilterModel query,
                               SearchFilterModel filterQuery,
                               SearchFilterModel unreadQuery,
                               SearchFilterModel importantQuery,
                               SearchFilterModel suspiciousQuery,
                               SearchFilterModel maliciousQuery,
                               FontAwesome openIcon,
                               FontAwesome closedIcon)
    {
        this.name = name;
        this.entityType = entityType;
        this.openIcon = openIcon;
        this.closedIcon = closedIcon;
        this.groupType = groupType;
        this.query = query;
        this.filterQuery = filterQuery;
        this.unreadQuery = unreadQuery;
        this.importantQuery = importantQuery;
        this.suspiciousQuery = suspiciousQuery;
        this.maliciousQuery = maliciousQuery;
        this.countTotal = 0;
        this.countUnread = 0;
        this.sizeInBytes = 0;
    }

    public static <T extends YoutubeArchiverViewBase> EntityTreeCellData From(Class<T> entityType,
                                                                              EntityGroupTypes groupType,
                                                                              EntityGroup group)
    {
        // Default
        var defaultData = From(entityType, groupType);

        try
        {
            var searchFilter = ApplicationHelpers.CreateMapper(false)
                                             .readValue(group.searchJson, SearchFilterModel.class);

            if (searchFilter == null)
                searchFilter = SearchFilterModel.Default(entityType);

            return new EntityTreeCellData(group.name,
                                          entityType,
                                          groupType,
                                          defaultData.query,
                                          searchFilter,
                                          searchFilter.Chain(defaultData.unreadQuery),
                                          searchFilter.Chain(defaultData.importantQuery),
                                          searchFilter.Chain(defaultData.suspiciousQuery),
                                          searchFilter.Chain(defaultData.maliciousQuery),
                                          defaultData.openIcon,
                                          defaultData.closedIcon);
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error parsing entity group search filter: " + e.getMessage(), e).Publish();
            return defaultData;
        }
    }
    public static <T extends YoutubeArchiverViewBase> EntityTreeCellData From(Class<T> entityType, EntityGroupTypes treeType)
    {
        var query = SearchFilterModel.Default(entityType);
        var unreadQuery = SearchFilterModel.FromEquals(entityType, "unread", true);
        var importantQuery = SearchFilterModel.FromEquals(entityType, "important", true);
        var suspiciousQuery = SearchFilterModel.FromEquals(entityType, "suspicious", true);
        var maliciousQuery = SearchFilterModel.FromEquals(entityType, "malicious", true);

        String name = "";
        FontAwesome openIcon = FontAwesome.DATABASE;
        FontAwesome closedIcon = FontAwesome.DATABASE;

        switch (treeType)
        {
            case Root:
                name = "Youtube Archiver";
                openIcon = FontAwesome.DATABASE;
                closedIcon = FontAwesome.DATABASE;
                break;

            case Channels:
                name = "Channels";
                openIcon = FontAwesome.MINUS_SQUARE_O;
                closedIcon = FontAwesome.PLUS_SQUARE_O;
                break;

            case Videos:
                name = "Videos";
                openIcon = FontAwesome.MINUS_SQUARE_O;
                closedIcon = FontAwesome.PLUS_SQUARE_O;
                break;

            case Users:
                name = "Users";
                openIcon = FontAwesome.MINUS_SQUARE_O;
                closedIcon = FontAwesome.PLUS_SQUARE_O;
                break;

            case LiveChats:
                name = "Live Chats";
                openIcon = FontAwesome.COMMENTS;
                closedIcon = FontAwesome.COMMENTS_O;
                break;

            case Comments:
                name = "Comments";
                openIcon = FontAwesome.COMMENT;
                closedIcon = FontAwesome.COMMENT_O;
                break;

            default:
                throw new IllegalArgumentException("Unhandled Entity Tree Type: " + treeType);
        }

        return new EntityTreeCellData(name,
                                        entityType,
                                        treeType,
                                        query,
                                        null,
                                        unreadQuery,
                                        importantQuery,
                                        suspiciousQuery,
                                        maliciousQuery,
                                        openIcon,
                                        closedIcon);
    }
}
