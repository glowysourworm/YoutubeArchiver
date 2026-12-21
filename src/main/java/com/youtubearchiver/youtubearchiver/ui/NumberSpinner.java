package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.ui.filter.IntegerFilter;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;

public class NumberSpinner extends Spinner<Integer>
{
    public NumberSpinner()
    {
        super();

        getEditor().setTextFormatter(new TextFormatter<Integer>(
                new IntegerStringConverter(),
                0,
                new IntegerFilter(false, 0, Integer.MAX_VALUE)
        ));
    }
}
