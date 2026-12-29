package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.database.annotation.BooleanCssStyle;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import javafx.scene.control.TableRow;

public class StyledTableRow extends TableRow<YoutubeArchiverViewBase>
{
    public StyledTableRow()
    {

    }

    @Override
    public void updateItem(YoutubeArchiverViewBase item, boolean empty)
    {
        super.updateItem(item, empty);

        if (item != null)
        {
            SetStyles(item);
        }
    }

    private void SetStyles(YoutubeArchiverViewBase item)
    {
        // There should only be available style classes for Boolean fields
        //
        for (var field : item.getClass().getDeclaredFields())
        {
            var annotation = field.getAnnotation(BooleanCssStyle.class);

            if (annotation != null && annotation.rowStyle() != null && !annotation.rowStyle().isBlank())
            {
                if (!getStyleClass().contains(annotation.rowStyle()))
                    getStyleClass().add(annotation.rowStyle());
            }
        }
    }
}
