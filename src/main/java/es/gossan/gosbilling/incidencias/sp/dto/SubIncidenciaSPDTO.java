package es.gossan.gosbilling.incidencias.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class SubIncidenciaSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1438518158569519599L;
    private Long codIncidencia;
    private Long codSubIncidencia;

    public SubIncidenciaSPDTO() {
    }

    public SubIncidenciaSPDTO(Long codInicidencia, Long codSubincidencia) {
        this.codIncidencia = codInicidencia;
        this.codSubIncidencia = codSubincidencia;
    }

    /**
     * @param codInicidencia
     *            the codInicidencia to set
     */
    public final SubIncidenciaSPDTO setCodInicidenciaObject(Long codInicidencia) {
        this.codIncidencia = codInicidencia;
        return this;
    }

    /**
     * @param codSubIncidencia
     *            the codSubIncidencia to set
     */
    public final SubIncidenciaSPDTO setCodSubIncidenciaObject(Long codSubIncidencia) {
        this.codSubIncidencia = codSubIncidencia;
        return this;
    }

    /**
     * @return the codSubIncidencia
     */
    public final Long getCodSubIncidencia() {
        return codSubIncidencia;
    }

    /**
     * @param codSubIncidencia
     *            the codSubIncidencia to set
     */
    public final void setCodSubIncidencia(Long codSubIncidencia) {
        this.codSubIncidencia = codSubIncidencia;
    }

    /**
     * @return the codIncidencia
     */
    public final Long getCodIncidencia() {
        return codIncidencia;
    }

    /**
     * @param codIncidencia
     *            the codIncidencia to set
     */
    public final void setCodIncidencia(Long codIncidencia) {
        this.codIncidencia = codIncidencia;
    }

}