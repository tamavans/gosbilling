package es.gossan.gosbilling.almacen.cc.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

public class IVOrdenesCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -460521938171694893L;
    /*
     * - id - private String codOrden;
     */
    /*
     * - name - private String txtOrden;
     */
    /**
     * indicador orden.
     */
    private Integer indOrden;
    /**
     * fecha orden
     */
    private Date fecOrden;
    /**
     * EStado
     */
    private EstadosSPDTO estado;
    private Date fecFin;
    private Long codOrigen;
    private Long codDestino;

    private IVProveedorCCDTO proveedorOrig;
    private IVAlmacenCCDTO almacenOrig;
    private IVAlmacenCCDTO almacenDest;
    private ClienteCCDTO clienteDestino;
    private ClienteCCDTO clienteOrigen;
    private List<IVOrdenListaCCDTO> articulos;
    private List<Integer> listaOrden;
    private Long articulo; // filtro para buscar por artículos

    public IVOrdenesCCDTO() {
        fecOrden = new Date();
    }

    public IVOrdenesCCDTO(Long id, String name) {
        super.setId(id);
        super.setName(name);
        this.estado = new EstadosSPDTO();
        fecOrden = new Date();
    }

    /**
     * @return the indOrden
     */
    public Integer getIndOrden() {
        return indOrden;
    }

    /**
     * @param indOrden
     *            the indOrden to set
     */
    public void setIndOrden(Integer indOrden) {
        this.indOrden = indOrden;
    }

    /**
     * @return the fecOrden
     */
    public Date getFecOrden() {
        return fecOrden;
    }

    /**
     * @param fecOrden
     *            the fecOrden to set
     */
    public void setFecOrden(Date fecOrden) {
        this.fecOrden = fecOrden;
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
     * @return the codOrigen
     */
    public Long getCodOrigen() {
        return codOrigen;
    }

    /**
     * @param codOrigen
     *            the codOrigen to set
     */
    public void setCodOrigen(Long codOrigen) {
        this.codOrigen = codOrigen;
    }

    /**
     * @return the codDestino
     */
    public Long getCodDestino() {
        return codDestino;
    }

    /**
     * @param codDestino
     *            the codDestino to set
     */
    public void setCodDestino(Long codDestino) {
        this.codDestino = codDestino;
    }

    /**
     * @return the articulos
     */
    public List<IVOrdenListaCCDTO> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public void setArticulos(List<IVOrdenListaCCDTO> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the proveedorOrig
     */
    public IVProveedorCCDTO getProveedorOrig() {
        return proveedorOrig;
    }

    /**
     * @param proveedorOrig
     *            the proveedorOrig to set
     */
    public void setProveedorOrig(IVProveedorCCDTO proveedorOrig) {
        this.proveedorOrig = proveedorOrig;
    }

    /**
     * @return the almacenOrig
     */
    public IVAlmacenCCDTO getAlmacenOrig() {
        return almacenOrig;
    }

    /**
     * @param almacenOrig
     *            the almacenOrig to set
     */
    public void setAlmacenOrig(IVAlmacenCCDTO almacenOrig) {
        this.almacenOrig = almacenOrig;
    }

    /**
     * @return the almacenDest
     */
    public IVAlmacenCCDTO getAlmacenDest() {
        return almacenDest;
    }

    /**
     * @param almacenDest
     *            the almacenDest to set
     */
    public void setAlmacenDest(IVAlmacenCCDTO almacenDest) {
        this.almacenDest = almacenDest;
    }

    /**
     * @return the clienteDestino
     */
    public ClienteCCDTO getClienteDestino() {
        return clienteDestino;
    }

    /**
     * @param clienteDestino
     *            the clienteDestino to set
     */
    public void setClienteDestino(ClienteCCDTO clienteDestino) {
        this.clienteDestino = clienteDestino;
    }

    /**
     * @return the clienteOrigen
     */
    public ClienteCCDTO getClienteOrigen() {
        return clienteOrigen;
    }

    /**
     * @param clienteOrigen
     *            the clienteOrigen to set
     */
    public void setClienteOrigen(ClienteCCDTO clienteOrigen) {
        this.clienteOrigen = clienteOrigen;
    }

    /**
     * @return the listaOrden
     */
    public List<Integer> getListaOrden() {
        return listaOrden;
    }

    /**
     * @param listaOrden
     *            the listaOrden to set
     */
    public void setListaOrden(List<Integer> listaOrden) {
        this.listaOrden = listaOrden;
    }

    /**
     * @return the articulo
     */
    public final Long getArticulo() {
        return articulo;
    }

    /**
     * @param articulo
     *            the articulo to set
     */
    public final void setArticulo(Long articulo) {
        this.articulo = articulo;
    }

}
