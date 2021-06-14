package es.gossan.gosbilling.incidencias.sp.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

public class PlanIncAsignacionesSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8328618924596396101L;

    private AsignacionesSPDTO asignacion;
    private Long codPlantillaIncidencia;

    public PlanIncAsignacionesSPDTO() {
    }

    public PlanIncAsignacionesSPDTO setCodPlantillaIncidenciaObject(Long codPlantillaIncidencia) {
        this.codPlantillaIncidencia = codPlantillaIncidencia;

        return this;
    }

    public final PlanIncAsignacionesSPDTO setAsignacionObject(AsignacionesSPDTO asignacion) {
        this.asignacion = asignacion;

        return this;
    }

    public final Long getCodPlantillaIncidencia() {
        return codPlantillaIncidencia;
    }

    public final void setCodPlantillaIncidencia(Long codPlantillaIncidencia) {
        this.codPlantillaIncidencia = codPlantillaIncidencia;
    }

    /**
     * @return the asignacion
     */
    public final AsignacionesSPDTO getAsignacion() {
        return asignacion;
    }

    /**
     * @param asignacion
     *            the asignacion to set
     */
    public final void setAsignacion(AsignacionesSPDTO asignacion) {
        this.asignacion = asignacion;
    }

}