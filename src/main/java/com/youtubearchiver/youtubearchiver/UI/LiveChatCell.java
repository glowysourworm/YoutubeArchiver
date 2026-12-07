package com.youtubearchiver.youtubearchiver.UI;

import YoutubeArchiverDatabase.Model.YoutubeChat;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.geometry.Insets;
import javafx.scene.control.ListCell;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.TextFlow;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

public class LiveChatCell extends ListCell<YoutubeChat>
{
    private final HBox layoutRoot = new HBox();
    private final HBox userIcon = new HBox();
    private final TextFlow message = new TextFlow();
    private final Circle imageClip = new Circle();
    private final int imageSize = 40;
    private final int iconSize = 24;
    private final Color iconColor = Color.GRAY;

    public LiveChatCell()
    {
        this.layoutRoot
            .getChildren()
            .addAll(this.userIcon, this.message);

        this.layoutRoot.setSpacing(5);
        this.layoutRoot.setPadding(new Insets(5));

        this.imageClip.setCenterX(imageSize / 2.0);
        this.imageClip.setCenterY(imageSize / 2.0);
        this.imageClip.setRadius(imageSize / 2.0);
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
            this.userIcon.getChildren().clear();

            if (item.getUserImageUrl() != null &&
               !item.getUserImageUrl().isBlank())
            {
                var image = FXImageFactory.GetImage(item.getUserImageUrl(),false,true,imageSize,imageSize);
                var imageView = new ImageView(image);
                imageView.setFitWidth(imageSize);
                imageView.setFitHeight(imageSize);
                imageView.setClip(imageClip);

                this.userIcon.getChildren().add(imageView);
            }
            else
            {
                var icon = new FontIcon(FontAwesome.USER_CIRCLE);
                icon.setIconSize(iconSize);
                icon.setClip(imageClip);
                icon.setFill(iconColor);

                this.userIcon.getChildren().add(icon);
            }

            setGraphic(this.layoutRoot);
        }
    }
}
