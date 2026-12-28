package com.youtubearchiver.youtubearchiver.ui.customControl;

import YoutubeArchiverDatabase.Service.ServiceModel.SearchFilterModel;
import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

import java.io.IOException;

public class AdvancedSearchControl extends AnchorPane implements ICustomControl<SearchFilterModel>
{
    @FXML GridPane container;

    SearchFilterModel model;

    public AdvancedSearchControl()
    {
        super();
    }

    @FXML
    public void initialize()
    {

    }

    @Override
    public final void LoadFXML()
    {
        var loader = new FXMLLoader(MainApplication.class.getResource(ApplicationViewNames.AdvancedSearchControlView));

        loader.setRoot(this);
        loader.setController(this);

        try
        {
            loader.load();
        }
        catch (IOException exception)
        {
            throw new RuntimeException(exception);
        }
    }

    @Override
    public void Initialize(SearchFilterModel model)
    {
        this.model = model;

        // Public Fields:  Add to the search property grid (this will end up being moved to a property grid control)
        //
        var rowIndex = 0;
        for (var field : model.getType().getFields())
        {
            var control = new Label(field.getName());

            this.container.add(control, 0, rowIndex++);
        }
    }

    @Override
    public void Dispose()
    {

    }
}
