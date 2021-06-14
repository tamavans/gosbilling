package es.gossan.gosbilling.incidencias.sp.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class PlantillaIncidenciaSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 9086931195337819778L;

    private PlantillaSPDTO plantilla;
    private EstadosSPDTO estado;
    private TrabajosSPDTO trabajo;
    private PrioridadesSPDTO prioridad;
    private ResultadoFinalSPDTO resultado;
    private TiposSPDTO tipo;
    private String estadoNombre;
    private String resultadoNombre;
    private String trabajoNombre;
    private String prioridadNombre;
    private String tipoNombre;

    private List<PlanIncAsignacionesSPDTO> asignaciones;

    public PlantillaIncidenciaSPDTO() {
    }

    public PlantillaIncidenciaSPDTO(PlantillaSPDTO plantilla, EstadosSPDTO estado, TrabajosSPDTO trabajo, PrioridadesSPDTO prioridad,
            ResultadoFinalSPDTO resultado) {
        setPlantilla(plantilla);
        setEstado(estado);
        setTrabajo(trabajo);
        setPrioridad(prioridad);
        setResultado(resultado);
    }

    public final PlantillaIncidenciaSPDTO setPlantillaObject(PlantillaSPDTO plantilla) {
        this.plantilla = plantilla;

        return this;
    }

    public final PlantillaSPDTO getPlantilla() {
        return plantilla;
    }

    public final EstadosSPDTO getEstado() {
        return estado;
    }

    public final TrabajosSPDTO getTrabajo() {
        return trabajo;
    }

    public final PrioridadesSPDTO getPrioridad() {
        return prioridad;
    }

    public final ResultadoFinalSPDTO getResultado() {
        return resultado;
    }

    public final void setPlantilla(PlantillaSPDTO plantilla) {
        this.plantilla = plantilla;
    }

    public final void setEstado(EstadosSPDTO estado) {
        this.estado = estado;
    }

    public final void setTrabajo(TrabajosSPDTO trabajo) {
        this.trabajo = trabajo;
    }

    public final void setPrioridad(PrioridadesSPDTO prioridad) {
        this.prioridad = prioridad;
    }

    public final void setResultado(ResultadoFinalSPDTO resultado) {
        this.resultado = resultado;
    }

    /**
     * @return the asignaciones
     */
    public final List<PlanIncAsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public final void setAsignaciones(List<PlanIncAsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    /**
     * @return the tipo
     */
    public final TiposSPDTO getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public final void setTipo(TiposSPDTO tipo) {
        this.tipo = tipo;
    }

    public final String getEstadoNombre() {
        return estadoNombre;
    }

    public final String getResultadoNombre() {
        return resultadoNombre;
    }

    public final void setEstadoNombre(String estadoNombre) {
        this.estadoNombre = estadoNombre;
    }

    public final void setResultadoNombre(String resultadoNombre) {
        this.resultadoNombre = resultadoNombre;
    }

    public final String getTrabajoNombre() {
        return trabajoNombre;
    }

    public final String getPrioridadNombre() {
        return prioridadNombre;
    }

    public final String getTipoNombre() {
        return tipoNombre;
    }

    public final void setTrabajoNombre(String trabajoNombre) {
        this.trabajoNombre = trabajoNombre;
    }

    public final void setPrioridadNombre(String prioridadNombre) {
        this.prioridadNombre = prioridadNombre;
    }

    public final void setTipoNombre(String tipoNombre) {
        this.tipoNombre = tipoNombre;
    }
}