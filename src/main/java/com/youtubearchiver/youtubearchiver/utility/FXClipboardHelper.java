package com.youtubearchiver.youtubearchiver.utility;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class FXClipboardHelper
{
    public static void CopyToClipboard(String text)
    {
        var clipboard = Clipboard.getSystemClipboard();
        var content = new ClipboardContent();
        content.putString(text);
        clipboard.setContent(content);
    }

    public static String CopyFromClipboard()
    {
        var clipboard = Clipboard.getSystemClipboard();
        return clipboard.getString();
    }
}
