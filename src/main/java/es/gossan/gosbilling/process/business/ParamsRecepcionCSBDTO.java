package es.gossan.gosbilling.process.business;

import java.io.Serializable;
import java.util.Date;

public class ParamsRecepcionCSBDTO implements Serializable {

    private static final long serialVersionUID = -7139802541026251775L;

    private Boolean validarCodigoRemesa;
    private Boolean validarReferenciaSEPA;
    private String mailUsuario;
    private String url;
    private Date fecha;
    private Integer tipo;
    private Long cuentaContable;

    public Boolean getValidarCodigoRemesa() {
        return validarCodigoRemesa;
    }

    public void setValidarCodigoRemesa(Boolean validarCodigoRemesa) {
        this.validarCodigoRemesa = validarCodigoRemesa;
    }

    public Boolean getValidarReferenciaSEPA() {
        return validarReferenciaSEPA;
    }

    public void setValidarReferenciaSEPA(Boolean validarReferenciaSEPA) {
        this.validarReferenciaSEPA = validarReferenciaSEPA;
    }

    public String getMailUsuario() {
        return mailUsuario;
    }

    public void setMailUsuario(String mailUsuario) {
        this.mailUsuario = mailUsuario;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }

    public Long getCuentaContable() {
        return cuentaContable;
    }

    public void setCuentaContable(Long cuentaContable) {
        this.cuentaContable = cuentaContable;
    }

}