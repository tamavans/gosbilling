package es.gossan.gosbilling.simulacion.facturas.bi.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class FacturaSimulacionConceptoBIDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2346591424324153456L;

    private FacturaSimulacionBIDTO factura; // numFactinterno;

    private Date fecDesde;
    private Date fecHasta;
    private Date fecEfectividad;
    private Date fecValor;

    private Integer optTrafico;
    private Integer optAbonos;
    private Integer codProducto;
    private Integer optServicios;
    private Integer optCargos;
    private Integer indFacturable;
    private Integer indContable;
    private Integer indCobros;
    private Integer flagDto;
    private Integer indFactura;
    private Integer indDebe;
    private Integer flagImpto;
    private Integer tipDto;

    private Long codGrpservicio;
    private Long codZonaimpositiva;
    private Long codProvincia;
    private Long codConcepto2;
    private Long codTipllamada;
    private Long tipConcepto;
    private Long tipImpuesto;
    private Long codConcepto;
    private Double numUnidades;
    private Long codConceptorel;
    private Long indOrden;
    private Long indOrdenrel;
    private Long codAbonado;

    private String desConcepto;
    private String txtRelacion;
    private String txtRelacion2;

    private Double valDto;
    private Double impFacturable;
    private Double impConcepto;
    private Double prcImpuesto;
    private Double abono;

    private List<Long> listConceptos;

    public FacturaSimulacionConceptoBIDTO() {
    }

    public FacturaSimulacionConceptoBIDTO(Long id) {
        this();
        this.setFactura(new FacturaSimulacionBIDTO(id));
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
     * @return the fecValor
     */
    public Date getFecValor() {
        return fecValor;
    }

    /**
     * @param fecValor
     *            the fecValor to set
     */
    public void setFecValor(Date fecValor) {
        this.fecValor = fecValor;
    }

    /**
     * @return the optTrafico
     */
    public Integer getOptTrafico() {
        return optTrafico;
    }

    /**
     * @param optTrafico
     *            the optTrafico to set
     */
    public void setOptTrafico(Integer optTrafico) {
        this.optTrafico = optTrafico;
    }

    /**
     * @return the optAbonos
     */
    public Integer getOptAbonos() {
        return optAbonos;
    }

    /**
     * @param optAbonos
     *            the optAbonos to set
     */
    public void setOptAbonos(Integer optAbonos) {
        this.optAbonos = optAbonos;
    }

    /**
     * @return the codProducto
     */
    public Integer getCodProducto() {
        return codProducto;
    }

    /**
     * @param codProducto
     *            the codProducto to set
     */
    public void setCodProducto(Integer codProducto) {
        this.codProducto = codProducto;
    }

    /**
     * @return the optServicios
     */
    public Integer getOptServicios() {
        return optServicios;
    }

    /**
     * @param optServicios
     *            the optServicios to set
     */
    public void setOptServicios(Integer optServicios) {
        this.optServicios = optServicios;
    }

    /**
     * @return the optCargos
     */
    public Integer getOptCargos() {
        return optCargos;
    }

    /**
     * @param optCargos
     *            the optCargos to set
     */
    public void setOptCargos(Integer optCargos) {
        this.optCargos = optCargos;
    }

    /**
     * @return the indFacturable
     */
    public Integer getIndFacturable() {
        return indFacturable;
    }

    /**
     * @param indFacturable
     *            the indFacturable to set
     */
    public void setIndFacturable(Integer indFacturable) {
        this.indFacturable = indFacturable;
    }

    /**
     * @return the indContable
     */
    public Integer getIndContable() {
        return indContable;
    }

    /**
     * @param indContable
     *            the indContable to set
     */
    public void setIndContable(Integer indContable) {
        this.indContable = indContable;
    }

    /**
     * @return the indCobros
     */
    public Integer getIndCobros() {
        return indCobros;
    }

    /**
     * @param indCobros
     *            the indCobros to set
     */
    public void setIndCobros(Integer indCobros) {
        this.indCobros = indCobros;
    }

    /**
     * @return the flagDto
     */
    public Integer getFlagDto() {
        return flagDto;
    }

    /**
     * @param flagDto
     *            the flagDto to set
     */
    public void setFlagDto(Integer flagDto) {
        this.flagDto = flagDto;
    }

    /**
     * @return the indFactura
     */
    public Integer getIndFactura() {
        return indFactura;
    }

    /**
     * @param indFactura
     *            the indFactura to set
     */
    public void setIndFactura(Integer indFactura) {
        this.indFactura = indFactura;
    }

    /**
     * @return the indDebe
     */
    public Integer getIndDebe() {
        return indDebe;
    }

    /**
     * @param indDebe
     *            the indDebe to set
     */
    public void setIndDebe(Integer indDebe) {
        this.indDebe = indDebe;
    }

    /**
     * @return the flagImpto
     */
    public Integer getFlagImpto() {
        return flagImpto;
    }

    /**
     * @param flagImpto
     *            the flagImpto to set
     */
    public void setFlagImpto(Integer flagImpto) {
        this.flagImpto = flagImpto;
    }

    /**
     * @return the tipDto
     */
    public Integer getTipDto() {
        return tipDto;
    }

    /**
     * @param tipDto
     *            the tipDto to set
     */
    public void setTipDto(Integer tipDto) {
        this.tipDto = tipDto;
    }

    /**
     * @return the codGrpservicio
     */
    public Long getCodGrpservicio() {
        return codGrpservicio;
    }

    /**
     * @param codGrpservicio
     *            the codGrpservicio to set
     */
    public void setCodGrpservicio(Long codGrpservicio) {
        this.codGrpservicio = codGrpservicio;
    }

    /**
     * @return the codZonaimpositiva
     */
    public Long getCodZonaimpositiva() {
        return codZonaimpositiva;
    }

    /**
     * @param codZonaimpositiva
     *            the codZonaimpositiva to set
     */
    public void setCodZonaimpositiva(Long codZonaimpositiva) {
        this.codZonaimpositiva = codZonaimpositiva;
    }

    /**
     * @return the codProvincia
     */
    public Long getCodProvincia() {
        return codProvincia;
    }

    /**
     * @param codProvincia
     *            the codProvincia to set
     */
    public void setCodProvincia(Long codProvincia) {
        this.codProvincia = codProvincia;
    }

    /**
     * @return the codConcepto2
     */
    public Long getCodConcepto2() {
        return codConcepto2;
    }

    /**
     * @param codConcepto2
     *            the codConcepto2 to set
     */
    public void setCodConcepto2(Long codConcepto2) {
        this.codConcepto2 = codConcepto2;
    }

    /**
     * @return the codTipllamada
     */
    public Long getCodTipllamada() {
        return codTipllamada;
    }

    /**
     * @param codTipllamada
     *            the codTipllamada to set
     */
    public void setCodTipllamada(Long codTipllamada) {
        this.codTipllamada = codTipllamada;
    }

    /**
     * @return the tipConcepto
     */
    public Long getTipConcepto() {
        return tipConcepto;
    }

    /**
     * @param tipConcepto
     *            the tipConcepto to set
     */
    public void setTipConcepto(Long tipConcepto) {
        this.tipConcepto = tipConcepto;
    }

    /**
     * @return the tipImpuesto
     */
    public Long getTipImpuesto() {
        return tipImpuesto;
    }

    /**
     * @param tipImpuesto
     *            the tipImpuesto to set
     */
    public void setTipImpuesto(Long tipImpuesto) {
        this.tipImpuesto = tipImpuesto;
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
     * @return the numUnidades
     */
    public Double getNumUnidades() {
        return numUnidades;
    }

    /**
     * @param numUnidades
     *            the numUnidades to set
     */
    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    /**
     * @return the codConceptorel
     */
    public Long getCodConceptorel() {
        return codConceptorel;
    }

    /**
     * @param codConceptorel
     *            the codConceptorel to set
     */
    public void setCodConceptorel(Long codConceptorel) {
        this.codConceptorel = codConceptorel;
    }

    /**
     * @return the indOrden
     */
    public Long getIndOrden() {
        return indOrden;
    }

    /**
     * @param indOrden
     *            the indOrden to set
     */
    public void setIndOrden(Long indOrden) {
        this.indOrden = indOrden;
    }

    /**
     * @return the indOrdenrel
     */
    public Long getIndOrdenrel() {
        return indOrdenrel;
    }

    /**
     * @param indOrdenrel
     *            the indOrdenrel to set
     */
    public void setIndOrdenrel(Long indOrdenrel) {
        this.indOrdenrel = indOrdenrel;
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
     * @return the desConcepto
     */
    public String getDesConcepto() {
        return desConcepto;
    }

    /**
     * @param desConcepto
     *            the desConcepto to set
     */
    public void setDesConcepto(String desConcepto) {
        this.desConcepto = desConcepto;
    }

    /**
     * @return the txtRelacion
     */
    public String getTxtRelacion() {
        return txtRelacion;
    }

    /**
     * @param txtRelacion
     *            the txtRelacion to set
     */
    public void setTxtRelacion(String txtRelacion) {
        this.txtRelacion = txtRelacion;
    }

    /**
     * @return the txtRelacion2
     */
    public String getTxtRelacion2() {
        return txtRelacion2;
    }

    /**
     * @param txtRelacion2
     *            the txtRelacion2 to set
     */
    public void setTxtRelacion2(String txtRelacion2) {
        this.txtRelacion2 = txtRelacion2;
    }

    /**
     * @return the valDto
     */
    public Double getValDto() {
        return valDto;
    }

    /**
     * @param valDto
     *            the valDto to set
     */
    public void setValDto(Double valDto) {
        this.valDto = valDto;
    }

    /**
     * @return the impFacturable
     */
    public Double getImpFacturable() {
        return impFacturable;
    }

    /**
     * @param impFacturable
     *            the impFacturable to set
     */
    public void setImpFacturable(Double impFacturable) {
        this.impFacturable = impFacturable;
    }

    /**
     * @return the impConcepto
     */
    public Double getImpConcepto() {
        return impConcepto;
    }

    /**
     * @param impConcepto
     *            the impConcepto to set
     */
    public void setImpConcepto(Double impConcepto) {
        this.impConcepto = impConcepto;
    }

    /**
     * @return the prcImpuesto
     */
    public Double getPrcImpuesto() {
        return prcImpuesto;
    }

    /**
     * @param prcImpuesto
     *            the prcImpuesto to set
     */
    public void setPrcImpuesto(Double prcImpuesto) {
        this.prcImpuesto = prcImpuesto;
    }

    /**
     * @return the listConceptos
     */
    public List<Long> getListConceptos() {
        return listConceptos;
    }

    /**
     * @param listConceptos
     *            the listConceptos to set
     */
    public void setListConceptos(List<Long> listConceptos) {
        this.listConceptos = listConceptos;
    }

    /**
     * @return the abono
     */
    public Double getAbono() {
        return abono;
    }

    /**
     * @param abono
     *            the abono to set
     */
    public void setAbono(Double abono) {
        this.abono = abono;
    }

}