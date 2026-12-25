package com.youtubearchiver.youtubearchiver.model;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.Service.ServiceModel.EntityPagedResult;

public class PagerModel
{
    public final int pageSize;
    private int pageNumber;
    private int pageTotal;
    private long searchResultTotal;
    private long entityTotal;

    public PagerModel(int pageSize)
    {
        this.pageSize = pageSize;
        this.pageNumber = 1;
        this.pageTotal = 0;
        this.searchResultTotal = 0;
        this.entityTotal = 0;
    }

    public <T extends YoutubeArchiverViewBase> void Update(EntityPagedResult<T> pageResult)
    {
        this.pageNumber = pageResult.pageIndex + 1;
        this.pageTotal = pageResult.totalSearchPageCount;
        this.searchResultTotal = pageResult.totalSearchEntityCount;
        this.entityTotal = pageResult.totalEntityCount;
    }

    public void Update(int pageNumber, int pageTotal, int searchResultTotal, int entityTotal)
    {
        this.pageNumber = pageNumber;
        this.pageTotal = pageTotal;
        this.searchResultTotal = searchResultTotal;
        this.entityTotal = entityTotal;
    }

    public void Reset()
    {
        this.pageNumber = 1;
        this.pageTotal = 0;
        this.searchResultTotal = 0;
        this.entityTotal = 0;
    }

    public int GetPageSize()
    {
        return this.pageSize;
    }

    public int GetPageNumber()
    {
        return this.pageNumber;
    }

    public long GetPageTotal()
    {
        return this.pageTotal;
    }

    public long GetSearchResultTotal()
    {
        return this.searchResultTotal;
    }

    public long GetEntityTotal()
    {
        return this.entityTotal;
    }

    public void SetPageNumber(int pageNumber)
    {
        this.pageNumber = Math.clamp(pageNumber, 1, this.pageTotal);
    }
}
