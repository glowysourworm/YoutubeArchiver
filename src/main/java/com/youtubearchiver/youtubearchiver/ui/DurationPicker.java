package com.youtubearchiver.youtubearchiver.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;

import java.time.Duration;

public class DurationPicker extends HBox
{
    private final Spinner<Integer> hoursSpinner = new Spinner<>(0, 99, 0);
    private final Spinner<Integer> minutesSpinner = new Spinner<>(0, 59, 0);
    private final Spinner<Integer> secondsSpinner = new Spinner<>(0, 59, 0);

    public final SimpleObjectProperty<Duration> durationProperty;

    public DurationPicker()
    {
        super(5);

        this.durationProperty = new SimpleObjectProperty<>(Duration.ZERO);

        setAlignment(Pos.CENTER_LEFT);

        // Configure spinners for direct typing and compact width
        for (Spinner<Integer> spinner : new Spinner[]{hoursSpinner, minutesSpinner, secondsSpinner})
        {
            spinner.setEditable(true);
            spinner.setPrefWidth(65);

            spinner.valueProperty()
                   .addListener((observable, oldValue, newValue) ->
            {
                this.durationProperty.setValue(getDuration());
            });
        }

        getChildren().addAll(
                hoursSpinner, new Label("h"),
                minutesSpinner, new Label("m"),
                secondsSpinner, new Label("s")
        );
    }

    private Duration getDuration()
    {
        int totalSeconds = (hoursSpinner.getValue() * 3600)
                            + (minutesSpinner.getValue() * 60)
                            + secondsSpinner.getValue();
        return Duration.ofSeconds(totalSeconds);
    }
}