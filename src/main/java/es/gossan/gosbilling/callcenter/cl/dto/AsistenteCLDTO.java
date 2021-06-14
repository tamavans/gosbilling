package es.gossan.gosbilling.callcenter.cl.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class AsistenteCLDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 8172612013982325037L;

    private String txtNombre;
    private PantallaCLDTO pantallaInicioCLDTO;
    private long incResultado;
    private long incTrabajo;
    private long incPrioridad;
    private List<AsistenteAsignacionesCLDTO> asignaciones;
    private String pantallaTxtNombre;
    private long incTipo;

    public AsistenteCLDTO() {
    }

    public AsistenteCLDTO(Long id) {
        super.setId(id);
    }

    public AsistenteCLDTO(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    public AsistenteCLDTO(String txtNombre, PantallaCLDTO pantallaInicioCLDTO) {
        this.txtNombre = txtNombre;
        this.pantallaInicioCLDTO = pantallaInicioCLDTO;
    }

    public final String getTxtNombre() {
        return txtNombre;
    }

    public final void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    public final PantallaCLDTO getPantallaInicioCLDTO() {
        return pantallaInicioCLDTO;
    }

    public final void setPantallaInicioCLDTO(PantallaCLDTO pantallaInicioCLDTO) {
        this.pantallaInicioCLDTO = pantallaInicioCLDTO;
    }

    public final long getIncResultado() {
        return incResultado;
    }

    public final void setIncResultado(long incResultado) {
        this.incResultado = incResultado;
    }

    public final long getIncTrabajo() {
        return incTrabajo;
    }

    public final void setIncTrabajo(long incTrabajo) {
        this.incTrabajo = incTrabajo;
    }

    public final long getIncPrioridad() {
        return incPrioridad;
    }

    public final void setIncPrioridad(long incPrioridad) {
        this.incPrioridad = incPrioridad;
    }

    /**
     * @return the asignaciones
     */
    public final List<AsistenteAsignacionesCLDTO> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public final void setAsignaciones(List<AsistenteAsignacionesCLDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    public String getPantallaTxtNombre() {
        return pantallaTxtNombre;
    }

    public void setPantallaTxtNombre(String pantallaTxtNombre) {
        this.pantallaTxtNombre = pantallaTxtNombre;
    }

    public final long getIncTipo() {
        return incTipo;
    }

    public final void setIncTipo(long incTipo) {
        this.incTipo = incTipo;
    }
}