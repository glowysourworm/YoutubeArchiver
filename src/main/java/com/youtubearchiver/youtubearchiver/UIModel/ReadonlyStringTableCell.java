package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.scene.control.TableCell;

public class ReadonlyStringTableCell extends TableCell<YoutubeArchiverTrackedEntity, String>
{
    @Override
    protected void updateItem(String item, boolean empty)
    {
        super.updateItem(item, empty);

        // Always reset text, graphic, and styles for empty cells
        if (empty || item == null || item.isBlank())
        {
            setText(null);
            setGraphic(null);
            setStyle("");
        }
        else
        {
            setText(item);
        }
    }
}
