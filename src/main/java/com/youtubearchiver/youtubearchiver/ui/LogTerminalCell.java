package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.Logging.LogMessage;
import javafx.scene.control.ListCell;

public class LogTerminalCell extends ListCell<LogMessage>
{
    public LogTerminalCell()
    {
        setWrapText(true);
    }

    @Override
    protected void updateItem(LogMessage item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            setText(item.FormatForTerminalOutput() + "\r\n");
            setGraphic(null);
        }
    }
}
