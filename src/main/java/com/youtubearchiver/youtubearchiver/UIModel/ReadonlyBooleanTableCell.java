package com.youtubearchiver.youtubearchiver.UIModel;

import YoutubeArchiverDatabase.Model.YoutubeArchiverTrackedEntity;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableCell;

import java.util.function.Predicate;

public class ReadonlyBooleanTableCell extends TableCell<YoutubeArchiverTrackedEntity, Boolean>
{
    private final CheckBox checkBox = new CheckBox();
    private final Predicate<YoutubeArchiverTrackedEntity> applicabilityPredicate;


    /// Creates a readonly boolean cell with an applicability predicate (replaces the cell value with N/A)
    /// @param applicabilityPredicate Predicate to check for applicability of the cell to the row's data
    public ReadonlyBooleanTableCell(Predicate<YoutubeArchiverTrackedEntity> applicabilityPredicate)
    {
        // Readonly
        this.checkBox.setDisable(true);
        this.checkBox.setText("");

        // Cell is not applicable to the column
        this.applicabilityPredicate = applicabilityPredicate;

        // Alignment of cell contents (CSS property)
        setAlignment(Pos.CENTER);
    }

    @Override
    protected void updateItem(Boolean item, boolean empty)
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
            // Row Entity
            var entity = getTableRow().getItem();

            if (this.applicabilityPredicate.test(entity))
            {
                // Set Value
                this.checkBox.setSelected(item);

                // Set Graphic
                setText(null);
                setGraphic(this.checkBox);
            }
            else
            {
                setText("N/A");
                setGraphic(null);
            }
        }
    }
}
