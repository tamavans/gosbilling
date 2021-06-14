package es.gossan.gosbilling.param.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class GRPImpresionDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6231291610349413855L;

    /**
     * Orden en el que se muestra.
     */
    private Integer order;

    /**
     * xdefecto
     */
    public GRPImpresionDTO() {

    }

    public GRPImpresionDTO(Long id) {
        setId(id);
    }

    /**
     * mapeo mybatis
     * 
     * @param cod
     * @param name
     * @param order
     */
    public GRPImpresionDTO(Long cod, String name, Integer order) {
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
