package com.youtubearchiver.youtubearchiver.UI;

import YoutubeArchiverDatabase.Model.YoutubeChat;
import com.youtubearchiver.youtubearchiver.Utility.FXImageFactory;
import javafx.geometry.Insets;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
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
    private final Circle iconClip = new Circle();
    private final ImageView imageView = new ImageView();
    private final FontIcon icon = new FontIcon(FontAwesome.USER_CIRCLE);
    private final int imageSize = 32;       // Youtube's Live Chat image is 64x64
    private final int iconSize = 24;
    private final Color iconColor = Color.GRAY;

    private Image downloadedImage =null;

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

        this.iconClip.setCenterX(imageSize / 2.0);
        this.iconClip.setCenterY(imageSize / 2.0);
        this.iconClip.setRadius(imageSize / 2.0);

        this.icon.setIconSize(iconSize);
        this.icon.setClip(iconClip);
        this.icon.setFill(iconColor);

        this.imageView.setClip(imageClip);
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
                if (downloadedImage == null)
                    downloadedImage = FXImageFactory.GetImage(item.getUserImageUrl(),false,true,imageSize,imageSize);

                this.imageView.setImage(downloadedImage);
                this.imageView.setSmooth(true);
                this.imageView.setFitWidth(imageSize);
                this.imageView.setFitHeight(imageSize);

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
