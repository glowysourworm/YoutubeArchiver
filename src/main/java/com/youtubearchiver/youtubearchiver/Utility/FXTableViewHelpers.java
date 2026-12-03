package com.youtubearchiver.youtubearchiver.Utility;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.text.Text;

public class FXTableViewHelpers
{
    /// Suggested method for auto-resizing columns - including a set for the
    /// column resize policy (!!!)
    /// @param table Table (modifies resize policy)
    public static void AutoResizeColumns(TableView<?> table)
    {
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        for (TableColumn<?, ?> column : table.getColumns())
        {
            // Measure header text
            var text = new Text(column.getText());
            var maxWidth = text.getLayoutBounds().getWidth();

            // Measure cell content for visible/loaded items
            for (int i = 0; i < table.getItems().size(); i++)
            {
                var cellData = column.getCellData(i);

                if (cellData != null)
                {
                    text = new Text(cellData.toString());

                    var calcWidth = text.getLayoutBounds().getWidth();

                    if (calcWidth > maxWidth)
                    {
                        maxWidth = calcWidth;
                    }
                }
            }

            // Add padding for cell margins and sort arrows
            column.setPrefWidth(maxWidth + 30.0);
        }
    }
}
