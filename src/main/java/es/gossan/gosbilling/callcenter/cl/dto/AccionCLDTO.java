package es.gossan.gosbilling.callcenter.cl.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class AccionCLDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8892559254271337056L;

    private PantallaCLDTO pantallaCLDTO; // pantalla a la que pertenece la acción.
    private Integer indTexto;
    private String txtNombre;
    private transient String txtValor; // solo lo usamos para la pantalla
    private PantallaCLDTO siguientePantalla; // pantalla de desitno.
    private List<AccionAsignacionesCLDTO> asignaciones;

    public AccionCLDTO() {

    }

    public AccionCLDTO(PantallaCLDTO pantalla) {
        this(pantalla, null, null);
    }

    public AccionCLDTO(PantallaCLDTO pantallaCLDTO, Integer indTexto, String txtNombre) {
        this.pantallaCLDTO = pantallaCLDTO;
        this.indTexto = indTexto;
        this.txtNombre = txtNombre;
    }

    public final PantallaCLDTO getPantallaCLDTO() {
        return pantallaCLDTO;
    }

    public final void setPantallaCLDTO(PantallaCLDTO pantallaCLDTO) {
        this.pantallaCLDTO = pantallaCLDTO;
    }

    public final Integer getIndTexto() {
        return indTexto;
    }

    public final void setIndTexto(Integer indTexto) {
        this.indTexto = indTexto;
    }

    public final String getTxtNombre() {
        return txtNombre;
    }

    public final void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    /**
     * @return the txtValor
     */
    public final String getTxtValor() {
        return txtValor;
    }

    /**
     * @param txtValor
     *            the txtValor to set
     */
    public final void setTxtValor(String txtValor) {
        this.txtValor = txtValor;
    }

    /**
     * @return the siguientePantalla
     */
    public final PantallaCLDTO getSiguientePantalla() {
        return siguientePantalla;
    }

    /**
     * @param siguientePantalla
     *            the siguientePantalla to set
     */
    public final void setSiguientePantalla(PantallaCLDTO siguientePantalla) {
        this.siguientePantalla = siguientePantalla;
    }

    public final List<AccionAsignacionesCLDTO> getAsignaciones() {
        return asignaciones;
    }

    public final void setAsignaciones(List<AccionAsignacionesCLDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }
}