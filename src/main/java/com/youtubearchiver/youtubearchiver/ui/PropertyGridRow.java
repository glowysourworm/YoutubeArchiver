package com.youtubearchiver.youtubearchiver.ui;

public class PropertyGridRow
{
    private Class<?> fieldType;
    private String fieldName;
    private Object fieldValue;
    private int rowIndex;

    public PropertyGridRow(Class<?> fieldType, String fieldName, Object fieldValue, int rowIndex)
    {
        this.rowIndex = rowIndex;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
        this.fieldType = fieldType;
    }

    public String getFieldName()
    {
        return this.fieldName;
    }
    public Class<?> getFieldType()
    {
        return this.fieldType;
    }
    public int getRowIndex()
    {
        return this.rowIndex;
    }
    public Object getFieldValue()
    {
        return this.fieldValue;
    }
    public void setFieldValue(Object fieldValue)
    {
        this.fieldValue = fieldValue;
    }
}
