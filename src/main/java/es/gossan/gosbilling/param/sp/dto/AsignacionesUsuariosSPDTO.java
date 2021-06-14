package es.gossan.gosbilling.param.sp.dto;

import es.gossan.core.dto.BasicDTO;

public class AsignacionesUsuariosSPDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8337377246549861145L;

    private AsignacionesSPDTO asignacion;
    private String usuario;

    public AsignacionesUsuariosSPDTO() {
    }

    public AsignacionesUsuariosSPDTO(AsignacionesSPDTO asignacion, String usuario) {
        this.asignacion = asignacion;
        this.usuario = usuario;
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

    /**
     * @return the usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * @param usuario
     *            the usuario to set
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

}
