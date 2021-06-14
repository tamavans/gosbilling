package es.gossan.gosbilling.callcenter.cl.dto;

import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class PantallaCLDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -3446126433136353327L;

    private String txtNombre;
    private String txtComunicacion;
    private String url;
    private PantallaCLDTO siguientePantallaCLDTO;
    private List<AccionCLDTO> acciones;
    private Integer indURLAlea;
    private Long codAsistente;

    public PantallaCLDTO() {
    }

    public PantallaCLDTO(Long id) {
        super.setId(id);
    }

    public PantallaCLDTO setCodAsistenteObject(Long codAsistente) {
        this.codAsistente = codAsistente;
        return this;
    }

    public final String getTxtNombre() {
        return txtNombre;
    }

    public final void setTxtNombre(String txtNombre) {
        this.txtNombre = txtNombre;
    }

    public final String getUrl() {
        return url;
    }

    public final void setUrl(String url) {
        this.url = url;
    }

    public final PantallaCLDTO getSiguientePantallaCLDTO() {
        return siguientePantallaCLDTO;
    }

    public final void setSiguientePantallaCLDTO(PantallaCLDTO siguientePantallaCLDTO) {
        this.siguientePantallaCLDTO = siguientePantallaCLDTO;
    }

    /**
     * @return the acciones
     */
    public final List<AccionCLDTO> getAcciones() {
        return acciones;
    }

    /**
     * @param acciones
     *            the acciones to set
     */
    public final void setAcciones(List<AccionCLDTO> acciones) {
        this.acciones = acciones;
    }

    /**
     * @return the indURLAlea
     */
    public final Integer getIndURLAlea() {
        return indURLAlea;
    }

    /**
     * @param indURLAlea
     *            the indURLAlea to set
     */
    public final void setIndURLAlea(Integer indURLAlea) {
        this.indURLAlea = indURLAlea;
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

    public String getTxtComunicacion() {
        return txtComunicacion;
    }

    public void setTxtComunicacion(String txtComunicacion) {
        this.txtComunicacion = txtComunicacion;
    }

}