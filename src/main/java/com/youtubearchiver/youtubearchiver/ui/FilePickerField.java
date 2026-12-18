package com.youtubearchiver.youtubearchiver.ui;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import org.kordamp.ikonli.fontawesome.FontAwesome;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.File;

public class FilePickerField extends HBox
{
    private final TextField pathField;

    public FilePickerField()
    {
        super();

        this.pathField = new TextField();
        pathField.setPromptText("Select a file...");
        pathField.setEditable(false);
        HBox.setHgrow(pathField, Priority.ALWAYS);

        var browseButton = new Button("", new FontIcon(FontAwesome.FILE_O));

        browseButton.setOnAction(event ->
        {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select File");

            // Optional: Open at the currently selected path if valid
            if (this.pathField.getText() != null && !pathField.getText().isEmpty())
            {
                var current = new File(pathField.getText());
                if (current.isDirectory())
                {
                    chooser.setInitialDirectory(current);
                }
            }

            var selectedDir = chooser.showOpenDialog(browseButton.getScene().getWindow());
            if (selectedDir != null)
            {
                pathField.setText(selectedDir.getAbsolutePath());
            }
        });

        setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(pathField, browseButton);
    }

    public StringProperty getValueProperty()
    {
        return pathField.textProperty();
    }
    public String getValue()
    {
        return pathField.getText();
    }
    public void setValue(String text)
    {
        this.pathField.setText(text);
    }
}
