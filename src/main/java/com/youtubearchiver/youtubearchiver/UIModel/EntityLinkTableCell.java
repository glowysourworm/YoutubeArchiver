package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.geometry.Insets;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class EntityLinkTableCell extends TableCell<YoutubeArchiverTrackedEntity, YoutubeArchiverTrackedEntity>
{
    private final HBox grid = new HBox();

    private final HBox googleIcon = new HBox();
    private final HBox youtubeIcon = new HBox();

    public EntityLinkTableCell()
    {
        // Cell Margin
        this.grid.setPadding(new Insets(2));

        var googleGlyph = new FontIcon(FontAwesome.GOOGLE);
        var youtubeGlyph = new FontIcon(FontAwesome.YOUTUBE);

        this.googleIcon.getChildren().add(googleGlyph);
        this.youtubeIcon.getChildren().add(youtubeGlyph);

        this.grid.getChildren().addAll(this.googleIcon, this.youtubeIcon);
    }

    @Override
    protected void updateItem(YoutubeArchiverTrackedEntity item, boolean empty)
    {
        super.updateItem(item, empty);

        // Always reset text, graphic, and styles for empty cells
        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
            setStyle("");
        }
        else
        {
            // Local:  (toggle youtube glyph)
            this.youtubeIcon.setVisible(item.isLocal());

            // API:  (toggle google glyph)
            this.googleIcon.setVisible(item.getApiCreated());

            // Set Graphic
            setGraphic(this.grid);
        }
    }
}
