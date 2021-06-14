package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class GenPeriodoDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7629964495689872433L;

    private Date fechaDesde;
    private Date fechaDesdeFacturacion;
    private Date fechaDesdeMovil;
    private Date fechaDesdeTrafico;
    private Date fechaHasta;
    private Integer intervalos;
    private Integer diasVencimiento;
    private CiclosBIDTO ciclo;
    private boolean limite; // true fecha Hasta, false intervalo

    public GenPeriodoDTO() {
        limite = true;
    }

    /**
     * @return the ciclo
     */
    public CiclosBIDTO getCiclo() {
        return ciclo;
    }

    /**
     * @param ciclo
     *            the ciclo to set
     */
    public void setCiclo(CiclosBIDTO ciclo) {
        this.ciclo = ciclo;
    }

    /**
     * @return the fechaDesde
     */
    public Date getFechaDesde() {
        return fechaDesde;
    }

    /**
     * @param fechaDesde
     *            the fechaDesde to set
     */
    public void setFechaDesde(Date fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    /**
     * @return the fechaHasta
     */
    public Date getFechaHasta() {
        return fechaHasta;
    }

    /**
     * @param fechaHasta
     *            the fechaHasta to set
     */
    public void setFechaHasta(Date fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    /**
     * @return the intervalos
     */
    public Integer getIntervalos() {
        return intervalos;
    }

    /**
     * @param intervalos
     *            the intervalos to set
     */
    public void setIntervalos(Integer intervalos) {
        this.intervalos = intervalos;
    }

    /**
     * @return the diasVencimiento
     */
    public Integer getDiasVencimiento() {
        return diasVencimiento;
    }

    /**
     * @param diasVencimiento
     *            the diasVencimiento to set
     */
    public void setDiasVencimiento(Integer diasVencimiento) {
        this.diasVencimiento = diasVencimiento;
    }

    /**
     * @return the limite
     */
    public boolean isLimite() {
        return limite;
    }

    /**
     * @param limite
     *            the limite to set
     */
    public void setLimite(boolean limite) {
        this.limite = limite;
    }

    public Date getFechaDesdeFacturacion() {
        return fechaDesdeFacturacion;
    }

    public void setFechaDesdeFacturacion(Date fechaDesdeFacturacion) {
        this.fechaDesdeFacturacion = fechaDesdeFacturacion;
    }

    public Date getFechaDesdeMovil() {
        return fechaDesdeMovil;
    }

    public void setFechaDesdeMovil(Date fechaDesdeMovil) {
        this.fechaDesdeMovil = fechaDesdeMovil;
    }

    public Date getFechaDesdeTrafico() {
        return fechaDesdeTrafico;
    }

    public void setFechaDesdeTrafico(Date fechaDesdeTrafico) {
        this.fechaDesdeTrafico = fechaDesdeTrafico;
    }

}
