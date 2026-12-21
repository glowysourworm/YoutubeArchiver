package com.youtubearchiver.youtubearchiver.ui.filter;

import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public class IntegerFilter implements UnaryOperator<TextFormatter.Change>
{
    private final String regex;
    private int maxValue;
    private int minValue;
    private int value;


    public IntegerFilter(boolean allowNegatives, int minValue, int maxValue)
    {
        if (maxValue < minValue)
            throw new IllegalArgumentException("Invalid integer filter limits");

        this.maxValue = maxValue;
        this.minValue = minValue;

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
                this.value = Math.clamp(Integer.parseInt(newText), this.minValue, this.maxValue);
            }
            catch (NumberFormatException ex)
            {
                this.value = Math.clamp(0, this.minValue, this.maxValue);
            }

            return change;
        }

        // Rejects change
        return null;
    }

    public void setLimits(int minValue, int maxValue)
    {
        if (maxValue < minValue)
            throw new IllegalArgumentException("Invalid integer filter limits");

        this.minValue = minValue;
        this.maxValue = maxValue;
    }
}
