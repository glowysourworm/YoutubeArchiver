package com.youtubearchiver.youtubearchiver.UI;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeArchiverViewBase;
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
