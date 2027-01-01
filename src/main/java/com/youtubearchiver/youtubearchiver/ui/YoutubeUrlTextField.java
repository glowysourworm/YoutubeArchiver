package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlParser;
import YoutubeArchiverDatabase.utility.youtube.YoutubeUrlType;
import com.youtubearchiver.youtubearchiver.utility.FXTooltipFactory;
import javafx.beans.NamedArg;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class YoutubeUrlTextField extends StackPane
{
    private final TextField textField;
    private final FontIcon informationIcon;

    private final YoutubeUrlType urlType;
    private final YoutubeUrlParser urlParser;

    public final StringProperty urlDataProperty;
    public final BooleanProperty urlValidProperty;
    public final StringProperty informationTooltip;

    private Tooltip tooltip;

    public YoutubeUrlTextField(@NamedArg("urlType") YoutubeUrlType urlType)
    {
        super();

        this.textField = new TextField();
        this.informationIcon = new FontIcon(FontAwesome.INFO_CIRCLE);
        this.informationIcon.setIconColor(Color.GRAY);
        this.informationIcon.setIconSize(16);

        StackPane.setAlignment(this.textField, Pos.CENTER);
        StackPane.setAlignment(this.informationIcon, Pos.CENTER_RIGHT);
        StackPane.setMargin(this.informationIcon,new Insets(2,5,2,5));

        this.getChildren().addAll(this.textField, this.informationIcon);

        this.urlType = urlType == null ? YoutubeUrlType.ChannelId : urlType;
        this.urlParser = new YoutubeUrlParser(this.urlType);
        this.urlDataProperty = new SimpleStringProperty(null);
        this.urlValidProperty = new SimpleBooleanProperty(false);
        this.informationTooltip = new SimpleStringProperty(null);

        // Validation
        this.textField.textProperty().addListener((event) ->
        {
            var text = this.textField.getText();

            if (text != null && !text.isBlank() && this.urlParser.Parse(text))
            {
                // Update Url Data (parsed)
                this.urlDataProperty.setValue(this.urlParser.GetResult());
                this.urlValidProperty.set(true);

                getStyleClass().remove("error");
            }
            else
            {
                if (this.urlValidProperty.get())
                {
                    this.urlDataProperty.setValue(null);
                    this.urlValidProperty.set(false);

                    getStyleClass().add("error");
                }
            }

            setIcon();
        });

        this.informationTooltip.addListener((event) ->
        {
            // Tooltip (empty): Uninstall, gray out icon
            if (this.tooltip != null)
            {
                Tooltip.uninstall(this.informationIcon, this.tooltip);
            }

            // Tooltip (active): Install, set icon color
            if (this.informationTooltip.get() != null &&
               !this.informationTooltip.get().isBlank())
            {
                this.tooltip = FXTooltipFactory.CreateTooltip(this.informationTooltip.get());

                Tooltip.install(this.informationIcon, this.tooltip);
            }
        });

        this.urlValidProperty.addListener((event) ->
        {
            setIcon();
        });
    }

    private void setIcon()
    {
        if (this.textField.getText() == null ||
            this.textField.getText().isEmpty())
            this.informationIcon.setIconColor(Color.LIGHTGRAY);

        else
        {
            if (this.urlValidProperty.get())
                this.informationIcon.setIconColor(Color.DODGERBLUE);
            else
                this.informationIcon.setIconColor(Color.RED);
        }
    }
}
