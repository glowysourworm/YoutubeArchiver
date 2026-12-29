package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.logging.LogMessage;
import YoutubeArchiverDatabase.utility.DateTimeHelpers;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class LogListCell extends ListCell<LogMessage>
{
    private final GridPane container;
    private final Label timestampLabel;
    private final Label levelLabel;
    private final Label outputTypeLabel;
    private final Label messageLabel;

    public LogListCell()
    {
        this.container = new GridPane();
        this.timestampLabel = new Label();
        this.levelLabel = new Label();
        this.outputTypeLabel = new Label();
        this.messageLabel = new Label();

        this.messageLabel.setWrapText(true);

        var column0 = new ColumnConstraints(140);
        var column1 = new ColumnConstraints(80);
        var column2 = new ColumnConstraints(50);
        var column3 = new ColumnConstraints();

        column3.setHgrow(Priority.ALWAYS);

        this.container.add(this.timestampLabel, 0, 0, 1, 1);
        this.container.add(this.outputTypeLabel, 1, 0, 1, 1);
        this.container.add(this.levelLabel, 2, 0, 1, 1);
        this.container.add(this.messageLabel, 3, 0, 1, 1);

        this.container.getColumnConstraints().addAll(column0, column1, column2, column3);
    }

    @Override
    protected void updateItem(LogMessage logMessage, boolean empty)
    {
        super.updateItem(logMessage, empty);

        if (empty || logMessage == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            this.timestampLabel.setText(DateTimeHelpers.FormatDate(logMessage.Timestamp.toInstant()));
            this.levelLabel.setText(logMessage.Level.toString());
            this.outputTypeLabel.setText(logMessage.OutputType.toString());
            this.messageLabel.setText(logMessage.Message);

            setText(null);
            setGraphic(this.container);
        }
    }
}
