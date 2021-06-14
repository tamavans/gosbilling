package es.gossan.gosbilling.simulacion.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class FacturaSimulacionAbonadoBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 6817893376238645091L;

    private Date fecHasta;
    private Date fecDesde;
    private Long codSec;
    private Long codAgrupaciondescuentos;
    private Long codEmpresa;
    private Long codPatrontasable;
    private Long codPaqueteservicio;
    private Long codAbonado;
    private FacturaSimulacionBIDTO factura; // Long numFactinterno;
    private String txtTerminal;

    public FacturaSimulacionAbonadoBIDTO() {
    }

    public FacturaSimulacionAbonadoBIDTO(Long id) {
        this();
        this.setFactura(new FacturaSimulacionBIDTO(id));
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the codSec
     */
    public Long getCodSec() {
        return codSec;
    }

    /**
     * @param codSec
     *            the codSec to set
     */
    public void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    /**
     * @return the codAgrupaciondescuentos
     */
    public Long getCodAgrupaciondescuentos() {
        return codAgrupaciondescuentos;
    }

    /**
     * @param codAgrupaciondescuentos
     *            the codAgrupaciondescuentos to set
     */
    public void setCodAgrupaciondescuentos(Long codAgrupaciondescuentos) {
        this.codAgrupaciondescuentos = codAgrupaciondescuentos;
    }

    /**
     * @return the codEmpresa
     */
    public Long getCodEmpresa() {
        return codEmpresa;
    }

    /**
     * @param codEmpresa
     *            the codEmpresa to set
     */
    public void setCodEmpresa(Long codEmpresa) {
        this.codEmpresa = codEmpresa;
    }

    /**
     * @return the codPatrontasable
     */
    public Long getCodPatrontasable() {
        return codPatrontasable;
    }

    /**
     * @param codPatrontasable
     *            the codPatrontasable to set
     */
    public void setCodPatrontasable(Long codPatrontasable) {
        this.codPatrontasable = codPatrontasable;
    }

    /**
     * @return the codPaqueteservicio
     */
    public Long getCodPaqueteservicio() {
        return codPaqueteservicio;
    }

    /**
     * @param codPaqueteservicio
     *            the codPaqueteservicio to set
     */
    public void setCodPaqueteservicio(Long codPaqueteservicio) {
        this.codPaqueteservicio = codPaqueteservicio;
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
     * @return the factura
     */
    public FacturaSimulacionBIDTO getFactura() {
        return factura;
    }

    /**
     * @param factura
     *            the factura to set
     */
    public void setFactura(FacturaSimulacionBIDTO factura) {
        this.factura = factura;
    }

    /**
     * @return the txtTerminal
     */
    public String getTxtTerminal() {
        return txtTerminal;
    }

    /**
     * @param txtTerminal
     *            the txtTerminal to set
     */
    public void setTxtTerminal(String txtTerminal) {
        this.txtTerminal = txtTerminal;
    }

}