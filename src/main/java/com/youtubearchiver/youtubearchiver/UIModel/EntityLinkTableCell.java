package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.TableCell;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class EntityLinkTableCell extends TableCell<YoutubeArchiverTrackedEntity, YoutubeArchiverTrackedEntity>
{
    private final GridPane grid = new GridPane();

    private final HBox googleIcon = new HBox();
    private final HBox youtubeIcon = new HBox();

    public EntityLinkTableCell()
    {
        // Cell Margin
        this.grid.setPadding(new Insets(2));

        var column0 = new ColumnConstraints(0, 0, Double.MAX_VALUE, Priority.ALWAYS, HPos.LEFT, true);
        var column1 = new ColumnConstraints(0, 0, 48, Priority.SOMETIMES, HPos.RIGHT, false);
        var column2 = new ColumnConstraints(0, 0, 48, Priority.SOMETIMES, HPos.RIGHT, false);

        var googleGlyph = new FontIcon(FontAwesome.GOOGLE);
        var youtubeGlyph = new FontIcon(FontAwesome.YOUTUBE_PLAY);

        googleGlyph.setIconSize(18);
        youtubeGlyph.setIconSize(18);

        googleGlyph.setIconColor(Color.rgb(0, 128, 255));
        youtubeGlyph.setIconColor(Color.rgb(255, 0, 0));

        this.googleIcon.getChildren().add(googleGlyph);
        this.youtubeIcon.getChildren().add(youtubeGlyph);

        GridPane.setConstraints(this.youtubeIcon, 1, 0);
        GridPane.setConstraints(this.googleIcon, 2, 0);

        this.grid.getColumnConstraints().addAll(column0, column1, column2);
        this.grid.getChildren().addAll(this.googleIcon, this.youtubeIcon);

        // Alignment of cell contents (CSS property)
        setAlignment(Pos.CENTER);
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
            this.youtubeIcon.setVisible(!item.isLocal());

            // API:  (toggle google glyph)
            this.googleIcon.setVisible(item.getApiCreated());

            // Set Graphic
            setGraphic(this.grid);
        }
    }
}
