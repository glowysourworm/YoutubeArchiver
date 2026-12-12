package com.youtubearchiver.youtubearchiver.ui;


import YoutubeArchiverDatabase.DatabaseModel.VideoView;
import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import com.youtubearchiver.youtubearchiver.utility.ApplicationResources;
import com.youtubearchiver.youtubearchiver.utility.FXImageFactory;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.ZoneOffset;

public class VideoListCell extends ListCell<VideoView>
{
    private final GridPane grid = new GridPane();
    private final ImageView videoImageView = new ImageView();
    private final Rectangle clipRectangle = new Rectangle();

    private final GridPane fieldGrid = new GridPane();
    private final Label dateUploadedLabel = new Label();
    private final Label likeCountLabel = new Label();
    private final Label commentCountLabel = new Label();
    private final Text titleText = new Text();
    private final Text dateUploadedText = new Text();
    private final Text likeCountText = new Text();
    private final Text commentCountText = new Text();

    private final HBox linkIcons = new HBox();

    public VideoListCell()
    {
        // This will be resized when the image is returned
        var imageWidth = 80;
        var imageHeight = ((imageWidth * 9.0) / 16.0);

        // Layout Grid
        var column0 = new ColumnConstraints();
        var column1 = new ColumnConstraints();
        var column2 = new ColumnConstraints();

        var row0 = new RowConstraints();

        // Column 0 (Image)
        column0.setMinWidth(imageWidth);
        column0.setMaxWidth(imageWidth);

        // Column 2 (Links)
        column2.setHgrow(Priority.ALWAYS);
        column2.setHalignment(HPos.RIGHT);

        // Field Grid
        var columnf0 = new ColumnConstraints(80);
        var columnf1 = new ColumnConstraints(160);

        columnf1.setHalignment(HPos.RIGHT);

        var rowf0 = new RowConstraints();
        var rowf1 = new RowConstraints();
        var rowf2 = new RowConstraints();
        var rowf3 = new RowConstraints();

        // Image Clip (rounded corners)
        this.clipRectangle.setWidth(imageWidth);
        this.clipRectangle.setHeight(imageHeight);                                             // Resize this when the image is returned
        this.clipRectangle.setArcWidth(imageWidth / 10.0);                                     // Horizontal corner diameter
        this.clipRectangle.setArcHeight(imageWidth / 10.0);                                    // Vertical corner diameter

        this.videoImageView.setFitWidth(imageWidth);
        this.videoImageView.setFitHeight(imageHeight);
        this.videoImageView.setSmooth(true);
        this.videoImageView.setClip(clipRectangle);

        // Link Column
        var replayGlyph = new FontIcon(FontAwesome.YOUTUBE_PLAY);
        var commentsGlyph = new FontIcon(FontAwesome.YOUTUBE_PLAY);

        var replayTooltip = new Tooltip("View Video Replay / Live Chat (if applicable)");
        var commentsTooltip = new Tooltip("View Video Comments");

        replayTooltip.setFont(new Font(12));
        replayTooltip.setShowDelay(new Duration(0));

        commentsTooltip.setFont(new Font(12));
        commentsTooltip.setShowDelay(new Duration(0));

        Tooltip.install(replayGlyph, replayTooltip);
        Tooltip.install(commentsGlyph, commentsTooltip);

        replayGlyph.setOnMouseClicked(event ->
        {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1)
            {
                // Navigate
            }
        });
        commentsGlyph.setOnMouseClicked(event ->
        {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1)
            {
                // Navigate
            }
        });

        replayGlyph.setIconColor(Color.rgb(255, 0, 0));
        commentsGlyph.setIconColor(Color.rgb(75,75,75));

        this.linkIcons.setPadding(new Insets(2));
        this.linkIcons.setSpacing(5);
        this.linkIcons.setAlignment(Pos.CENTER_RIGHT);
        this.linkIcons.getChildren().addAll(commentsGlyph, replayGlyph);

        this.grid.getColumnConstraints()
                 .addAll(column0, column1, column2);
        this.grid.getRowConstraints()
                 .addAll(row0);

        this.fieldGrid.getColumnConstraints()
                      .addAll(columnf0, columnf1);
        this.fieldGrid.getRowConstraints()
                      .addAll(rowf0, rowf1,  rowf2, rowf3);
        this.fieldGrid.setPadding(new Insets(3, 3, 3, 10));

        this.grid.add(this.videoImageView, 0, 0);
        this.grid.add(this.fieldGrid, 1, 0);
        this.grid.add(this.linkIcons, 2, 0);

        this.fieldGrid.add(this.titleText, 0, 0, 2, 1);
        this.fieldGrid.add(this.dateUploadedLabel, 0, 1);
        this.fieldGrid.add(this.commentCountLabel, 0, 2);
        this.fieldGrid.add(this.likeCountLabel, 0, 3);

        this.fieldGrid.add(this.dateUploadedText, 1, 1);
        this.fieldGrid.add(this.commentCountText, 1, 2);
        this.fieldGrid.add(this.likeCountText, 1, 3);

        this.dateUploadedLabel.setText("Uploaded");
        this.commentCountLabel.setText("Comments");
        this.likeCountLabel.setText("Likes");

        // CSS Classes
        getStyleClass().add("list-cell");
        this.titleText.setId("title-text");
    }

    @Override
    protected void updateItem(VideoView item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            setText(null);
            setGraphic(grid);

            this.titleText.setText(item.getTitle());
            this.dateUploadedText.setText(DateTimeHelpers.FormatDate(item.getDateCreated(), DateTimeHelpers.EuropeanStandardFormat, ZoneOffset.UTC));
            this.commentCountText.setText(item.getCommentCount() != null ? item.getCommentCount().toString() : "0");
            this.likeCountText.setText(item.getLikeCount() != null ? item.getLikeCount().toString() : "0");

            var oldImageUrl = this.videoImageView.getImage() == null ? null : this.videoImageView.getImage()
                                                                                                 .getUrl();
            var newImageUrl = item.getImageURL();

            var imageWidth = (int) this.videoImageView.getFitWidth();
            var imageHeight = (int) this.videoImageView.getFitHeight();

            // Video URL Changed
            if (oldImageUrl == null)
            {
                // Delete Current Image
                this.videoImageView.setImage(null);

                // Placeholder
                if (newImageUrl == null || newImageUrl.isBlank())
                    this.videoImageView.setImage(
                            FXImageFactory.GetImageResource(ApplicationResources.VideoPlaceholderImage, imageWidth, imageHeight));

                    // Video Image
                else
                    this.videoImageView.setImage(
                            FXImageFactory.GetImage(newImageUrl, false, true, imageWidth, imageHeight));
            }
            else if (!oldImageUrl.equals(newImageUrl))
            {
                // Delete Current Image
                this.videoImageView.setImage(null);

                // Video Image
                if (newImageUrl != null)
                {
                    this.videoImageView.setImage(
                            FXImageFactory.GetImage(newImageUrl, false, true, imageWidth, imageHeight));
                }

                // Default Placeholder
                else
                {
                    this.videoImageView.setImage(
                            FXImageFactory.GetImageResource(ApplicationResources.VideoPlaceholderImage, imageWidth, imageHeight));
                }
            }
        }
    }
}
