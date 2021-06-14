package es.gossan.gosbilling.direccion.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class PaisGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2146287182097376622L;

    public static final long SPAIN = 340l;

    private Integer order;

    private String codIso;

    public PaisGEDTO() {
    }

    public PaisGEDTO(Long cod) {
        this(cod, null, null);
    }

    public PaisGEDTO(Long cod, String name, Integer order) {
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

    public String getCodIso() {
        return codIso;
    }

    public void setCodIso(String codIso) {
        this.codIso = codIso;
    }

}
