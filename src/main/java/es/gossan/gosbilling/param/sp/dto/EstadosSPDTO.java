package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class EstadosSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1322878177073283849L;

    /**
     * Orden en el que se muestra.
     */
    private Integer order;

    private String color;

    /**
     * xdefecto
     */
    public EstadosSPDTO() {
    }

    /**
     * xdefecto
     */
    public EstadosSPDTO(Long id) {
        setId(id);
    }

    /**
     * mapeo mybatis
     * 
     * @param cod
     * @param name
     * @param order
     */
    public EstadosSPDTO(Long cod, String name, Integer order) {
        setId(cod);
        setName(name);
        this.order = order;
    }

    public EstadosSPDTO(Long cod, String name, Integer order, String color) {
        setId(cod);
        setName(name);
        this.order = order;
        this.color = color;
    }

    /**
     * @return the order
     */
    public Integer getOrder() {
        return order;
    }

    /**
     * @param order
     *            the order to set
     */
    public void setOrder(Integer order) {
        this.order = order;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

}
