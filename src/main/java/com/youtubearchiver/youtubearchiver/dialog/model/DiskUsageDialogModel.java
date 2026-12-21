package com.youtubearchiver.youtubearchiver.dialog.model;

import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;

public class DiskUsageDialogModel extends DialogModelBase
{
    /// Creates a disk usage dialog model for the given tables...
    public DiskUsageDialogModel(String title, Double diskUsage, String...tables)
    {
        var message = String.format("Total Disk Usage:  %1s", diskUsage.toString());

        for (String table : tables)
        {
            message += "\n" + table;
        }

        super(ApplicationViewNames.DiskUsageDialogView, title, message);
    }
}
