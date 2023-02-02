package es.gossan.core.dto;

import java.io.Serializable;

public class ItemDTO<V> implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 6928385997830441692L;
    private V value;
    private String label;

    public ItemDTO() {

    }

    public ItemDTO(V value, String label) {
        this.value = value;
        this.label = label;
    }

    public V getValue() {
        return value;
    }

    public void setValue(V value) {
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

}
