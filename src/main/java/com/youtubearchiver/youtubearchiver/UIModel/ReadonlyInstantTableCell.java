package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.geometry.Pos;
import javafx.scene.control.TableCell;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ReadonlyInstantTableCell extends TableCell<YoutubeArchiverTrackedEntity, Instant>
{
    public ReadonlyInstantTableCell()
    {
        // Alignment of cell contents (CSS property)
        setAlignment(Pos.CENTER_LEFT);
    }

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
            var localFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a z")
                                                  .withZone(ZoneId.systemDefault());
            var localString = localFormatter.format(item);

            setText(localString);
        }
    }
}
