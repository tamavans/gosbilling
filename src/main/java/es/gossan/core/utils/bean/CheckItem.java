package es.gossan.core.utils.bean;

import java.io.Serializable;

public class CheckItem implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6841442113194757570L;

    private Long id;
    private String name;
    private String label;

    private Boolean selected;

    public CheckItem() {
    }

    public CheckItem(Long id, String name, String label, Boolean selected) {
        this.id = id;
        this.name = name;
        this.selected = selected;
        this.label = label;
    }

    /**
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * @param label
     *            the label to set
     */
    public void setLabel(String label) {
        this.label = label;
    }

    /**
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     *            the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name
     *            the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the selected
     */
    public Boolean getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(Boolean selected) {
        this.selected = selected;
    }
}
