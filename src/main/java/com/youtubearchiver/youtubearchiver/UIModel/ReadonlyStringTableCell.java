package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.geometry.Pos;
import javafx.scene.control.TableCell;

public class ReadonlyStringTableCell extends TableCell<YoutubeArchiverTrackedEntity, String>
{
    public ReadonlyStringTableCell()
    {
        // Alignment of cell contents (CSS property)
        setAlignment(Pos.CENTER_LEFT);
    }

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
