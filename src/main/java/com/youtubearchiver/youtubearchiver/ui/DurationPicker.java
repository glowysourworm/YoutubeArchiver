package com.youtubearchiver.youtubearchiver.ui;

import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;

import java.time.Duration;

public class DurationPicker extends HBox
{
    private final Spinner<Integer> hoursSpinner = new Spinner<>(0, 99, 0);
    private final Spinner<Integer> minutesSpinner = new Spinner<>(0, 59, 0);
    private final Spinner<Integer> secondsSpinner = new Spinner<>(0, 59, 0);

    public DurationPicker()
    {
        super(5);
//        setAlignment(Pos.CENTER_LEFT);
//
//        // Configure spinners for direct typing and compact width
//        for (var spinner : new Spinner[]{hoursSpinner, minutesSpinner, secondsSpinner}) {
//            spinner.setEditable(true);
//            spinner.setPrefWidth(65);
//        }
//
//        getChildren().addAll(
//                hoursSpinner, new Label("h"),
//                minutesSpinner, new Label("m"),
//                secondsSpinner, new Label("s")
//        );
    }

    public Duration getDuration()
    {
        int totalSeconds = (hoursSpinner.getValue() * 3600)
                            + (minutesSpinner.getValue() * 60)
                            + secondsSpinner.getValue();
        return Duration.ofSeconds(totalSeconds);
    }
}