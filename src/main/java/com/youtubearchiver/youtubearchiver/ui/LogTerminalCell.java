package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.logging.TerminalLogMessage;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

import java.util.Locale;

public class LogTerminalCell extends ListCell<TerminalLogMessage>
{
    private final Label text = new Label();

    public LogTerminalCell()
    {
        setWrapText(true);
    }

    @Override
    protected void updateItem(TerminalLogMessage item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            // Log Level:  trace, info, warning, error, critical
            getStyleClass().add(item.Level.toString().toLowerCase(Locale.ROOT));

            if (item.GetIsDownload())
                getStyleClass().add("download");

            String message = "";

            if (item.SubSystemType != null)
                message = String.format("(%1s / %2s / %3s): %4s", item.SystemType, item.Level, item.SubSystemType, item.Message);
            else
                message = String.format("(%1s / %2s): %3s", item.SystemType, item.Level, item.Message);

            this.text.setText(message);

            setGraphic(this.text);
        }
    }
}
