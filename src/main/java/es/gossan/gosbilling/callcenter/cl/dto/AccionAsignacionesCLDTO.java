package es.gossan.gosbilling.callcenter.cl.dto;

import es.gossan.core.dto.BasicDTO;

public class AccionAsignacionesCLDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2639183452235029224L;

    private Long codAccion;
    private Long codAsignacion;

    public AccionAsignacionesCLDTO() {
    }

    public AccionAsignacionesCLDTO(Long codAccion, Long codAsignacion) {
        this.codAccion = codAccion;
        this.codAsignacion = codAsignacion;
    }

    /**
     * @return the codAsistente
     */
    public final Long getCodAccion() {
        return codAccion;
    }

    /**
     * @param codAccion
     *            the codAsistente to set
     */
    public final AccionAsignacionesCLDTO setCodAccion(Long codAccion) {
        this.codAccion = codAccion;
        return this;
    }

    /**
     * @return the codAsignacion
     */
    public final Long getCodAsignacion() {
        return codAsignacion;
    }

    /**
     * @param codAsignacion
     *            the codAsignacion to set
     */
    public final AccionAsignacionesCLDTO setCodAsignacion(Long codAsignacion) {
        this.codAsignacion = codAsignacion;
        return this;
    }

}