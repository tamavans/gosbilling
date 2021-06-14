/**
 * 
 */
package es.gossan.gosbilling.comercial.mk.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class AgrupacionesMKDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8488913865455878546L;

    /**
     * COD_AGRUPACION --> id
     * 
     * TXT_AGRUPACION --> name
     */

    private String indTipoRef;

    // filtro por codigo de paquete.
    private Long codPaquete;
    private Long notCodPaquete; // q no pertenecen
    private Long inCodPaquete; // q pertenecen al paquete

    private List<AgrupacionesDescuentosMKDTO> descuentos;

    /**
     * @return the descuentos
     */
    public List<AgrupacionesDescuentosMKDTO> getDescuentos() {
        return descuentos;
    }

    /**
     * @param descuentos
     *            the descuentos to set
     */
    public void setDescuentos(List<AgrupacionesDescuentosMKDTO> descuentos) {
        this.descuentos = descuentos;
    }

    public AgrupacionesMKDTO() {
    }

    public AgrupacionesMKDTO(Long id, String name) {
        this(id, name, null);
    }

    public AgrupacionesMKDTO(Long id, String name, String tipo) {
        super.setId(id);
        super.setName(name);
        this.indTipoRef = tipo;
    }

    /**
     * @return the indTipoRef
     */
    public String getIndTipoRef() {
        return indTipoRef;
    }

    /**
     * @return the codPaquete
     */
    public Long getCodPaquete() {
        return codPaquete;
    }

    /**
     * @param codPaquete
     *            the codPaquete to set
     */
    public void setCodPaquete(Long codPaquete) {
        this.codPaquete = codPaquete;
    }

    /**
     * @param indTipoRef
     *            the indTipoRef to set
     */
    public void setIndTipoRef(String indTipoRef) {
        this.indTipoRef = indTipoRef;
    }

    /**
     * @return the notCodPaquete
     */
    public Long getNotCodPaquete() {
        return notCodPaquete;
    }

    /**
     * @param notCodPaquete
     *            the notCodPaquete to set
     */
    public void setNotCodPaquete(Long notCodPaquete) {
        this.notCodPaquete = notCodPaquete;
    }

    /**
     * @return the inCodPaquete
     */
    public Long getInCodPaquete() {
        return inCodPaquete;
    }

    /**
     * @param inCodPaquete
     *            the inCodPaquete to set
     */
    public void setInCodPaquete(Long inCodPaquete) {
        this.inCodPaquete = inCodPaquete;
    }

}
