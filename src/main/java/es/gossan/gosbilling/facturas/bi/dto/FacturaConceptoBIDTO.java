package es.gossan.gosbilling.facturas.bi.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class FacturaConceptoBIDTO extends BasicDTO {

    /**
     * Serial uid
     */
    private static final long serialVersionUID = 4691316371767390564L;

    private Date fecEfectividad;
    private Date fecSistema;
    private Date fecValor;
    private Date fecDesde;
    private Date fecHasta;
    private Integer indDebe;
    private Integer optTrafico;
    private Integer optAbonos;
    private Integer optServicios;
    private Integer optCargos;
    private Integer indContable;
    private Integer indCobros;
    private Integer indFactura;
    private Integer flagImpto;
    private Integer tipDto;
    private Integer flagDto;
    private Integer indFacturable;
    private Integer codProducto;
    private Long codProvincia;
    private FacturaBIDTO factura; // numFactinterno;
    private Long codGrpservicio;
    private Long codZonaimpositiva;
    private Double valDto;
    private Double impFacturable;
    private Double impConcepto;
    private Long codTipllamada;
    private Long tipImpuesto;
    private Long tipConcepto;
    private Long codConceptorel;
    private Long codConcepto;
    private Double numUnidades;
    private Double prcImpuesto;
    private Long indOrdenrel;
    private Long indOrden;
    private Long indOrdenNuevo; // se usa para actualizar con un nuevo id
    private Long codAbonado;
    private String desConcepto;
    private String nomUsuarora;
    private String txtRelacion;
    private String txtRelacion2;
    private Double abono;
    private Long codAbonadoServicio;
    private Long codAbonadoServicioSec;

    private List<Long> listConceptos;

    public FacturaConceptoBIDTO() {
        txtRelacion2 = null;
    }

    public FacturaConceptoBIDTO(Long id) {
        this();
        this.setFactura(new FacturaBIDTO(id));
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
     * @return the fecSistema
     */
    public Date getFecSistema() {
        return fecSistema;
    }

    /**
     * @param fecSistema
     *            the fecSistema to set
     */
    public void setFecSistema(Date fecSistema) {
        this.fecSistema = fecSistema;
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
     * @return the nomUsuarora
     */
    public String getNomUsuarora() {
        return nomUsuarora;
    }

    /**
     * @param nomUsuarora
     *            the nomUsuarora to set
     */
    public void setNomUsuarora(String nomUsuarora) {
        this.nomUsuarora = nomUsuarora;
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
     * @return the factura
     */
    public FacturaBIDTO getFactura() {
        return factura;
    }

    /**
     * @param factura
     *            the factura to set
     */
    public void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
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

    /**
     * @return the indOrdenNuevo
     */
    public Long getIndOrdenNuevo() {
        return indOrdenNuevo;
    }

    /**
     * @param indOrdenNuevo
     *            the indOrdenNuevo to set
     */
    public void setIndOrdenNuevo(Long indOrdenNuevo) {
        this.indOrdenNuevo = indOrdenNuevo;
    }

    /**
     * @return the txtRelacion2
     */
    public final String getTxtRelacion2() {
        return txtRelacion2;
    }

    /**
     * @param txtRelacion2
     *            the txtRelacion2 to set
     */
    public final void setTxtRelacion2(String txtRelacion2) {
        this.txtRelacion2 = txtRelacion2;
    }

    public Long getCodAbonadoServicio() {
        return codAbonadoServicio;
    }

    public void setCodAbonadoServicio(Long codAbonadoServicio) {
        this.codAbonadoServicio = codAbonadoServicio;
    }

    public Long getCodAbonadoServicioSec() {
        return codAbonadoServicioSec;
    }

    public void setCodAbonadoServicioSec(Long codAbonadoServicioSec) {
        this.codAbonadoServicioSec = codAbonadoServicioSec;
    }

}