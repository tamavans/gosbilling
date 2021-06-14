package es.gossan.gosbilling.direccion.ge.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaBIDTO;

public class ProvinciaGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7213551461665688783L;

    /**
     * Orden en el que se muestra.
     */
    private Integer order;

    /**
     * pais.
     */
    private PaisGEDTO paisGEDTO;
    private ZonaImpositivaBIDTO zonaImpositiva;

    public ProvinciaGEDTO() {
    }

    public ProvinciaGEDTO(Long cod, String name, Integer order) {
        setId(cod);
        setName(name);
        this.order = order;
    }

    public ProvinciaGEDTO(Long cod, Long country, String name, Integer order) {
        this(cod, new PaisGEDTO(country, "", null), name, order);
    }

    public ProvinciaGEDTO(Long cod, PaisGEDTO country, String name, Integer order) {
        setId(cod);
        this.paisGEDTO = country;
        setName(name);
        this.order = order;
    }

    /**
     * @return the paisGEDTO
     */
    public PaisGEDTO getPaisGEDTO() {
        return paisGEDTO;
    }

    /**
     * @param paisGEDTO
     *            the paisGEDTO to set
     */
    public void setPaisGEDTO(PaisGEDTO paisGEDTO) {
        this.paisGEDTO = paisGEDTO;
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

    public final ZonaImpositivaBIDTO getZonaImpositiva() {
        return zonaImpositiva;
    }

    public final void setZonaImpositiva(ZonaImpositivaBIDTO zonaImpositiva) {
        this.zonaImpositiva = zonaImpositiva;
    }

}
