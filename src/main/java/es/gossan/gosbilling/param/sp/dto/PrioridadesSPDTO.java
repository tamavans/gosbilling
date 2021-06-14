package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class PrioridadesSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2186032183076944557L;

    /**
     * Orden en el que se muestra.
     */
    private Integer order;

    /**
     * xdefecto
     */
    public PrioridadesSPDTO() {
    }

    public PrioridadesSPDTO(Long cod) {
        this(cod, null, null);
    }

    /**
     * mapeo mybatis
     * 
     * @param cod
     * @param name
     * @param order
     */
    public PrioridadesSPDTO(Long cod, String name, Integer order) {
        setId(cod);
        setName(name);
        this.order = order;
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
}
