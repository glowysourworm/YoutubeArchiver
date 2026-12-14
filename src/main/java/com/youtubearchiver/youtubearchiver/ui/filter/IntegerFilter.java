package com.youtubearchiver.youtubearchiver.ui.filter;

import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public class IntegerFilter implements UnaryOperator<TextFormatter.Change>
{
    private final String regex;
    private int value;

    public IntegerFilter(boolean allowNegatives)
    {
        // Use "\\d*" if negative numbers aren't allowed
        if (allowNegatives)
            this.regex = "-?\\d*";

        else
            this.regex = "\\d*";
    }

    public int getValue()
    {
        return this.value;
    }

    /**
     * Applies this function to the given argument.
     *
     * @param change the function argument
     * @return the function result
     */
    @Override
    public TextFormatter.Change apply(TextFormatter.Change change)
    {
        String newText = change.getControlNewText();

        if (newText.matches(this.regex))
        {
            // Parse Value
            try
            {
                this.value = Integer.parseInt(newText);
            }
            catch (NumberFormatException ex)
            {
                this.value = 0;
            }

            return change;
        }

        // Rejects change
        return null;
    }
}
