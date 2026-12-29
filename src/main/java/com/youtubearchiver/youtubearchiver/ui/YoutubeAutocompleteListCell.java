package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import javafx.scene.control.ListCell;

public class YoutubeAutocompleteListCell extends ListCell<YoutubeArchiverViewBase>
{
    public YoutubeAutocompleteListCell()
    {
    }

    @Override
    public void updateItem(YoutubeArchiverViewBase item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            setText(item.GetName());
        }
    }
}
