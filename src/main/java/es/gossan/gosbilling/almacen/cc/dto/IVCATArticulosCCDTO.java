package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class IVCATArticulosCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6557763645979398500L;

    private Integer indOrden;

    public IVCATArticulosCCDTO() {
    }

    public IVCATArticulosCCDTO(Long id) {
        setId(id);
    }

    /**
     * @return the indOrden
     */
    public Integer getIndOrden() {
        return indOrden;
    }

    /**
     * @param indOrden
     *            the indOrden to set
     */
    public void setIndOrden(Integer indOrden) {
        this.indOrden = indOrden;
    }

}
