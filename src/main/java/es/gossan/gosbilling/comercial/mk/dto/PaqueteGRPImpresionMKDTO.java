package es.gossan.gosbilling.comercial.mk.dto;

import es.gossan.core.dto.BasicDTO;

public class PaqueteGRPImpresionMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2978572146339524945L;
    private Long codPaquete;
    private Long codGRPImpresion;

    public PaqueteGRPImpresionMKDTO() {
    }

    public PaqueteGRPImpresionMKDTO(Long p, Long i) {
        this.codPaquete = p;
        this.codGRPImpresion = i;
    }

    /**
     * @return the codPaquete
     */
    public final Long getCodPaquete() {
        return codPaquete;
    }

    /**
     * @param codPaquete
     *            the codPaquete to set
     */
    public final PaqueteGRPImpresionMKDTO setCodPaquete(Long codPaquete) {
        this.codPaquete = codPaquete;
        return this;
    }

    /**
     * @return the codGRPImpresion
     */
    public final Long getCodGRPImpresion() {
        return codGRPImpresion;
    }

    /**
     * @param codGRPImpresion
     *            the codGRPImpresion to set
     */
    public final PaqueteGRPImpresionMKDTO setCodGRPImpresion(Long codGRPImpresion) {
        this.codGRPImpresion = codGRPImpresion;
        return this;
    }

}