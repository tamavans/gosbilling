package es.gossan.gosbilling.cobros.co.dto;

import java.io.Serializable;
import java.util.Date;

public class CodigoBarrasDTO implements Serializable {

    /**
     * serializable
     */
    private static final long serialVersionUID = 6021077338030411822L;

    private String codigo;
    private String observaciones;
    private Date fecha;
    private String cliente;
    private String numFactura;
    private Double impFactura;

    public CodigoBarrasDTO() {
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
     * @return the observaciones
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * @param observaciones
     *            the observaciones to set
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * @return the fecha
     */
    public Date getFecha() {
        return fecha;
    }

    /**
     * @param fecha
     *            the fecha to set
     */
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    /**
     * @return the cliente
     */
    public String getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the numFactura
     */
    public String getNumFactura() {
        return numFactura;
    }

    /**
     * @param numFactura
     *            the numFactura to set
     */
    public void setNumFactura(String numFactura) {
        this.numFactura = numFactura;
    }

    /**
     * @return the impFactura
     */
    public Double getImpFactura() {
        return impFactura;
    }

    /**
     * @param impFactura
     *            the impFactura to set
     */
    public void setImpFactura(Double impFactura) {
        this.impFactura = impFactura;
    }

}
