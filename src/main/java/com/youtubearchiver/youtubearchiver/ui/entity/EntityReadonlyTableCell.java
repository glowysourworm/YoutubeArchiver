package com.youtubearchiver.youtubearchiver.ui.entity;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.utility.DateTimeHelpers;
import YoutubeArchiverDatabase.utility.StringUtility;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableCell;

import java.time.Instant;
import java.time.LocalTime;

public class EntityReadonlyTableCell<T> extends TableCell<YoutubeArchiverViewBase, T>
{
    public EntityReadonlyTableCell()
    {
        // Alignment of cell contents (CSS property)
        setAlignment(Pos.CENTER_LEFT);
    }

    @Override
    protected void updateItem(T item, boolean empty)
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
            if (item.getClass() == Integer.class ||
                item.getClass() == Double.class ||
                item.getClass() == Long.class ||
                item.getClass() == String.class)
            {
                setText(StringUtility.Truncate(item.toString(), 100));
            }
            else if (item.getClass() == Instant.class)
            {
                setText(DateTimeHelpers.FormatDate((Instant) item));
            }
            else if (item.getClass() == LocalTime.class)
            {
                setText(DateTimeHelpers.FormatLocalTime((LocalTime)item));
            }
            else if (item.getClass() == Boolean.class)
            {
                var control = new CheckBox();
                var value = (item == null) ? false : ((Boolean) item);
                control.setSelected(value);
                control.setDisable(true);

                setText(null);
                setGraphic(control);
            }
            else
                throw new IllegalArgumentException("Unhandled table cell type: " + item.getClass());
        }
    }
}
