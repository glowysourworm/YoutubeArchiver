package com.youtubearchiver.youtubearchiver.ui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Skin;
import javafx.scene.control.TextField;
import javafx.scene.control.skin.TextFieldSkin;

public class RevealablePasswordField extends TextField
{
    private final BooleanProperty showPassword = new SimpleBooleanProperty(false);

    public RevealablePasswordField()
    {
    }

    public boolean getShowPassword()
    {
        return this.showPassword
                   .get();
    }
    public void setShowPassword(boolean value)
    {
        this.showPassword
            .set(value);

        // Force skin to re-evaluate maskText()
        String text = getText();
        setText(null);
        setText(text);
    }

    @Override
    protected Skin<?> createDefaultSkin()
    {
        return new TextFieldSkin(this)
        {
            @Override
            protected String maskText(String txt)
            {
                if (showPassword.get())
                    return txt;

                else
                    return "●".repeat(txt.length());
            }
        };
    }
}