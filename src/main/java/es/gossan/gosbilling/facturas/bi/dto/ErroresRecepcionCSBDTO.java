package es.gossan.gosbilling.facturas.bi.dto;

import java.io.Serializable;

public class ErroresRecepcionCSBDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2478290261891233285L;

    private String nombre;
    private String codigo;
    private String detalleError;

    public ErroresRecepcionCSBDTO() {
    }

    /**
     * @return the nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @param nombre
     *            the nombre to set
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return the codigo
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * @param codigo
     *            the codigo to set
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * @return the detalleError
     */
    public String getDetalleError() {
        return detalleError;
    }

    /**
     * @param detalleError
     *            the detalleError to set
     */
    public void setDetalleError(String detalleError) {
        this.detalleError = detalleError;
    }

}
