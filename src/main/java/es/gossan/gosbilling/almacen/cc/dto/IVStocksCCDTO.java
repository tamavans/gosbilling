package es.gossan.gosbilling.almacen.cc.dto;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;

public class IVStocksCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3046324124618940292L;

    private IVAlmacenCCDTO almacen;
    private IVArticulosCCDTO articulo;
    private Double unidades;
    private String situacion;
    private List<IVStocksAtributosCCDTO> atributos;
    private Long numEliminados;

    private Double total;
    private Integer sinRef;
    private Integer libre;
    private Double asignados;

    private Long codOrden;

    // referencia stock
    private transient String referencia;

    public IVStocksCCDTO() {
        // TODO: UUID.randomUUID().getMostSignificantBits();
        super.setId(System.nanoTime());
    }

    public IVStocksCCDTO(Long idAlmacen, Long idArticulo) {
        this(new IVAlmacenCCDTO(idAlmacen, null, null), new IVArticulosCCDTO(idArticulo, null));
    }

    public IVStocksCCDTO(IVAlmacenCCDTO almacen, IVArticulosCCDTO articulo) {
        this.almacen = almacen;
        this.articulo = articulo;
        this.unidades = null;
        this.situacion = StringUtils.EMPTY;
        super.setId(System.nanoTime());
    }

    public IVStocksCCDTO(Long idAlm, Long idArt, Double unidades, String des) {
        this(new IVAlmacenCCDTO(idAlm, null, null), new IVArticulosCCDTO(idArt, null), unidades, des);
    }

    public IVStocksCCDTO(IVAlmacenCCDTO almacen, IVArticulosCCDTO articulo, Double unidades, String des) {
        this.almacen = almacen;
        this.articulo = articulo;
        this.unidades = unidades;
        this.situacion = des;
        super.setId(System.nanoTime());
    }

    /**
     * @return the almacen
     */
    public IVAlmacenCCDTO getAlmacen() {
        return almacen;
    }

    /**
     * @param almacen
     *            the almacen to set
     */
    public void setAlmacen(IVAlmacenCCDTO almacen) {
        this.almacen = almacen;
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
     * @return the unidades
     */
    public Double getUnidades() {
        return unidades;
    }

    /**
     * @param unidades
     *            the unidades to set
     */
    public void setUnidades(Double unidades) {
        this.unidades = unidades;
    }

    /**
     * @return the situacion
     */
    public String getSituacion() {
        return situacion;
    }

    /**
     * @param situacion
     *            the situacion to set
     */
    public void setSituacion(String situacion) {
        this.situacion = situacion;
    }

    /**
     * @return the atributos
     */
    public List<IVStocksAtributosCCDTO> getAtributos() {
        return atributos;
    }

    /**
     * @param atributos
     *            the atributos to set
     */
    public void setAtributos(List<IVStocksAtributosCCDTO> atributos) {
        this.atributos = atributos;
    }

    /**
     * @return the sinRef
     */
    public Integer getSinRef() {
        return sinRef;
    }

    /**
     * @param sinRef
     *            the sinRef to set
     */
    public void setSinRef(Integer sinRef) {
        this.sinRef = sinRef;
    }

    /**
     * @return the libre
     */
    public Integer getLibre() {
        return libre;
    }

    /**
     * @param libre
     *            the libre to set
     */
    public void setLibre(Integer libre) {
        this.libre = libre;
    }

    /**
     * @return the asignados
     */
    public Double getAsignados() {
        return asignados;
    }

    /**
     * @param asignados
     *            the asignados to set
     */
    public void setAsignados(Double asignados) {
        this.asignados = asignados;
    }

    /**
     * @return the total
     */
    public Double getTotal() {
        return total;
    }

    /**
     * @param total
     *            the total to set
     */
    public void setTotal(Double total) {
        this.total = total;
    }

    /**
     * @return the numEliminados
     */
    public Long getNumEliminados() {
        return numEliminados;
    }

    /**
     * @param numEliminados
     *            the numEliminados to set
     */
    public void setNumEliminados(Long numEliminados) {
        this.numEliminados = numEliminados;
    }

    /**
     * @return the codOrden
     */
    public final Long getCodOrden() {
        return codOrden;
    }

    /**
     * @param codOrden
     *            the codOrden to set
     */
    public final void setCodOrden(Long codOrden) {
        this.codOrden = codOrden;
    }

    /**
     * @return the referencia
     */
    public final String getReferencia() {
        return referencia;
    }

    /**
     * @param referencia
     *            the referencia to set
     */
    public final void setReferencia(String referencia) {
        this.referencia = referencia;
    }

}
