package es.gossan.gosbilling.cajas.co.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class CajasCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7166515510416811856L;

    // id --> COD_CAJA NUMBER(10,0)
    // name --> TXT_NOMBRE VARCHAR2(100 BYTE)
    // descripcion --> TXT_DESCRIPCION VARCHAR2(500 BYTE)
    private Date fecCreacion; // FEC_CREACION DATE
    private Date fecBaja; // FEC_BAJA DATE
    private Integer indDefecto; // IND_DEFECTO NUMBER(3,0)
    private String txtUsuarioAlta;
    private String txtUsuarioModif;
    private String txtUsuarioBaja;
    private List<CajasUsuariosCODTO> cajasUsuarios;
    private CabecerasCajaCODTO cabecera; // cabecera de trabajo.
    private String txtUsuario; // usuario asociado a una caja
    private Long codCtaContable;

    // private List<CabecerasCajaCODTO> cabeceras;

    /**
     * @return the txtUsuario
     */
    public String getTxtUsuario() {
        return txtUsuario;
    }

    /**
     * @param txtUsuario
     *            the txtUsuario to set
     */
    public void setTxtUsuario(String txtUsuario) {
        this.txtUsuario = txtUsuario;
    }

    public CajasCODTO() {
    }

    public CajasCODTO(Long id) {
        setId(id);
    }

    /**
     * @return the fecCreacion
     */
    public Date getFecCreacion() {
        return fecCreacion;
    }

    /**
     * @param fecCreacion
     *            the fecCreacion to set
     */
    public void setFecCreacion(Date fecCreacion) {
        this.fecCreacion = fecCreacion;
    }

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @return the indDefecto
     */
    public Integer getIndDefecto() {
        return indDefecto;
    }

    /**
     * @param indDefecto
     *            the indDefecto to set
     */
    public void setIndDefecto(Integer indDefecto) {
        this.indDefecto = indDefecto;
    }

    /**
     * @return the txtUsuarioAlta
     */
    public String getTxtUsuarioAlta() {
        return txtUsuarioAlta;
    }

    /**
     * @param txtUsuarioAlta
     *            the txtUsuarioAlta to set
     */
    public void setTxtUsuarioAlta(String txtUsuarioAlta) {
        this.txtUsuarioAlta = txtUsuarioAlta;
    }

    /**
     * @return the txtUsuarioModif
     */
    public String getTxtUsuarioModif() {
        return txtUsuarioModif;
    }

    /**
     * @param txtUsuarioModif
     *            the txtUsuarioModif to set
     */
    public void setTxtUsuarioModif(String txtUsuarioModif) {
        this.txtUsuarioModif = txtUsuarioModif;
    }

    /**
     * @return the txtUsuarioBaja
     */
    public String getTxtUsuarioBaja() {
        return txtUsuarioBaja;
    }

    /**
     * @param txtUsuarioBaja
     *            the txtUsuarioBaja to set
     */
    public void setTxtUsuarioBaja(String txtUsuarioBaja) {
        this.txtUsuarioBaja = txtUsuarioBaja;
    }

    /**
     * @return the cajasUsuarios
     */
    public List<CajasUsuariosCODTO> getCajasUsuarios() {
        return cajasUsuarios;
    }

    /**
     * @param cajasUsuarios
     *            the cajasUsuarios to set
     */
    public void setCajasUsuarios(List<CajasUsuariosCODTO> cajasUsuarios) {
        this.cajasUsuarios = cajasUsuarios;
    }

    /**
     * @return the cabecera
     */
    public CabecerasCajaCODTO getCabecera() {
        return cabecera;
    }

    /**
     * @param cabecera
     *            the cabecera to set
     */
    public void setCabecera(CabecerasCajaCODTO cabecera) {
        this.cabecera = cabecera;
    }

    public Long getCodCtaContable() {
        return codCtaContable;
    }

    public void setCodCtaContable(Long codCtaContable) {
        this.codCtaContable = codCtaContable;
    }

}