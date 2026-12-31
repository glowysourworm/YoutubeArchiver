package com.youtubearchiver.youtubearchiver.ui.customControl;

import YoutubeArchiverDatabase.database.annotation.DisplayColumn;
import YoutubeArchiverDatabase.database.annotation.SearchColumn;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.MainApplication;
import com.youtubearchiver.youtubearchiver.ui.PropertyGrid;
import com.youtubearchiver.youtubearchiver.utility.ApplicationViewNames;
import javafx.beans.NamedArg;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class AdvancedSearchControl extends AnchorPane implements ICustomControl<SearchFilterModel>
{
    @FXML PropertyGrid propertyGrid;

    public final Double labelColumnWidth;

    SearchFilterModel model;

    public AdvancedSearchControl(@NamedArg("labelColumnWidth") Double labelColumnWidth)
    {
        super();

        this.labelColumnWidth = labelColumnWidth;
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

        try
        {
            // Property Grid:  Initialize
            this.propertyGrid.Initialize(model.getEntityType(), this.labelColumnWidth);

            // Public Fields:  Add to the search property grid
            //
            for (var field : model.getEntityType().getFields())
            {
                var searchAnnotation = field.getAnnotation(SearchColumn.class);
                var displayAnnotation = field.getAnnotation(DisplayColumn.class);

                // DataColumn  (isSearchable = true)
                if (searchAnnotation != null &&
                    displayAnnotation != null &&
                    searchAnnotation.isSearchable())
                {
                    // Matching Search Term
                    var searchTerm = model.getSearchTerms()
                                          .stream()
                                          .filter(item -> item.fieldName.equals(field.getName()))
                                          .findFirst();

                    var initialValue = searchTerm.isEmpty() ? null : searchTerm.get().fieldFilter.toString();

                    // Property Grid:  Add Field (row)
                    this.propertyGrid.AddField(field.getType(), displayAnnotation.displayName(), initialValue);
                }
            }
        }
        catch (Exception e)
        {
            ApplicationLog.System().Error("Error creating advanced search control: " + e.getMessage(), e).Publish();
        }
    }

    /// Provides an update to the model - resetting the UI
    ///
    /// @param model
    @Override
    public void Update(SearchFilterModel model)
    {

    }

    @Override
    public void Dispose()
    {

    }
}
