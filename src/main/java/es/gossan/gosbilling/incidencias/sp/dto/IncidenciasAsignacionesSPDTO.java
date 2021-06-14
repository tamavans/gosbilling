package es.gossan.gosbilling.incidencias.sp.dto;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;

public class IncidenciasAsignacionesSPDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;

    private IncidenciasPasosSPDTO incidenciaPaso;
    private AsignacionesSPDTO asignacion;

    public IncidenciasAsignacionesSPDTO() {
    }

    public IncidenciasAsignacionesSPDTO(IncidenciasPasosSPDTO incidencia, AsignacionesSPDTO asig) {
        this.incidenciaPaso = incidencia;
        this.asignacion = asig;
    }

    /**
     * @return the incidenciaPaso
     */
    public IncidenciasPasosSPDTO getIncidenciaPaso() {
        return incidenciaPaso;
    }

    /**
     * @param incidenciaPaso
     *            the incidenciaPaso to set
     */
    public void setIncidenciaPaso(IncidenciasPasosSPDTO incidenciaPaso) {
        this.incidenciaPaso = incidenciaPaso;
    }

    /**
     * @return the asignacion
     */
    public AsignacionesSPDTO getAsignacion() {
        return asignacion;
    }

    /**
     * @param asignacion
     *            the asignacion to set
     */
    public void setAsignacion(AsignacionesSPDTO asignacion) {
        this.asignacion = asignacion;
    }

}