package es.gossan.gosbilling.callcenter.cl.dto;

import es.gossan.core.dto.BasicDTO;

public class AsistenteAsignacionesCLDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2639183452235029224L;

    private Long codAsistente;
    private Long codAsignacion;

    public AsistenteAsignacionesCLDTO() {
    }

    public AsistenteAsignacionesCLDTO(Long codAsistente, Long codAsignacion) {
        this.codAsistente = codAsistente;
        this.codAsignacion = codAsignacion;
    }

    /**
     * @return the codAsistente
     */
    public final Long getCodAsistente() {
        return codAsistente;
    }

    /**
     * @param codAsistente
     *            the codAsistente to set
     */
    public final void setCodAsistente(Long codAsistente) {
        this.codAsistente = codAsistente;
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
    public final void setCodAsignacion(Long codAsignacion) {
        this.codAsignacion = codAsignacion;
    }

}