package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.scene.control.TableCell;

import java.time.Instant;

public class ReadonlyInstantTableCell extends TableCell<YoutubeArchiverTrackedEntity, Instant>
{
    @Override
    protected void updateItem(Instant item, boolean empty)
    {
        super.updateItem(item, empty);

        // Always reset text, graphic, and styles for empty cells
        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
            setStyle("");
        }
        else
        {
            setText(item.toString());
        }
    }
}
