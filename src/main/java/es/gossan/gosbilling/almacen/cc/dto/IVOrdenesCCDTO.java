package es.gossan.gosbilling.almacen.cc.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

public class IVOrdenesCCDTO extends BasicDTO {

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
    private boolean autoFinalizar = true; // Finaliza la orden automáticamente si todas las lineas orden están finalizadas.

    public IVOrdenesCCDTO() {
        fecOrden = new Date();
    }

    public IVOrdenesCCDTO(Long id) {
        this();
        super.setId(id);
    }

    public IVOrdenesCCDTO(Long id, String name) {
        this();
        super.setId(id);
        super.setName(name);
        this.estado = new EstadosSPDTO();
        fecOrden = new Date();
    }

    public Integer getIndOrden() {
        return indOrden;
    }

    public void setIndOrden(Integer indOrden) {
        this.indOrden = indOrden;
    }

    public Date getFecOrden() {
        return fecOrden;
    }

    public void setFecOrden(Date fecOrden) {
        this.fecOrden = fecOrden;
    }

    public EstadosSPDTO getEstado() {
        return estado;
    }

    public void setEstado(EstadosSPDTO estado) {
        this.estado = estado;
    }

    public Date getFecFin() {
        return fecFin;
    }

    public void setFecFin(Date fecFin) {
        this.fecFin = fecFin;
    }

    public Long getCodOrigen() {
        return codOrigen;
    }

    public void setCodOrigen(Long codOrigen) {
        this.codOrigen = codOrigen;
    }

    public Long getCodDestino() {
        return codDestino;
    }

    public void setCodDestino(Long codDestino) {
        this.codDestino = codDestino;
    }

    public List<IVOrdenListaCCDTO> getArticulos() {
        return articulos;
    }

    public void setArticulos(List<IVOrdenListaCCDTO> articulos) {
        this.articulos = articulos;
    }

    public IVProveedorCCDTO getProveedorOrig() {
        return proveedorOrig;
    }

    public void setProveedorOrig(IVProveedorCCDTO proveedorOrig) {
        this.proveedorOrig = proveedorOrig;
    }

    public IVAlmacenCCDTO getAlmacenOrig() {
        return almacenOrig;
    }

    public void setAlmacenOrig(IVAlmacenCCDTO almacenOrig) {
        this.almacenOrig = almacenOrig;
    }

    public IVAlmacenCCDTO getAlmacenDest() {
        return almacenDest;
    }

    public void setAlmacenDest(IVAlmacenCCDTO almacenDest) {
        this.almacenDest = almacenDest;
    }

    public ClienteCCDTO getClienteDestino() {
        return clienteDestino;
    }

    public void setClienteDestino(ClienteCCDTO clienteDestino) {
        this.clienteDestino = clienteDestino;
    }

    public ClienteCCDTO getClienteOrigen() {
        return clienteOrigen;
    }

    public void setClienteOrigen(ClienteCCDTO clienteOrigen) {
        this.clienteOrigen = clienteOrigen;
    }

    public List<Integer> getListaOrden() {
        return listaOrden;
    }

    public void setListaOrden(List<Integer> listaOrden) {
        this.listaOrden = listaOrden;
    }

    public final Long getArticulo() {
        return articulo;
    }

    public final void setArticulo(Long articulo) {
        this.articulo = articulo;
    }

    public boolean isAutoFinalizar() {
        return autoFinalizar;
    }

    public void setAutoFinalizar(boolean autoFinalizar) {
        this.autoFinalizar = autoFinalizar;
    }

}
