package es.gossan.gosbilling.facturas.bi.dto;

import java.io.InputStream;
import java.io.Serializable;
import java.util.Date;

public class GenCSBSEPADTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3809061159038446647L;

    private Integer tipoFichero;
    private Date fechaDevolucion;
    private InputStream is;
    private String fileName;
    private Boolean validarCodigoRemesa;
    private Boolean validarReferenciaSEPA;
    private Long cuentaContable;

    public GenCSBSEPADTO() {
    }

    /**
     * @return the is
     */
    public InputStream getIs() {
        return is;
    }

    /**
     * @param is
     *            the is to set
     */
    public void setIs(InputStream is) {
        this.is = is;
    }

    /**
     * @return the fileName
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * @param fileName
     *            the fileName to set
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * @return the fechaDevolucion
     */
    public Date getFechaDevolucion() {
        return fechaDevolucion;
    }

    /**
     * @param fechaDevolucion
     *            the fechaDevolucion to set
     */
    public void setFechaDevolucion(Date fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public Integer getTipoFichero() {
        return tipoFichero;
    }

    public void setTipoFichero(Integer tipoFichero) {
        this.tipoFichero = tipoFichero;
    }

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

    public Long getCuentaContable() {
        return cuentaContable;
    }

    public void setCuentaContable(Long cuentaContable) {
        this.cuentaContable = cuentaContable;
    }

}
