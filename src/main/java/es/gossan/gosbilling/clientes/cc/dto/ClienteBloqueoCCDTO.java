package es.gossan.gosbilling.clientes.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class ClienteBloqueoCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3071402891159470973L;

    private Long codCliente;
    private Long codTipoBloqueo;
    private Date fecAlta;
    private String usuario;
    private Long codIncidencia;

    public ClienteBloqueoCCDTO() {
    }

    public ClienteBloqueoCCDTO(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codCliente
     */
    public Long getCodCliente() {
        return codCliente;
    }

    /**
     * @param codCliente
     *            the codCliente to set
     */
    public void setCodCliente(Long codCliente) {
        this.codCliente = codCliente;
    }

    /**
     * @return the codTipoBloqueo
     */
    public Long getCodTipoBloqueo() {
        return codTipoBloqueo;
    }

    /**
     * @param codTipoBloqueo
     *            the codTipoBloqueo to set
     */
    public void setCodTipoBloqueo(Long codTipoBloqueo) {
        this.codTipoBloqueo = codTipoBloqueo;
    }

    /**
     * @return the fecAlta
     */
    public Date getFecAlta() {
        return fecAlta;
    }

    /**
     * @param fecAlta
     *            the fecAlta to set
     */
    public void setFecAlta(Date fecAlta) {
        this.fecAlta = fecAlta;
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

    /**
     * @return the codIncidencia
     */
    public Long getCodIncidencia() {
        return codIncidencia;
    }

    /**
     * @param codIncidencia
     *            the codIncidencia to set
     */
    public void setCodIncidencia(Long codIncidencia) {
        this.codIncidencia = codIncidencia;
    }

}