package com.youtubearchiver.youtubearchiver.ui;

import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

import java.util.HashMap;

public class PropertyGrid extends GridPane
{
    private final static Double DefaultRowHeight = 28.0;

    private Class<?> objectType;
    private Double labelColumnWidth;
    private HashMap<String, PropertyGridRow> rows;

    public PropertyGrid()
    {
        this.rows = new  HashMap<>();
        this.objectType = null;

        getStyleClass().add("property-grid");
        getStyleClass().add("grid-pane");
    }

    public void Initialize(Class<?> objectType, Double labelColumnWidth)
    {
        this.objectType= objectType;
        this.labelColumnWidth = labelColumnWidth;

        if (labelColumnWidth != null)
            getColumnConstraints().addAll(new ColumnConstraints(labelColumnWidth), new ColumnConstraints());

        else
            getColumnConstraints().addAll(new ColumnConstraints(), new ColumnConstraints());
    }

    public void AddField(Class<?> fieldType, String fieldName, Object initialValue)
    {
        if (this.objectType == null)
            throw new IllegalStateException("Must first call Initialize on the PropertyGrid");

        var background = new Region();
        var label = new Label(fieldName);
        var fieldControl = GetFieldControl(fieldType, initialValue);
        var rowIndex = this.rows.size();

        GridPane.setHgrow(fieldControl, Priority.ALWAYS);

        GridPane.setMargin(label, new Insets(5));
        GridPane.setMargin(fieldControl, new Insets(5));

        background.getStyleClass().add(rowIndex % 2 == 0 ? "even-row-region" : "odd-row-region");

        getRowConstraints().add(new RowConstraints(DefaultRowHeight));

        add(background, 0, rowIndex, 2, 1);
        add(label, 0, rowIndex);
        add(fieldControl, 1, rowIndex);

        this.rows.put(fieldName, new PropertyGridRow(fieldType,fieldName, initialValue, rowIndex));
    }

    private Control GetFieldControl(Class<?> fieldType, Object initialValue)
    {
        if (fieldType.equals(Boolean.class))
        {
            var checkBox = new CheckBox();

            if (initialValue != null)
                checkBox.setSelected((Boolean)initialValue);

            return checkBox;
        }
        else
        {
            if (initialValue != null)
                return new TextField(initialValue.toString());
            else
                return new TextField();
        }

    }
}
