package com.youtubearchiver.youtubearchiver.ui;

import YoutubeArchiverDatabase.database.model.YoutubeArchiverViewBase;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import com.youtubearchiver.youtubearchiver.ui.entity.EntityReadonlyTableCell;
import javafx.beans.property.*;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableCell;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.LocalTime;

public class TableCellFactory
{
    public static <T> ObservableValue<T> GetObservableValue(Field field, Class<T> type, YoutubeArchiverViewBase data)
    {
        try
        {
            var value = field.get(data);

            // Leave type inspection to make sure we've covered all of our column types
            if (type == String.class)
                return (ObservableValue<T>) new SimpleStringProperty(value == null ? "" : (String)value);

            else if (type == Integer.class)
                return (ObservableValue<T>) new SimpleIntegerProperty(value == null ? 0 : (Integer)value);

            else if (type == Double.class)
                return (ObservableValue<T>) new SimpleDoubleProperty(value == null ? 0 : (Double)value);

            else if (type == Long.class)
                return (ObservableValue<T>) new SimpleLongProperty(value == null ? 0 : (Long)value);

            else if (type == Instant.class)
                return (ObservableValue<T>) new SimpleObjectProperty<Instant>(value == null ? Instant.MIN : (Instant) value);

            else if (type == LocalTime.class)
                return (ObservableValue<T>) new SimpleObjectProperty<LocalTime>(value == null ? LocalTime.MIN : (LocalTime)value);

            else if (type == Boolean.class)
                return (ObservableValue<T>) new SimpleBooleanProperty(value == null ? false : (Boolean)value);

            else
                throw new Exception("Unhandled table column type:  " + type.getSimpleName());
        }
        catch (Exception  e)
        {
            ApplicationLog.System().Trace("Error reflecting string value (for TableCell):  " + e.getMessage()).Publish();
        }

        return null;
    }
    public static <T> TableCell<YoutubeArchiverViewBase, T> GetTableCell(Class<T> type)
    {
        try
        {
            // Leave type inspection to make sure we've covered all of our column types
            if (type == String.class)
                return new EntityReadonlyTableCell<T>();

            else if (type == Integer.class)
                return new EntityReadonlyTableCell<T>();

            else if (type == Double.class)
                return new EntityReadonlyTableCell<T>();

            else if (type == Long.class)
                return new EntityReadonlyTableCell<T>();

            else if (type == Instant.class)
                return new EntityReadonlyTableCell<T>();

            else if (type == LocalTime.class)
                return new EntityReadonlyTableCell<T>();

            else if (type == Boolean.class)
                return new EntityReadonlyTableCell<T>();

            else
                throw new Exception("Unhandled table column type:  " + type.getSimpleName());
        }
        catch (Exception  e)
        {
            ApplicationLog.System().Trace("Error reflecting string value (for TableCell):  " + e.getMessage()).Publish();
        }

        return null;
    }
}
