package es.gossan.gosbilling.cobros.co.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

/**
 * deudas pagadas.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CanceladoCODTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2208328625608549696L;

    // num_ejecucion --> id
    private Long codIntroCartera;
    private Long codCliente;
    private Long codAbonado;
    private Long numFacInterno;
    private Long oldNumFactInterno;
    private String numFactura;
    private Long tipDocum;
    private Long codCentremi;
    private Long codConcepto;
    private Double impDebe;
    private Double impHaber;
    private Double impSaldo;
    private Date fecEfectividad;
    private Date fecAntiguedad;
    private Date fecVencimiento;
    private Date fecPago;
    private boolean indBuscadorIntroCartera = false;
    private Long indRefinanciacion;

    public CanceladoCODTO() {
    }

    public CanceladoCODTO(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
    }

    public CanceladoCODTO setNumFacInternoObject(Long numFacInterno) {
        this.numFacInterno = numFacInterno;
        return this;
    }

    public CanceladoCODTO setNumFactInternoObject(String numFactura) {
        this.numFactura = numFactura;
        return this;
    }

    public CanceladoCODTO setIdObject(Long numEjecucion) {
        this.setId(numEjecucion);
        return this;
    }

    /**
     * @return the codIntroCartera
     */
    public Long getCodIntroCartera() {
        return codIntroCartera;
    }

    /**
     * @param codIntroCartera
     *            the codIntroCartera to set
     */
    public void setCodIntroCartera(Long codIntroCartera) {
        this.codIntroCartera = codIntroCartera;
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
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the numFacInterno
     */
    public Long getNumFacInterno() {
        return numFacInterno;
    }

    /**
     * @param numFacInterno
     *            the numFacInterno to set
     */
    public void setNumFacInterno(Long numFacInterno) {
        this.numFacInterno = numFacInterno;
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
     * @return the tipDocum
     */
    public Long getTipDocum() {
        return tipDocum;
    }

    /**
     * @param tipDocum
     *            the tipDocum to set
     */
    public void setTipDocum(Long tipDocum) {
        this.tipDocum = tipDocum;
    }

    /**
     * @return the codCentremi
     */
    public Long getCodCentremi() {
        return codCentremi;
    }

    /**
     * @param codCentremi
     *            the codCentremi to set
     */
    public void setCodCentremi(Long codCentremi) {
        this.codCentremi = codCentremi;
    }

    /**
     * @return the codConcepto
     */
    public Long getCodConcepto() {
        return codConcepto;
    }

    /**
     * @param codConcepto
     *            the codConcepto to set
     */
    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    /**
     * @return the impDebe
     */
    public Double getImpDebe() {
        return impDebe;
    }

    /**
     * @param impDebe
     *            the impDebe to set
     */
    public void setImpDebe(Double impDebe) {
        this.impDebe = impDebe;
    }

    /**
     * @return the impHaber
     */
    public Double getImpHaber() {
        return impHaber;
    }

    /**
     * @param impHaber
     *            the impHaber to set
     */
    public void setImpHaber(Double impHaber) {
        this.impHaber = impHaber;
    }

    /**
     * @return the impSaldo
     */
    public Double getImpSaldo() {
        return impSaldo;
    }

    /**
     * @param impSaldo
     *            the impSaldo to set
     */
    public void setImpSaldo(Double impSaldo) {
        this.impSaldo = impSaldo;
    }

    /**
     * @return the fecEfectividad
     */
    public Date getFecEfectividad() {
        return fecEfectividad;
    }

    /**
     * @param fecEfectividad
     *            the fecEfectividad to set
     */
    public void setFecEfectividad(Date fecEfectividad) {
        this.fecEfectividad = fecEfectividad;
    }

    /**
     * @return the fecAntiguedad
     */
    public Date getFecAntiguedad() {
        return fecAntiguedad;
    }

    /**
     * @param fecAntiguedad
     *            the fecAntiguedad to set
     */
    public void setFecAntiguedad(Date fecAntiguedad) {
        this.fecAntiguedad = fecAntiguedad;
    }

    /**
     * @return the fecVencimiento
     */
    public Date getFecVencimiento() {
        return fecVencimiento;
    }

    /**
     * @param fecVencimiento
     *            the fecVencimiento to set
     */
    public void setFecVencimiento(Date fecVencimiento) {
        this.fecVencimiento = fecVencimiento;
    }

    /**
     * @return the indBuscadorIntroCartera
     */
    public boolean isIndBuscadorIntroCartera() {
        return indBuscadorIntroCartera;
    }

    /**
     * @param indBuscadorIntroCartera
     *            the indBuscadorIntroCartera to set
     */
    public void setIndBuscadorIntroCartera(boolean indBuscadorIntroCartera) {
        this.indBuscadorIntroCartera = indBuscadorIntroCartera;
    }

    /**
     * @return the oldNumFactInterno
     */
    public Long getOldNumFactInterno() {
        return oldNumFactInterno;
    }

    /**
     * @param oldNumFactInterno
     *            the oldNumFactInterno to set
     */
    public void setOldNumFactInterno(Long oldNumFactInterno) {
        this.oldNumFactInterno = oldNumFactInterno;
    }

    /**
     * @return the fecPago
     */
    public final Date getFecPago() {
        return fecPago;
    }

    /**
     * @param fecPago
     *            the fecPago to set
     */
    public final void setFecPago(Date fecPago) {
        this.fecPago = fecPago;
    }

    /**
     * @return the indRefinanciacion
     */
    public final Long getIndRefinanciacion() {
        return indRefinanciacion;
    }

    /**
     * @param indRefinanciacion
     *            the indRefinanciacion to set
     */
    public final void setIndRefinanciacion(Long indRefinanciacion) {
        this.indRefinanciacion = indRefinanciacion;
    }

}