package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import javafx.beans.property.ObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;

import java.time.Duration;

public class DurationPicker extends HBox
{
    private final Spinner<Duration> spinner;
    private final DurationValueFactory valueFactory;

    public DurationPicker()
    {
        super(0);

        var converter = new DurationStringConverter(Duration.ofMinutes(5), Duration.ofDays(7), Duration.ofDays(1), Duration.ofSeconds(1));
        this.valueFactory = new DurationValueFactory(converter);
        this.spinner = new Spinner<Duration>(valueFactory);

        this.spinner.setEditable(true);

        // Commit typed text automatically when focus is lost or Enter is pressed
        var formatter = new TextFormatter<Duration>(converter, converter.initial);

        this.spinner.getEditor().setTextFormatter(formatter);
        valueFactory.valueProperty().bindBidirectional(formatter.valueProperty());

        var outputLabel = new Label("Selected: " + this.spinner.getValue());

        this.spinner
            .valueProperty()
            .addListener((observable, oldValue, newValue) ->
        {
            outputLabel.setText(DateTimeHelpers.FormatDuration(newValue));
        });

        this.getChildren().addAll(this.spinner, outputLabel);
        this.setAlignment(Pos.CENTER_LEFT);
        this.setSpacing(5);
    }
    public ObjectProperty<Duration> getValueProperty()
    {
        return this.valueFactory.valueProperty();
    }
    public Duration getValue()
    {
        return this.valueFactory.getValue();
    }
    public void setValue(Duration value)
    {
        this.valueFactory.setValue(value);
    }
}