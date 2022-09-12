package es.gossan.core.jsf.table;

import java.io.Serializable;

public class ColumnModel implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -288095469405942095L;

    private String header;
    private String property;
    public String width;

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
}