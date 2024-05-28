package es.gossan.core.jsf.table;

import java.io.Serializable;

public class ColumnModel implements Serializable {

    private static final long serialVersionUID = -288095469405942095L;

    public static final String DATA_TYPE_DATE = "date";

    private String header;
    private String property;
    private String width;
    private String dataType; // "date", "string", "number", etc.

    public ColumnModel() {

    }

    public ColumnModel(String header, String property) {
        this.header = header;
        this.property = property;
    }

    public ColumnModel(String header, String property, String width) {
        this(header, property);
        this.width = width;
    }

    public ColumnModel(String header, String property, String width, String dataType) {
        this(header, property, width);
        this.setDataType(dataType);
    }

    public final String getWidth() {
        return width;
    }

    public final void setWidth(String width) {
        this.width = width;
    }

    public String getHeader() {
        return header;
    }

    public String getProperty() {
        return property;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
}