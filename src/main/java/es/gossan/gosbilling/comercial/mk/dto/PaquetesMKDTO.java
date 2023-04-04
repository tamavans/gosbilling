package es.gossan.gosbilling.comercial.mk.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class PaquetesMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -2639496809871518430L;
    /**
     * COD_PAQUETE --> id
     * 
     * TXT_PAQUETE --> name
     */
    private Date fecDesde;
    private Date fecHasta;
    private ProductoGEDTO producto;
    private Integer indMostrar;
    private Integer tasaAutodeclaracion; // Se ha establecido para Granollers, para establecer si tiene que pagar la tasa de autodeclaración.

    private List<PaqueteServicioMKDTO> servicios;
    private List<PaqueteAgrupacionesMKDTO> agrupaciones;

    // Filtros fechas
    private Date fecDesdeIni;
    private Date fecDesdeFin;
    private Date fecHastaIni;
    private Date fecHastaFin;

    // código de agrupación descuentos. filtro obtener paquetes4agrupacion
    private Long codAgrupacion = null;

    private Integer indTelefonia; // 1= telefonia, otra cosa no.

    private PenalizacionCCDTO penalizacion;
    private List<DomainDTO> listadoDominio;

    private Long[] impresiones;
    private Long filtrarPorGRPImpresion = null;
    private Long filtrarPorCatCliente = null;

    /**
     * <p>
     * Filtra aquellos registros cuya fecha actual esté contenida entre las fechas de vigencia del paquete
     * <p>
     */
    private boolean vigenteSoloEntreFecha;

    private Long filterRelPackage = null;
    private transient List<Long> filterProducts = null;

    public PaquetesMKDTO() {
    }

    public PaquetesMKDTO(Long id) {
        super.setId(id);
    }

    public PaquetesMKDTO(Long id, String name, Long idProd, Date fecDesde, Date fecHasta, Integer indMostrar) {
        super.setId(id);
        super.setName(name);
        producto = new ProductoGEDTO(idProd, null);
        this.fecDesde = fecDesde;
        this.fecHasta = fecHasta;
        this.indMostrar = indMostrar;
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
     * @return the indMostrar
     */
    public Integer getIndMostrar() {
        return indMostrar;
    }

    /**
     * @param indMostrar
     *            the indMostrar to set
     */
    public void setIndMostrar(Integer indMostrar) {
        this.indMostrar = indMostrar;
    }

    /**
     * @return the servicios
     */
    public List<PaqueteServicioMKDTO> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public void setServicios(List<PaqueteServicioMKDTO> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the agrupaciones
     */
    public List<PaqueteAgrupacionesMKDTO> getAgrupaciones() {
        return agrupaciones;
    }

    /**
     * @param agrupaciones
     *            the agrupaciones to set
     */
    public void setAgrupaciones(List<PaqueteAgrupacionesMKDTO> agrupaciones) {
        this.agrupaciones = agrupaciones;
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
     * @return the bMostrar
     */
    public Boolean getbMostrar() {
        return indMostrar != null && indMostrar.intValue() == 1;
    }

    /**
     * @param bMostrar
     *            the bMostrar to set
     */
    public void setbMostrar(Boolean bMostrar) {
        this.indMostrar = Boolean.TRUE.equals(bMostrar) ? 1 : 0;
    }

    /**
     * @return the codAgrupacion
     */
    public Long getCodAgrupacion() {
        return codAgrupacion;
    }

    /**
     * @param codAgrupacion
     *            the codAgrupacion to set
     */
    public void setCodAgrupacion(Long codAgrupacion) {
        this.codAgrupacion = codAgrupacion;
    }

    /**
     * @return the indTelefonia
     */
    public final Integer getIndTelefonia() {
        return indTelefonia;
    }

    /**
     * @param indTelefonia
     *            the indTelefonia to set
     */
    public final void setIndTelefonia(Integer indTelefonia) {
        this.indTelefonia = indTelefonia;
    }

    /**
     * @return the telefonia
     */
    public final boolean getBoolTelefonia() {
        return indTelefonia != null && indTelefonia.intValue() == 1;
    }

    /**
     * @param telefonia
     *            the telefonia to set
     */
    public final void setBoolTelefonia(boolean telefonia) {
        this.indTelefonia = telefonia ? 1 : 0;
    }

    /**
     * @return the impresiones
     */
    public final Long[] getImpresiones() {
        return impresiones;
    }

    /**
     * @param impresiones
     *            the impresiones to set
     */
    public final void setImpresiones(Long[] impresiones) {
        this.impresiones = impresiones;
    }

    /**
     * @return the filtrarPorGRPImpresion
     */
    public final Long getFiltrarPorGRPImpresion() {
        return filtrarPorGRPImpresion;
    }

    /**
     * @param filtrarPorGRPImpresion
     *            the filtrarPorGRPImpresion to set
     */
    public final void setFiltrarPorGRPImpresion(Long filtrarPorGRPImpresion) {
        this.filtrarPorGRPImpresion = filtrarPorGRPImpresion;
    }

    public List<DomainDTO> getListadoDominio() {
        return listadoDominio;
    }

    public void setListadoDominio(List<DomainDTO> listadoDominio) {
        this.listadoDominio = listadoDominio;
    }

    public Long getFiltrarPorCatCliente() {
        return filtrarPorCatCliente;
    }

    public void setFiltrarPorCatCliente(Long filtrarPorCatCliente) {
        this.filtrarPorCatCliente = filtrarPorCatCliente;
    }

    /**
     * <p>
     * Filtra aquellos registros cuya fecha actual esté contenida entre las fechas de vigencia del paquete
     * <p>
     */
    public boolean isVigenteSoloEntreFecha() {
        return vigenteSoloEntreFecha;
    }

    /**
     * <p>
     * Filtra aquellos registros cuya fecha actual esté contenida entre las fechas de vigencia del paquete
     * <p>
     */
    public void setVigenteSoloEntreFecha(boolean vigenteSoloEntreFecha) {
        this.vigenteSoloEntreFecha = vigenteSoloEntreFecha;
    }

    public List<Long> getFilterProducts() {
        return filterProducts;
    }

    public void setFilterProducts(List<Long> filterProducts) {
        this.filterProducts = filterProducts;
    }

    public Long getFilterRelPackage() {
        return filterRelPackage;
    }

    public void setFilterRelPackage(Long filterRelPackage) {
        this.filterRelPackage = filterRelPackage;
    }

    public PenalizacionCCDTO getPenalizacion() {
        return penalizacion;
    }

    public void setPenalizacion(PenalizacionCCDTO penalizacion) {
        this.penalizacion = penalizacion;
    }

    public Integer getTasaAutodeclaracion() {
        return tasaAutodeclaracion;
    }

    public void setTasaAutodeclaracion(Integer tasaAutodeclaracion) {
        this.tasaAutodeclaracion = tasaAutodeclaracion;
    }

    /**
     * @return the telefonia
     */
    public final boolean getBoolTasaAutodeclaracion() {
        return tasaAutodeclaracion != null && tasaAutodeclaracion.intValue() == 1;
    }

    /**
     * @param telefonia
     *            the telefonia to set
     */
    public final void setBoolTasaAutodeclaracion(boolean boolTasaAutodeclaracion) {
        this.tasaAutodeclaracion = boolTasaAutodeclaracion ? 1 : 0;
    }

}
