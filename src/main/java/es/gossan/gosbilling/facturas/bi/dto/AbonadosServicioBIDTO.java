package es.gossan.gosbilling.facturas.bi.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.UtilsEnum;

public class AbonadosServicioBIDTO extends BasicDTO {

    private static final long serialVersionUID = 6371140095777862371L;

    private Long codAbonado;
    private Long codServicio;
    private Date fecDesde;
    private Date fecHasta;
    private Double numUnidades;
    private Double impServicio;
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
        // No hacemos nada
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

    public String toString() {
        StringBuilder sbuild = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        if (codAbonado != null)
            sbuild.append("#codAbonado:").append(codAbonado);

        if (codServicio != null)
            sbuild.append("#codServicio:").append(codServicio);

        if (fecDesde != null)
            sbuild.append("#fecDesde:").append(sdf.format(fecDesde));

        if (fecHasta != null)
            sbuild.append("#fecHasta:").append(sdf.format(fecHasta));

        if (this.numUnidades != null)
            sbuild.append("#numUnidades:").append(numUnidades);

        if (this.impServicio != null)
            sbuild.append("#impServicio:").append(impServicio);

        if (this.indProrrate != null)
            sbuild.append("#indProrrate:").append(indProrrate);

        if (numCiclosAplicarServicio != null)
            sbuild.append("#numCiclosAplicarServicio:").append(numCiclosAplicarServicio);

        if (numDescuento != null)
            sbuild.append("#numDescuento:").append(numDescuento);

        if (numContadorOrig != null)
            sbuild.append("#numContadorOrig:").append(numContadorOrig);

        if (tipoFacturacion != null)
            sbuild.append("#tipoFacturacion:").append(tipoFacturacion);

        if (fecBaja != null)
            sbuild.append("#fecBaja:").append(sdf.format(fecBaja));

        if (indTipoDescuento != null)
            sbuild.append("#indTipoDescuento:").append(indTipoDescuento);

        if (numDescuento != null)
            sbuild.append("#numDescuento:").append(numDescuento);

        if (txtConcepto != null)
            sbuild.append("#txtConcepto:").append(txtConcepto);

        if (txtDescuento != null)
            sbuild.append("#txtConcepto:").append(txtDescuento);

        return sbuild.toString();
    }

    public Long getCodAbonado() {
        return codAbonado;
    }

    public Long getCodSec() {
        return getId();
    }

    public Long getCodServicio() {
        return codServicio;
    }

    public Date getFecDesde() {
        return fecDesde;
    }

    public Date getFecHasta() {
        return fecHasta;
    }

    public Double getImpServicio() {
        return impServicio;
    }

    public Integer getIndProrrate() {
        return indProrrate;
    }

    public Long getNumCiclosAplicarServicio() {
        return numCiclosAplicarServicio;
    }

    public Long getNumContadorDesc() {
        return numContadorDesc;
    }

    public Long getNumContadorOrig() {
        return numContadorOrig;
    }

    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    public void setCodSec(Long codSec) {
        this.setId(codSec);
    }

    public void setCodServicio(Long codServicio) {
        this.codServicio = codServicio;
    }

    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    public void setImpServicio(Double impServicio) {
        this.impServicio = impServicio;
    }

    public void setIndProrrate(Integer indProrrate) {
        this.indProrrate = indProrrate;
    }

    public void setNumCiclosAplicarServicio(Long numCiclosAplicarServicio) {
        this.numCiclosAplicarServicio = numCiclosAplicarServicio;
    }

    public void setNumContadorDesc(Long numContadorDesc) {
        this.numContadorDesc = numContadorDesc;
    }

    public void setNumContadorOrig(Long numContadorOrig) {
        this.numContadorOrig = numContadorOrig;
    }

    public int getTipoFacturacion() {
        return tipoFacturacion;
    }

    public void setTipoFacturacion(int tipoFacturacion) {
        this.tipoFacturacion = tipoFacturacion;
    }

    public void setTipoFacturacion(Integer tipoFacturacion) {
        this.tipoFacturacion = tipoFacturacion;
    }

    public Date getFecBaja() {
        return fecBaja;
    }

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