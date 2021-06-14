package es.gossan.gosbilling.comercial.mk.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class ServiciosMKDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7937498037829169493L;

    /**
     * 
     * id --> COD_SERVICIO No NUMBER(10,0)
     * 
     * name --> TXT_SERVICIO No VARCHAR2(100 BYTE)
     */

    private String oldName;
    private ConceptosBIDTO conceptoCargo;
    private ConceptosBIDTO conceptoCargoDevolucion;
    private ConceptosBIDTO conceptoDescuento;
    private ConceptosBIDTO conceptoDescuentoDevolucion;

    private Integer indFacturacion; // modo facturacion inicial o periodica: 0 - Facturacion Inicial; 1 - Facturacion Periodico

    private ProductoGEDTO producto;
    private Integer indProvisonable; // indica si el servicio necesita instalacion
    // No se usa -->
    // private Integer indActivo; // 0 desactivo, 1 activo

    private Date fecDesde;
    private Date fecHasta;
    private String txtClaseProvision;

    private Long codGrupoServicio; // grupo de servicio
    private Integer indAdelantado; // modo cobro: Indicativo de forma de comportamiento 0 -false o vencido;
    private Long tipoConcepto; // tipo de concepto abono/ Cargo.
    private Boolean anadirEtiquetaMes; // añade la mascara month al nombre del concepto si es alta periodica y se ha carcado a true
    private Boolean anadirEtiquetaTriMes; // añade la mascara month3 al nombre del concepto si es alta periodica y se ha carcado a true
    private Boolean anadirEtiquetaAbonado; // añade la mascara TXT_TERMINAL al nombre del concepto

    // Filtro para busqueda
    private Date fecDesdeIni;
    private Date fecDesdeFin;
    private Date fecHastaIni;
    private Date fecHastaFin;
    private Long noPaquete; // Se utiliza para buscar servicios no incluidos en un paquete
    private Long paquete; // Se utiliza para buscar servicios incluidos en un paquete
    private Boolean vigencia; // filtra que todos los paquetes sean vigentes a día de hoy.
    private Integer opcional; // Se utiliza para buscar servicios includios en un paquete que sean o no opcional. Los valores posibles son 1=Opcional
                              // 0=No opcional

    private List<Long> listServ; // filtro para localizar los servicios no incluidos.

    private Long codCtacontable;
    private Boolean filtrarCtaContable;

    private Integer indVisibleFactura; // indica si al facturar el concepto del servicio se muestra aún siendo su valor 0

    public ServiciosMKDTO() {
        oldName = null;
    }

    public ServiciosMKDTO(Long codServicio, String txtServicio) {
        oldName = null;
        this.setId(codServicio);
        this.setName(txtServicio);
    }

    public ServiciosMKDTO setPaqueteObject(Long paquete) {
        this.paquete = paquete;
        return this;
    }

    public ServiciosMKDTO setVigenciaObject(boolean vigencia) {
        this.vigencia = vigencia;
        return this;
    }

    /**
     * @return the bindVisibleFactura
     */
    public final Boolean getBindVisibleFactura() {
        return indVisibleFactura != null && indVisibleFactura.intValue() == 1;
    }

    /**
     * @param bindVisibleFactura
     *            the bindVisibleFactura to set
     */
    public final void setBindVisibleFactura(Boolean bindVisibleFactura) {
        this.indVisibleFactura = Boolean.TRUE.equals(bindVisibleFactura) ? 1 : 0;
    }

    /**
     * @return the conceptoCargo
     */
    public ConceptosBIDTO getConceptoCargo() {
        return conceptoCargo;
    }

    /**
     * @param conceptoCargo
     *            the conceptoCargo to set
     */
    public void setConceptoCargo(ConceptosBIDTO conceptoCargo) {
        this.conceptoCargo = conceptoCargo;
    }

    /**
     * @return the conceptoCargoDevolucion
     */
    public ConceptosBIDTO getConceptoCargoDevolucion() {
        return conceptoCargoDevolucion;
    }

    /**
     * @param conceptoCargoDevolucion
     *            the conceptoCargoDevolucion to set
     */
    public void setConceptoCargoDevolucion(ConceptosBIDTO conceptoCargoDevolucion) {
        this.conceptoCargoDevolucion = conceptoCargoDevolucion;
    }

    /**
     * @return the conceptoDescuento
     */
    public ConceptosBIDTO getConceptoDescuento() {
        return conceptoDescuento;
    }

    /**
     * @param conceptoDescuento
     *            the conceptoDescuento to set
     */
    public void setConceptoDescuento(ConceptosBIDTO conceptoDescuento) {
        this.conceptoDescuento = conceptoDescuento;
    }

    /**
     * @return the conceptoDescuentoDevolucion
     */
    public ConceptosBIDTO getConceptoDescuentoDevolucion() {
        return conceptoDescuentoDevolucion;
    }

    /**
     * @param conceptoDescuentoDevolucion
     *            the conceptoDescuentoDevolucion to set
     */
    public void setConceptoDescuentoDevolucion(ConceptosBIDTO conceptoDescuentoDevolucion) {
        this.conceptoDescuentoDevolucion = conceptoDescuentoDevolucion;
    }

    /**
     * @return the indFacturacion
     */
    public Integer getIndFacturacion() {
        return indFacturacion;
    }

    /**
     * @param indFacturacion
     *            the indFacturacion to set
     */
    public void setIndFacturacion(Integer indFacturacion) {
        this.indFacturacion = indFacturacion;
    }

    /**
     * @return the producto
     */
    public ProductoGEDTO getProducto() {
        return producto;
    }

    /**
     * @param producto
     *            the producto to set
     */
    public void setProducto(ProductoGEDTO producto) {
        this.producto = producto;
    }

    /**
     * @return the indProvisonable
     */
    public Integer getIndProvisonable() {
        return indProvisonable;
    }

    /**
     * @param indProvisonable
     *            the indProvisonable to set
     */
    public void setIndProvisonable(Integer indProvisonable) {
        this.indProvisonable = indProvisonable;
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
     * @return the txtClaseProvision
     */
    public String getTxtClaseProvision() {
        return txtClaseProvision;
    }

    /**
     * @param txtClaseProvision
     *            the txtClaseProvision to set
     */
    public void setTxtClaseProvision(String txtClaseProvision) {
        this.txtClaseProvision = txtClaseProvision;
    }

    /**
     * @return the codGrupoServicio
     */
    public Long getCodGrupoServicio() {
        return codGrupoServicio;
    }

    /**
     * @param codGrupoServicio
     *            the codGrupoServicio to set
     */
    public void setCodGrupoServicio(Long codGrupoServicio) {
        this.codGrupoServicio = codGrupoServicio;
    }

    /**
     * @return the indAdelantado
     */
    public Integer getIndAdelantado() {
        return indAdelantado;
    }

    /**
     * @param indAdelantado
     *            the indAdelantado to set
     */
    public void setIndAdelantado(Integer indAdelantado) {
        this.indAdelantado = indAdelantado;
    }

    /**
     * @return the tipoConcepto
     */
    public Long getTipoConcepto() {
        return tipoConcepto;
    }

    /**
     * @param tipoConcepto
     *            the tipoConcepto to set
     */
    public void setTipoConcepto(Long tipoConcepto) {
        this.tipoConcepto = tipoConcepto;
    }

    /**
     * @return the anadirEtiquetaMes
     */
    public Boolean getAnadirEtiquetaMes() {
        return anadirEtiquetaMes;
    }

    /**
     * @param anadirEtiquetaMes
     *            the anadirEtiquetaMes to set
     */
    public void setAnadirEtiquetaMes(Boolean anadirEtiquetaMes) {
        this.anadirEtiquetaMes = anadirEtiquetaMes;
    }

    /**
     * @return the fecDesdeIni
     */
    public Date getFecDesdeIni() {
        return fecDesdeIni;
    }

    /**
     * @param fecDesdeIni
     *            the fecDesdeIni to set
     */
    public void setFecDesdeIni(Date fecDesdeIni) {
        this.fecDesdeIni = fecDesdeIni;
    }

    /**
     * @return the fecDesdeFin
     */
    public Date getFecDesdeFin() {
        return fecDesdeFin;
    }

    /**
     * @param fecDesdeFin
     *            the fecDesdeFin to set
     */
    public void setFecDesdeFin(Date fecDesdeFin) {
        this.fecDesdeFin = fecDesdeFin;
    }

    /**
     * @return the fecHastaIni
     */
    public Date getFecHastaIni() {
        return fecHastaIni;
    }

    /**
     * @param fecHastaIni
     *            the fecHastaIni to set
     */
    public void setFecHastaIni(Date fecHastaIni) {
        this.fecHastaIni = fecHastaIni;
    }

    /**
     * @return the fecHastaFin
     */
    public Date getFecHastaFin() {
        return fecHastaFin;
    }

    /**
     * @param fecHastaFin
     *            the fecHastaFin to set
     */
    public void setFecHastaFin(Date fecHastaFin) {
        this.fecHastaFin = fecHastaFin;
    }

    /**
     * @return the noPaquete
     */
    public Long getNoPaquete() {
        return noPaquete;
    }

    /**
     * @param noPaquete
     *            the noPaquete to set
     */
    public void setNoPaquete(Long noPaquete) {
        this.noPaquete = noPaquete;
    }

    /**
     * @return the paquete
     */
    public Long getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(Long paquete) {
        this.paquete = paquete;
    }

    /**
     * @return the vigencia
     */
    public Boolean getVigencia() {
        return vigencia;
    }

    /**
     * @param vigencia
     *            the vigencia to set
     */
    public void setVigencia(Boolean vigencia) {
        this.vigencia = vigencia;
    }

    /**
     * @return the oldName
     */
    public String getOldName() {
        return oldName;
    }

    /**
     * @param oldName
     *            the oldName to set
     */
    public void setOldName(String oldName) {
        this.oldName = oldName;
    }

    /**
     * @return the anadirEtiquetaAbonado
     */
    public Boolean getAnadirEtiquetaAbonado() {
        return anadirEtiquetaAbonado;
    }

    /**
     * @param anadirEtiquetaAbonado
     *            the anadirEtiquetaAbonado to set
     */
    public void setAnadirEtiquetaAbonado(Boolean anadirEtiquetaAbonado) {
        this.anadirEtiquetaAbonado = anadirEtiquetaAbonado;
    }

    /**
     * @return the listServ
     */
    public List<Long> getListServ() {
        return listServ;
    }

    /**
     * @param listServ
     *            the listServ to set
     */
    public void setListServ(List<Long> listServ) {
        this.listServ = listServ;
    }

    /**
     * @return the codCtacontable
     */
    public Long getCodCtacontable() {
        return codCtacontable;
    }

    /**
     * @param codCtacontable
     *            the codCtacontable to set
     */
    public void setCodCtacontable(Long codCtacontable) {
        this.codCtacontable = codCtacontable;
    }

    /**
     * @return the filtrarCtaContable
     */
    public Boolean getFiltrarCtaContable() {
        return filtrarCtaContable;
    }

    /**
     * @param filtrarCtaContable
     *            the filtrarCtaContable to set
     */
    public void setFiltrarCtaContable(Boolean filtrarCtaContable) {
        this.filtrarCtaContable = filtrarCtaContable;
    }

    /**
     * @return the indVisibleFactura
     */
    public final Integer getIndVisibleFactura() {
        return indVisibleFactura;
    }

    /**
     * @param indVisibleFactura
     *            the indVisibleFactura to set
     */
    public final void setIndVisibleFactura(Integer indVisibleFactura) {
        this.indVisibleFactura = indVisibleFactura;
    }

    public final Integer getOpcional() {
        return opcional;
    }

    public final void setOpcional(Integer opcional) {
        this.opcional = opcional;
    }

    public Boolean getAnadirEtiquetaTriMes() {
        return anadirEtiquetaTriMes;
    }

    public void setAnadirEtiquetaTriMes(Boolean anadirEtiquetaTriMes) {
        this.anadirEtiquetaTriMes = anadirEtiquetaTriMes;
    }

}