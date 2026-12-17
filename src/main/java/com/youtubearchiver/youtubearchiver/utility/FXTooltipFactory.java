package com.youtubearchiver.youtubearchiver.utility;

import javafx.scene.control.Tooltip;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class FXTooltipFactory
{
    /// Returns application standard tooltip
    /// @param tooltip Tooltip string
    /// @return Tooltip ready to install
    public static Tooltip CreateTooltip(String tooltip)
    {
        var result = new Tooltip(tooltip);

        result.setFont(new Font(12));
        result.setShowDelay(new Duration(0));

        return result;
    }
}
