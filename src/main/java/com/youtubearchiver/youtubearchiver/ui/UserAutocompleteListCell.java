package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.DatabaseModel.UserView;
import com.youtubearchiver.youtubearchiver.utility.FXImageFactory;
import javafx.scene.control.ListCell;
import javafx.scene.image.ImageView;

public class UserAutocompleteListCell extends ListCell<UserView>
{
    private final ImageView userImage;

    public UserAutocompleteListCell()
    {
        this.userImage = new ImageView();
    }

    @Override
    public void updateItem(UserView item, boolean empty)
    {
        super.updateItem(item, empty);

        if (empty || item == null)
        {
            setText(null);
            setGraphic(null);
        }
        else
        {
            if (this.userImage.getImage() == null)
                this.userImage.setImage(FXImageFactory.GetImage(item.getUserIconURL(), false, false, 32, 32));

            setText(item.getName());
            setGraphic(this.userImage);
        }
    }
}
