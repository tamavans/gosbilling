package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;

public class AbonadoConsumoMinimoCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -7866305761627142418L;

    private Long codCliente;
    private Long codAbonado;
    private Long codSec;
    private Date fecDesde;
    private Date fecHasta;
    private Double impMinimo;

    public AbonadoConsumoMinimoCCDTO() {
    }

    public AbonadoConsumoMinimoCCDTO(Long codAbonado) {
        this.codAbonado = codAbonado;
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
     * @return the impMinimo
     */
    public Double getImpMinimo() {
        return impMinimo;
    }

    /**
     * @param impMinimo
     *            the impMinimo to set
     */
    public void setImpMinimo(Double impMinimo) {
        this.impMinimo = impMinimo;
    }

}