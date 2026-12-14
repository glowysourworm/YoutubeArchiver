package com.youtubearchiver.youtubearchiver.ui;

import javafx.scene.control.SpinnerValueFactory;

import java.time.Duration;

public class DurationValueFactory extends SpinnerValueFactory<Duration>
{
    private final Duration initial;
    private final Duration step;
    private final Duration min;
    private final Duration max;

    public DurationValueFactory(DurationStringConverter converter)
    {
        this.initial = converter.initial;
        this.step = converter.step;
        this.min = converter.min;
        this.max = converter.max;

        setConverter(converter);
        setValue(this.initial);
    }

    @Override
    public void decrement(int steps)
    {
        Duration current = getValue() == null ? this.initial : getValue();
        Duration next = current.minus(this.step.multipliedBy(steps));
        setValue(next.compareTo(this.min) < 0 ? this.min : next);
    }

    @Override
    public void increment(int steps)
    {
        Duration current = getValue() == null ? this.initial : getValue();
        Duration next = current.plus(this.step.multipliedBy(steps));
        setValue(next.compareTo(this.max) > 0 ? this.max : next);
    }
}
