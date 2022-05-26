package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;

public class AbonadosServicioBIDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6371140095777862371L;

    private Long codAbonado;
    private Long codServicio;
    private Date fecDesde;
    private Date fecHasta;
    private Double numUnidades;
    private Double impServicio; // NUMBER(14,4)
    private Integer indProrrate;
    private Long numCiclosAplicarServicio;
    private Long numContadorDesc;
    private Long numContadorOrig;
    private transient Integer tipoFacturacion = null;
    private transient Date fecBaja = null;

    private Integer indTipoDescuento;
    private Double numDescuento;

    private String txtConcepto;
    private String txtDescuento;

    public AbonadosServicioBIDTO() {
    }

    public AbonadosServicioBIDTO setCodAbonadoObject(Long codAbonado) {
        this.codAbonado = codAbonado;
        return this;
    }

    /**
     * no comparamos por el código de secuencia
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null)
            return false;
        if (this == obj)
            return true;
        if (getClass() != obj.getClass())
            return false;
        final AbonadosServicioBIDTO other = (AbonadosServicioBIDTO) obj;

        if (UtilsEnum.instance.equalsObject(codAbonado, other.codAbonado)) {
            if (UtilsEnum.instance.equalsObject(codServicio, other.codServicio)) {
                if (UtilsEnum.instance.equalsObject(fecDesde, other.fecDesde)) {
                    if (UtilsEnum.instance.equalsObject(fecHasta, other.fecHasta)) {
                        if (UtilsEnum.instance.equalsObject(impServicio, other.impServicio)) {
                            if (UtilsEnum.instance.equalsObject(indProrrate, other.indProrrate)) {
                                if (UtilsEnum.instance.equalsObject(numCiclosAplicarServicio, other.numCiclosAplicarServicio)) {
                                    if (UtilsEnum.instance.equalsObject(numContadorDesc, other.numContadorDesc)) {
                                        if (UtilsEnum.instance.equalsObject(numContadorOrig, other.numContadorOrig)) {
                                            if (UtilsEnum.instance.equalsObject(numUnidades, other.numUnidades)) {
                                                if (UtilsEnum.instance.equalsObject(indTipoDescuento, other.indTipoDescuento)
                                                        || (indTipoDescuento == null && other.indTipoDescuento != null
                                                                && other.indTipoDescuento.intValue() == 0)
                                                        || (other.indTipoDescuento == null && indTipoDescuento != null
                                                                && indTipoDescuento.intValue() == 0)) {
                                                    if (UtilsEnum.instance.equalsObject(numDescuento, other.numDescuento)) {
                                                        return true;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @return the codSec
     */
    public Long getCodSec() {
        return getId();
    }

    /**
     * @return the codServicio
     */
    public Long getCodServicio() {
        return codServicio;
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @return the impServicio
     */
    public Double getImpServicio() {
        return impServicio;
    }

    /**
     * @return the indProrrate
     */
    public Integer getIndProrrate() {
        return indProrrate;
    }

    /**
     * @return the numCiclosAplicarServicio
     */
    public Long getNumCiclosAplicarServicio() {
        return numCiclosAplicarServicio;
    }

    /**
     * @return the numContadorDesc
     */
    public Long getNumContadorDesc() {
        return numContadorDesc;
    }

    /**
     * @return the numContadorOrig
     */
    public Long getNumContadorOrig() {
        return numContadorOrig;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @param codSec
     *            the codSec to set
     */
    public void setCodSec(Long codSec) {
        this.setId(codSec);
    }

    /**
     * @param codServicio
     *            the codServicio to set
     */
    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @param impServicio
     *            the impServicio to set
     */
    public void setImpServicio(Double impServicio) {
        this.impServicio = impServicio;
    }

    /**
     * @param indProrrate
     *            the indProrrate to set
     */
    public void setIndProrrate(Integer indProrrate) {
        this.indProrrate = indProrrate;
    }

    /**
     * @param numCiclosAplicarServicio
     *            the numCiclosAplicarServicio to set
     */
    public void setNumCiclosAplicarServicio(Long numCiclosAplicarServicio) {
        this.numCiclosAplicarServicio = numCiclosAplicarServicio;
    }

    /**
     * @param numContadorDesc
     *            the numContadorDesc to set
     */
    public void setNumContadorDesc(Long numContadorDesc) {
        this.numContadorDesc = numContadorDesc;
    }

    /**
     * @param numContadorOrig
     *            the numContadorOrig to set
     */
    public void setNumContadorOrig(Long numContadorOrig) {
        this.numContadorOrig = numContadorOrig;
    }

    /**
     * @return the tipoFacturacion
     */
    public int getTipoFacturacion() {
        return tipoFacturacion;
    }

    /**
     * @param tipoFacturacion
     *            the tipoFacturacion to set
     */
    public void setTipoFacturacion(int tipoFacturacion) {
        this.tipoFacturacion = tipoFacturacion;
    }

    /**
     * @param tipoFacturacion
     *            the tipoFacturacion to set
     */
    public void setTipoFacturacion(Integer tipoFacturacion) {
        this.tipoFacturacion = tipoFacturacion;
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

    public Double getNumUnidades() {
        return numUnidades;
    }

    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    public Integer getIndTipoDescuento() {
        return indTipoDescuento;
    }

    public void setIndTipoDescuento(Integer indTipoDescuento) {
        this.indTipoDescuento = indTipoDescuento;
    }

    public Double getNumDescuento() {
        return numDescuento;
    }

    public void setNumDescuento(Double numDescuento) {
        this.numDescuento = numDescuento;
    }

    public String getTxtConcepto() {
        return txtConcepto;
    }

    public void setTxtConcepto(String txtConcepto) {
        this.txtConcepto = txtConcepto;
    }

    public String getTxtDescuento() {
        return txtDescuento;
    }

    public void setTxtDescuento(String txtDescuento) {
        this.txtDescuento = txtDescuento;
    }

}