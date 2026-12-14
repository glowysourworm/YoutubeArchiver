package com.youtubearchiver.youtubearchiver.ui;

import javafx.scene.control.Spinner;
import javafx.scene.control.TextFormatter;
import javafx.util.converter.IntegerStringConverter;

import java.util.function.UnaryOperator;

public class NumberSpinner extends Spinner<Integer>
{
    public NumberSpinner()
    {
        super();

        // Allow empty string (while typing), optional minus sign, and digits
        UnaryOperator<TextFormatter.Change> integerFilter = change ->
        {
            String newText = change.getControlNewText();

            // Use "\\d*" if negative numbers aren't allowed
            if (newText.matches("-?\\d*"))
            {
                return change;
            }

            return null; // Reject the change
        };

        getEditor().setTextFormatter(new TextFormatter<Integer>(
                new IntegerStringConverter(),
                0,
                integerFilter
        ));
    }
}
