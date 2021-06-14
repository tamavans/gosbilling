package es.gossan.gosbilling.almacen.cc.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

public class IVOrdenListaCCDTO extends BasicDTO {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -154246647613607222L;

    private Long codSeq;
    private Long codOrden;
    private IVArticulosCCDTO articulo;
    private Double numUnidades;
    private EstadosSPDTO estado;
    private Date fecFin;

    private Double impCoste;

    private Integer indFacturado;
    private IVOrdenesCCDTO orden;
    private boolean cerrado = false;
    private List<IVStocksAtributosCCDTO> atributosSeleccionados;

    /**
     * xdefecto
     */
    public IVOrdenListaCCDTO() {
        atributosSeleccionados = null;
    }

    /**
     * xdefecto
     */
    public IVOrdenListaCCDTO(Long codSeq, Long codOrden, Double numUnidadaes, Date ffin, Integer indFact) {
        this(codSeq, codOrden, numUnidadaes, ffin, indFact, new EstadosSPDTO(), new IVArticulosCCDTO());
    }

    /**
     * xdefecto
     */
    public IVOrdenListaCCDTO(Long codSeq, Long codOrden, Double numUnidadaes, Date ffin, Integer indFact, Long codEstado, Long codArticulo) {
        this(codSeq, codOrden, numUnidadaes, ffin, indFact, new EstadosSPDTO(codEstado, null, null), new IVArticulosCCDTO(codArticulo, null));
    }

    /**
     * xdefecto
     */
    public IVOrdenListaCCDTO(Long codSeq, Long codOrden, Double numUnidadaes, Date ffin, Integer indFact, EstadosSPDTO estado,
            IVArticulosCCDTO articulo) {
        this.codSeq = codSeq;
        this.codOrden = codOrden;
        this.numUnidades = numUnidadaes;
        this.fecFin = ffin;
        this.indFacturado = indFact;
        this.estado = estado;
        this.articulo = articulo;
    }

    /**
     * Metodo para marcar el cierre cuando se lee de bbdd. No usar, solo mybatis.
     * 
     * @param fecCierre
     *            the fecCierre to set
     */
    public void setFecCierre(Date fecCierre) {
        this.fecFin = fecCierre;
        cerrado = fecCierre != null;
    }

    // /**
    // * @return the fecCierre
    // */
    // public Date getFecCierre() {
    // return fecFin;
    // }

    /**
     * @return the codOrden
     */
    public Long getCodOrden() {
        return codOrden;
    }

    /**
     * @param codOrden
     *            the codOrden to set
     */
    public void setCodOrden(Long codOrden) {
        this.codOrden = codOrden;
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
     * @return the fecFin
     */
    public Date getFecFin() {
        return fecFin;
    }

    /**
     * @param fecFin
     *            the fecFin to set
     */
    public void setFecFin(Date fecFin) {
        this.fecFin = fecFin;
    }

    /**
     * @return the indFacturado
     */
    public Integer getIndFacturado() {
        return indFacturado;
    }

    /**
     * @param indFacturado
     *            the indFacturado to set
     */
    public void setIndFacturado(Integer indFacturado) {
        this.indFacturado = indFacturado;
    }

    /**
     * @return the articulo
     */
    public IVArticulosCCDTO getArticulo() {
        return articulo;
    }

    /**
     * @param articulo
     *            the articulo to set
     */
    public void setArticulo(IVArticulosCCDTO articulo) {
        this.articulo = articulo;
    }

    /**
     * @return the estado
     */
    public EstadosSPDTO getEstado() {
        return estado;
    }

    /**
     * @param estado
     *            the estado to set
     */
    public void setEstado(EstadosSPDTO estado) {
        this.estado = estado;
    }

    /**
     * @return the codSeq
     */
    public Long getCodSeq() {
        return codSeq;
    }

    /**
     * @param codSeq
     *            the codSeq to set
     */
    public void setCodSeq(Long codSeq) {
        this.codSeq = codSeq;
    }

    public boolean isFacturado() {
        return this.indFacturado != null && this.indFacturado.intValue() == 1;
    }

    public void setFacturado(boolean facturado) {
        this.indFacturado = (facturado) ? 1 : 0;
    }

    /**
     * @return the orden
     */
    public IVOrdenesCCDTO getOrden() {
        return orden;
    }

    /**
     * @param orden
     *            the orden to set
     */
    public void setOrden(IVOrdenesCCDTO orden) {
        this.orden = orden;
    }

    /**
     * @return the cerrado
     */
    public boolean isCerrado() {
        return cerrado;
    }

    /**
     * @param cerrado
     *            the cerrado to set
     */
    public void setCerrado(boolean cerrado) {
        this.cerrado = cerrado;
    }

    /**
     * @return the atributosSeleccionados
     */
    public List<IVStocksAtributosCCDTO> getAtributosSeleccionados() {
        return atributosSeleccionados;
    }

    /**
     * @param atributosSeleccionados
     *            the atributosSeleccionados to set
     */
    public void setAtributosSeleccionados(List<IVStocksAtributosCCDTO> atributosSeleccionados) {
        this.atributosSeleccionados = atributosSeleccionados;
    }

    /**
     * @return the impCoste
     */
    public Double getImpCoste() {
        return impCoste;
    }

    /**
     * @param impCoste
     *            the impCoste to set
     */
    public void setImpCoste(Double impCoste) {
        this.impCoste = impCoste;
    }

}
