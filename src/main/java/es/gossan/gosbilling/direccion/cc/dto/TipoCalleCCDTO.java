package es.gossan.gosbilling.direccion.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class TipoCalleCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1354801825791743338L;

    /*
     * private Long codTipoCalle; -id
     * 
     * private String txtTipoCalle; -name
     */
    private Integer orden;

    /**
     * Tipo de la calle
     */
    public TipoCalleCCDTO() {
    }

    public TipoCalleCCDTO(Integer orden) {
        this();
        setOrden(orden);
    }

    public TipoCalleCCDTO(Long id, String name) {
        setId(id);
        setName(name);
    }

    public TipoCalleCCDTO(Long id, String name, Integer orden) {
        setId(id);
        setName(name);
        this.orden = orden;
    }

    /**
     * @return the orden
     */
    public Integer getOrden() {
        return orden;
    }

    /**
     * @param orden
     *            the orden to set
     */
    public void setOrden(Integer orden) {
        this.orden = orden;
    }

}