package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterTerm;
import org.kordamp.ikonli.fontawesome.FontAwesome;

public class EntityTreeCellData
{
    public final String name;
    public final Class<? extends YoutubeArchiverViewBase> entityType;
    public final EntityTreeType treeType;
    public final FontAwesome openIcon;
    public final FontAwesome closedIcon;
    public final SearchFilterModel query;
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
                              EntityTreeType treeType,
                               SearchFilterModel query,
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
        this.treeType = treeType;
        this.query = query;
        this.unreadQuery = unreadQuery;
        this.importantQuery = importantQuery;
        this.suspiciousQuery = suspiciousQuery;
        this.maliciousQuery = maliciousQuery;
        this.countTotal = 0;
        this.countUnread = 0;
        this.sizeInBytes = 0;
    }

    public static <T extends YoutubeArchiverViewBase> EntityTreeCellData From(Class<T> entityType, EntityTreeType treeType)
    {
        var query = EntityTreePredicates.From(treeType);
        var unreadQuery = EntityTreePredicates.From(treeType, SearchFilterTerm.FromEquals("unread", true));
        var importantQuery = EntityTreePredicates.From(treeType, SearchFilterTerm.FromEquals("important", true));
        var suspiciousQuery = EntityTreePredicates.From(treeType, SearchFilterTerm.FromEquals("suspicious", true));
        var maliciousQuery = EntityTreePredicates.From(treeType, SearchFilterTerm.FromEquals("malicious", true));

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

            case MyChannels:
                name = "My Channels";
                openIcon = FontAwesome.TELEVISION;
                closedIcon = FontAwesome.TELEVISION;
                break;

            case SubscribedChannels:
                name = "Subscribed Channels";
                openIcon = FontAwesome.TELEVISION;
                closedIcon = FontAwesome.TELEVISION;
                break;

            case Videos:
                name = "Videos";
                openIcon = FontAwesome.MINUS_SQUARE_O;
                closedIcon = FontAwesome.PLUS_SQUARE_O;
                break;

            case MyVideos:
                name = "My Videos";
                openIcon = FontAwesome.YOUTUBE_PLAY;
                closedIcon = FontAwesome.YOUTUBE_PLAY;
                break;

            case SubscribedVideos:
                name = "Subscribed Videos";
                openIcon = FontAwesome.YOUTUBE_PLAY;
                closedIcon = FontAwesome.YOUTUBE_PLAY;
                break;

            case Users:
                name = "Users";
                openIcon = FontAwesome.MINUS_SQUARE_O;
                closedIcon = FontAwesome.PLUS_SQUARE_O;
                break;

            case MyUsers:
                name = "My Users";
                openIcon = FontAwesome.USER;
                closedIcon = FontAwesome.USER_O;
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
                                        unreadQuery,
                                        importantQuery,
                                        suspiciousQuery,
                                        maliciousQuery,
                                        openIcon,
                                        closedIcon);
    }
}
