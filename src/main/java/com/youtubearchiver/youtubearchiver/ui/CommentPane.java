package com.youtubearchiver.youtubearchiver.ui;

import com.youtubearchiver.youtubearchiver.dataModel.CommentModel;
import com.youtubearchiver.youtubearchiver.utility.FXImageFactory;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

// CommentPane behaves like a VBox; but shrinks vertically to the preferred height
// of the child nodes.
public class CommentPane extends GridPane
{
    ImageView userImage;
    Circle userImageClip;
    FontIcon likeIcon;
    Label likeCount;
    HBox likePill;
    Label userName;
    Label comment;

    private final int imageSize = 40;
    private final int userIconSize = 24;
    private final int iconSize = 14;

    public CommentPane(CommentModel model)
    {
        ReBuild(model);

        setMinHeight(32);

        getStyleClass().add("comment-pane");
    }

    /// Returns the size of the first column of the comment - which may be used to indent the
    /// recursive comment thread.
    public double GetIndent()
    {
        return this.imageSize + GridPane.getMargin(this.userImage).getLeft() + GridPane.getMargin(this.userImage).getRight();
    }

    public void Update(CommentModel model)
    {
        ReBuild(model);
    }

    private void ReBuild(CommentModel model)
    {
        Image image = null;

        if (model.userIconURL != null)
            image = FXImageFactory.GetImage(model.userIconURL,false,false, this.imageSize, this.imageSize);
        else
            image = FXImageFactory.GetImage(FontAwesome.USER, Color.GRAY,this.userIconSize);

        this.userImage = new ImageView(image);
        this.userImageClip = new Circle();
        this.userImageClip.setCenterX(imageSize / 2.0);
        this.userImageClip.setCenterY(imageSize / 2.0);
        this.userImageClip.setRadius(imageSize / 2.0);

        this.userImage.setClip(this.userImageClip);
        this.userImage.setSmooth(true);
        this.userImage.setFitWidth(imageSize);
        this.userImage.setFitHeight(imageSize);

        this.likeIcon = new FontIcon(FontAwesome.THUMBS_O_UP);
        this.likeIcon.setIconSize(this.iconSize);
        this.likeIcon.setIconColor(Color.GRAY);

        this.likeCount = new Label(String.format("%d", model.likeCount));
        this.likePill = new  HBox();
        this.userName = new Label(model.userName + " " + String.format("Id=(%1s) ParentId=(%2s)", model.id, model.getParent() != null ? model.getParent().id : ""));
        this.comment = new Label(model.text);

        this.comment.setWrapText(true);

        this.likePill.getChildren().addAll(this.likeIcon, this.likeCount);
        this.likePill.setSpacing(5);
        this.likePill.setAlignment(Pos.CENTER_LEFT);

        this.likeCount.getStyleClass().add("like-count");
        this.likeIcon.getStyleClass().add("like-icon");
        this.likePill.getStyleClass().add("like-pill");

        HBox.setMargin(this.likeCount,new Insets(0));
        HBox.setMargin(this.likeIcon,new Insets(0));

        // 2 Columns, 3 Rows
        add(this.userImage, 0, 0, 1, 3);
        add(this.userName, 1, 0, 1, 1);
        add(this.comment, 1, 1, 1, 1);
        add(this.likePill, 1, 2, 1, 1);

        this.userName.setPadding(new Insets(0));
        this.comment.setPadding(new Insets(0));
        this.likePill.setPadding(new Insets(0));

        GridPane.setHalignment(this.userImage, HPos.CENTER);
        GridPane.setValignment(this.userImage, VPos.TOP);

        // Margins
        GridPane.setMargin(this.userImage,new Insets(5));
        GridPane.setMargin(this.userName,new Insets(5));
        GridPane.setMargin(this.comment,new Insets(5));
        GridPane.setMargin(this.likePill,new Insets(5));

        // Border / Background:  These must be set in code to work with the CommentThreadPane
        //
        var stroke = new BorderStroke(Color.GRAY, BorderStrokeStyle.SOLID, new CornerRadii(10), new BorderWidths(1.0));
        var fill = new BackgroundFill(Color.valueOf("#E6E6E6CC"), new CornerRadii(10), new Insets(1));

        setBorder(new Border(stroke));
        setBackground(new Background(fill));
    }
}