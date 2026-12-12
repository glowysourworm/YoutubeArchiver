package com.youtubearchiver.youtubearchiver.UI;

import YoutubeArchiverDatabase.DatabaseModel.YoutubeChat;
import YoutubeArchiverDatabase.Utility.DateTimeHelpers;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.ZoneOffset;

public class LiveChatCell extends ListCell<YoutubeChat>
{
    private final GridPane layoutRoot = new GridPane();
    private final HBox userIcon = new HBox();
    private final VBox messageContainer = new VBox();
    private final VBox dateContainer = new VBox();
    private final TextFlow message;
    private final Text userText = new Text();
    private final Text messageText = new Text();
    private final Text dateText = new Text();
    private final Text timestampText = new Text();
    private final Circle imageClip = new Circle();
    private final Circle iconClip = new Circle();
    private final ImageView imageView = new ImageView();
    private final FontIcon icon = new FontIcon(FontAwesome.USER_CIRCLE);
    private final int imageSize = 32;       // Youtube's Live Chat image is 64x64
    private final int iconSize = 24;
    private final Color iconColor = Color.GRAY;

    private Image downloadedImage =null;

    public LiveChatCell()
    {
        getStyleClass().add("list-cell");
        this.userText.getStyleClass().add("entity-name");
        this.dateText.getStyleClass().add("date-time");
        this.messageText.getStyleClass().add("text");
        this.timestampText.getStyleClass().add("timestamp");
        this.timestampText.getStyleClass().add("link");

        this.message = new TextFlow(this.messageText);
        this.messageContainer.getChildren().addAll(this.userText, this.message);
        this.messageContainer.setPadding(new Insets(5));
        this.messageContainer.setSpacing(5);
        this.messageContainer.setMinWidth(0);
        this.messageContainer.setMaxWidth(300);

        GridPane.setVgrow(this.messageContainer, Priority.ALWAYS);
        GridPane.setVgrow(this.dateContainer, Priority.ALWAYS);

        this.dateContainer.getChildren().addAll(this.dateText, this.timestampText);
        this.dateContainer.setPadding(new Insets(5));
        this.dateContainer.setSpacing(5);

        this.messageContainer.setAlignment(Pos.TOP_LEFT);
        this.dateContainer.setAlignment(Pos.TOP_RIGHT);
        this.userIcon.setAlignment(Pos.CENTER);

        this.imageClip.setCenterX(imageSize / 2.0);
        this.imageClip.setCenterY(imageSize / 2.0);
        this.imageClip.setRadius(imageSize / 2.0);

        this.iconClip.setCenterX(imageSize / 2.0);
        this.iconClip.setCenterY(imageSize / 2.0);
        this.iconClip.setRadius(imageSize / 2.0);

        this.icon.setIconSize(iconSize);
        this.icon.setClip(iconClip);
        this.icon.setFill(iconColor);

        this.imageView.setClip(imageClip);
        this.imageView.setSmooth(true);
        this.imageView.setFitWidth(imageSize);
        this.imageView.setFitHeight(imageSize);

        var column0 = new ColumnConstraints();
        var column1 = new ColumnConstraints();
        var column2 = new ColumnConstraints();

        column1.setHgrow(Priority.ALWAYS);
        column2.setHalignment(HPos.RIGHT);

        this.layoutRoot.getColumnConstraints().addAll(column0, column1, column2);

        this.layoutRoot.add(this.userIcon, 0, 0);
        this.layoutRoot.add(this.messageContainer, 1, 0);
        this.layoutRoot.add(this.dateContainer, 2, 0);

        this.layoutRoot.setMinWidth(0);
        this.layoutRoot.setPadding(new Insets(5));
    }

    @Override
    public void updateItem(YoutubeChat item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            var postedDate = DateTimeHelpers.FormatDate(item.getPostedTimestamp(), DateTimeHelpers.EuropeanStandardFormat, ZoneOffset.UTC);
            var videoTimestamp = DateTimeHelpers.FormatDate(item.getVideoTimestamp(), "HH:mm:ss", ZoneOffset.UTC);

            // Text
            this.userText.setText(item.getUserSimpleName());
            this.messageText.setText(item.getMessage());
            this.dateText.setText("(Posted:  " + postedDate + ")");
            this.timestampText.setText("@" + videoTimestamp);
            this.timestampText.setTextAlignment(TextAlignment.RIGHT);

            // Image
            this.userIcon.getChildren().clear();

            if (item.getUserImageUrl() != null &&
               !item.getUserImageUrl().isBlank())
            {
                if (downloadedImage == null)
                {
                    downloadedImage = FXImageFactory.GetImage(item.getUserImageUrl(),false,true,imageSize,imageSize);
                    this.imageView.setImage(downloadedImage);
                }

                this.userIcon.getChildren().add(imageView);
            }
            else
            {
                this.userIcon.getChildren().add(icon);
            }

            setGraphic(this.layoutRoot);
        }
    }
}
