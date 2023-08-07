package es.gossan.gosbilling.comercial.mk.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class PaqueteServicioMKDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -3401744933795430326L;

    /* PK's */
    private PaquetesMKDTO paquete;
    /* PK's */
    private ServiciosMKDTO servicio;

    /* PK's COD_SEC --> id */
    /* marca el historico de la asociacion */

    private Date fecDesde;
    private Date fecHasta;

    /**
     * // 1 opciona, 0 obligatorio.
     * 
     * Indica si un paquete es opcional u obligatorio. Todos los servicios opcionales asociados a un abonado se guardan en abonados_servicios
     */
    private Integer indOpcional;
    private Double impPrecio; // Entero 10, decimales 4.
    // inidca si un servicio opcinal es visible o no.
    private Integer indVisible;
    private Integer indSelected;

    /**
     * cada cuantose meses se aplica el cobro. todos los periodos, cada 2, ...n
     */
    private Long numCiclosFact;
    /**
     * En cuantos pagos se aplica, un solo pago, varios el montante para cada pagos en caso de que sean varios es el indicado impPrecio
     */
    private Long numCiclosAplicar;
    private Integer indFacturable;
    private Date fecOperacion;

    private Boolean filtrarBaja; // elimina de los resultados aquellos con fecha de baja si es true

    private Boolean cuandoAplica; // true - cada ciclo numCiclos = 1, false - cada x
    private Boolean tiempoAplicacion;// true - siempre numCiclosAplicar = null; false- duarante ...

    private boolean vigente; // filtro para buscar los servicios vigente en la fecha actual, sólo si es true

    private List<Long> listadoServiciosAbonado; // filtro para incluir los servicios activos aunque esten no vingentes
    private Integer numDurUnidades;
    private Integer numDurTipo;

    /**
     * <p>
     * Filtra aquellos registros cuya fecha actual esté contenida entre las fechas de vigencia del paquete-servicio
     * <p>
     */
    private boolean vigenteSoloEntreFecha;

    public PaqueteServicioMKDTO() {
        vigente = false;
        cuandoAplica = Boolean.TRUE;
        tiempoAplicacion = Boolean.TRUE;
    }

    public PaqueteServicioMKDTO(ServiciosMKDTO servicio) {
        this();
        this.setServicio(servicio);
    }

    public PaqueteServicioMKDTO(PaquetesMKDTO pack) {
        this();
        this.setPaquete(pack);
    }

    public PaqueteServicioMKDTO(long idPack, long idService) {
        this();
        this.setPaquete(new PaquetesMKDTO(idPack));
        this.setServicio(new ServiciosMKDTO(idService, null));
    }

    public boolean isDefaultSelected() {
        return indSelected != null && indSelected.intValue() == 1;
    }

    /**
     * @return the paquete
     */
    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    /**
     * @return the servicio
     */
    public ServiciosMKDTO getServicio() {
        return servicio;
    }

    /**
     * @param servicio
     *            the servicio to set
     */
    public void setServicio(ServiciosMKDTO servicio) {
        this.servicio = servicio;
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
     * @return the indOpcional
     */
    public Integer getIndOpcional() {
        return indOpcional;
    }

    /**
     * @param indOpcional
     *            the indOpcional to set
     */
    public void setIndOpcional(Integer indOpcional) {
        this.indOpcional = indOpcional;
    }

    /**
     * @return the impPrecio
     */
    public Double getImpPrecio() {
        return impPrecio;
    }

    /**
     * @param impPrecio
     *            the impPrecio to set
     */
    public void setImpPrecio(Double impPrecio) {
        this.impPrecio = impPrecio;
    }

    /**
     * @return the numCiclosFact
     */
    public Long getNumCiclosFact() {
        return numCiclosFact;
    }

    /**
     * @param numCiclosFact
     *            the numCiclosFact to set
     */
    public void setNumCiclosFact(Long numCiclosFact) {
        this.numCiclosFact = numCiclosFact;
    }

    /**
     * @return the numCiclosAplicar
     */
    public Long getNumCiclosAplicar() {
        return numCiclosAplicar;
    }

    /**
     * @param numCiclosAplicar
     *            the numCiclosAplicar to set
     */
    public void setNumCiclosAplicar(Long numCiclosAplicar) {
        this.numCiclosAplicar = numCiclosAplicar;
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
     * @return the bIndFacturable
     */
    public Boolean getbIndFacturable() {
        return indFacturable != null && indFacturable.intValue() == 1;
    }

    /**
     * @param bIndFacturable
     *            the bIndFacturable to set
     */
    public void setbIndFacturable(Boolean facturable) {
        if (Boolean.TRUE.equals(facturable)) {
            this.indFacturable = 1;
        } else {
            this.indFacturable = 0;
            this.impPrecio = 0.0;
        }
    }

    /**
     * @return the bIndOpcional
     */
    public boolean getbIndOpcional() {
        return indOpcional != null && indOpcional.intValue() == 1;
    }

    /**
     * @param bIndOpcional
     *            the bIndOpcional to set
     */
    public void setbIndOpcional(Boolean bIndOpcional) {
        this.indOpcional = Boolean.TRUE.equals(bIndOpcional) ? 1 : 0;
    }

    /**
     * @return the bIndOpcional
     */
    public Boolean getbIndVisible() {
        return indVisible != null && indVisible.intValue() == 1;
    }

    /**
     * @param bIndOpcional
     *            the bIndOpcional to set
     */
    public void setbIndVisible(Boolean indVisible) {
        this.indVisible = Boolean.TRUE.equals(indVisible) ? 1 : 0;
    }

    /**
     * @return the fecOperacion
     */
    public Date getFecOperacion() {
        return fecOperacion;
    }

    /**
     * @param fecOperacion
     *            the fecOperacion to set
     */
    public void setFecOperacion(Date fecOperacion) {
        this.fecOperacion = fecOperacion;
    }

    /**
     * @return the filtrarBaja
     */
    public Boolean getFiltrarBaja() {
        return filtrarBaja;
    }

    /**
     * @param filtrarBaja
     *            the filtrarBaja to set
     */
    public void setFiltrarBaja(Boolean filtrarBaja) {
        this.filtrarBaja = filtrarBaja;
    }

    /**
     * @return the cuandoAplica
     */
    public Boolean getCuandoAplica() {
        return cuandoAplica;
    }

    /**
     * @param cuandoAplica
     *            the cuandoAplica to set
     */
    public void setCuandoAplica(Boolean cuandoAplica) {
        this.cuandoAplica = cuandoAplica;
    }

    /**
     * @return the tiempoAplicacion
     */
    public Boolean getTiempoAplicacion() {
        return tiempoAplicacion;
    }

    /**
     * @param tiempoAplicacion
     *            the tiempoAplicacion to set
     */
    public void setTiempoAplicacion(Boolean tiempoAplicacion) {
        this.tiempoAplicacion = tiempoAplicacion;
    }

    /**
     * @return the vigente
     */
    public boolean isVigente() {
        return vigente;
    }

    /**
     * @param vigente
     *            the vigente to set
     */
    public void setVigente(boolean vigente) {
        this.vigente = vigente;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    /**
     * <p>
     * Filtra aquellos registros cuya fecha actual esté contenida entre las fechas de vigencia del paquete-servicio
     * <p>
     */
    public boolean isVigenteSoloEntreFecha() {
        return vigenteSoloEntreFecha;
    }

    /**
     * <p>
     * Filtra aquellos registros cuya fecha actual esté contenida entre las fechas de vigencia del paquete-servicio
     * <p>
     */
    public void setVigenteSoloEntreFecha(boolean vigenteSoloEntreFecha) {
        this.vigenteSoloEntreFecha = vigenteSoloEntreFecha;
    }

    public Integer getIndSelected() {
        return indSelected;
    }

    public void setIndSelected(Integer indSelected) {
        this.indSelected = indSelected;
    }

    public List<Long> getListadoServiciosAbonado() {
        return listadoServiciosAbonado;
    }

    public void setListadoServiciosAbonado(List<Long> listadoServiciosAbonado) {
        this.listadoServiciosAbonado = listadoServiciosAbonado;
    }

    public Integer getNumDurUnidades() {
        return numDurUnidades;
    }

    public void setNumDurUnidades(Integer numDurUnidades) {
        this.numDurUnidades = numDurUnidades;
    }

    public Integer getNumDurTipo() {
        return numDurTipo;
    }

    public void setNumDurTipo(Integer numDurTipo) {
        this.numDurTipo = numDurTipo;
    }

}