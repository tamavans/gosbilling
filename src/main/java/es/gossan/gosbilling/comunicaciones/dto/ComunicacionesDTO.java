package es.gossan.gosbilling.comunicaciones.dto;

import es.gossan.core.dto.BasicDTO;

public class ComunicacionesDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1711277606393742056L;

    private Long codTrabajoActual; // valor usado en los procesos: avanzarIncidenciasEnBloque
    private Long codTrabajoSiguiente; // valor usado en los procesos: avanzarIncidenciasEnBloque
    private Long numdias; // valor usado en los procesos: avanzarIncidenciasEnBloque
    private Boolean bloquear; // indica que el cliente se bloqueará

    public ComunicacionesDTO() {
    }

    /**
     * @return the codTrabajoActual
     */
    public Long getCodTrabajoActual() {
        return codTrabajoActual;
    }

    /**
     * @param codTrabajoActual
     *            the codTrabajoActual to set
     */
    public void setCodTrabajoActual(Long codTrabajoActual) {
        this.codTrabajoActual = codTrabajoActual;
    }

    /**
     * @return the codTrabajoSiguiente
     */
    public Long getCodTrabajoSiguiente() {
        return codTrabajoSiguiente;
    }

    /**
     * @param codTrabajoSiguiente
     *            the codTrabajoSiguiente to set
     */
    public void setCodTrabajoSiguiente(Long codTrabajoSiguiente) {
        this.codTrabajoSiguiente = codTrabajoSiguiente;
    }

    /**
     * @return the numdias
     */
    public Long getNumdias() {
        return numdias;
    }

    /**
     * @param numdias
     *            the numdias to set
     */
    public void setNumdias(Long numdias) {
        this.numdias = numdias;
    }

    /**
     * @return the bloquear
     */
    public Boolean getBloquear() {
        return bloquear;
    }

    /**
     * @param bloquear
     *            the bloquear to set
     */
    public void setBloquear(Boolean bloquear) {
        this.bloquear = bloquear;
    }

}
