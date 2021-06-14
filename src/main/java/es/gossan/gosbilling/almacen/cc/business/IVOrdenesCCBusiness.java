package es.gossan.gosbilling.almacen.cc.business;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.bean.TipoOrdenesEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenesCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVProveedorCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVOrdenesCCMapper;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class IVOrdenesCCBusiness extends AdapterBasicBusiness<IVOrdenesCCDTO, IVOrdenesCCMapper> implements IIVOrdenesCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -3395353042601164445L;

    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IIVProveedorCCBusiness ivProveedorCCBusiness;
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IIVStocksCCBusiness ivStocksCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void afterFindById(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        IVOrdenListaCCDTO filtro = null;
        super.afterFindById(dto);

        if (dto != null) {
            filtro = new IVOrdenListaCCDTO();
            filtro.setCodOrden(dto.getId());
            dto.setArticulos(ivOrdenListaCCBusiness.find(filtro));

            if (dto.getIndOrden() != null && dto.getCodOrigen() != null) {
                switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN:
                        dto.setProveedorOrig(ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen(), null)));
                        break;
                    case ALMACEN_CLIENTE:
                    case ALMACEN_ALMACEN:
                        dto.setAlmacenOrig(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null)));
                        break;
                }

            }

            if (dto.getIndOrden() != null && dto.getCodDestino() != null) {
                switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN:
                    case ALMACEN_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                    case ALMACEN_CLIENTE:
                        // dto.setAlmacenOrig(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null)));
                        dto.setClienteDestino(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino())));
                        break;
                    case CLIENTE_ALMACEN:
                        dto.setClienteOrigen(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen())));
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                }
            }
        }
    }

    @Override
    protected void securityCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);
        switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
            case PROVEEDOR_ALMACEN:
                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_ORDEN_PROVEEDOR)) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
                }
                break;
            case ALMACEN_ALMACEN:
                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_ORDEN_ALMACEN)) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
                }
                break;
        }

    }

    @Override
    protected void securityModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);
        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ORDEN)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NAME));
        }

        if (dto.getIndOrden() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Indicador de orden a NULO!"));
        }

        if (dto.getIndOrden() != null && dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (item.getFecFin() == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_FECH_FIN));
                }
            }

            // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
            // MAP articulo - cantidad
            Map<Long, Double> map = new HashMap<Long, Double>();
            Double total = 0d;
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (map.containsKey(item.getArticulo().getId())) {
                    total = map.get(item.getArticulo().getId());
                    total += item.getNumUnidades();
                } else {
                    total = item.getNumUnidades();
                }
                map.put(item.getArticulo().getId(), total);
            }
            total = null;

            // calcularTotal
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null));
            stock.setArticulo(new IVArticulosCCDTO());
            Double iTotal = null;
            for (Entry<Long, Double> entry : map.entrySet()) {
                stock.getArticulo().setId(entry.getKey());
                iTotal = ivStocksCCBusiness.calcularTotal(stock);
                if (iTotal == null || entry.getValue().doubleValue() > iTotal.doubleValue()) {
                    // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_TOTAL_MOV));
                }
            }
            iTotal = null;
        }

        if (dto.getIndOrden() != null && dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_CLIENTE.getValue()) {
            if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
                Map<Long, Double> cantidades = new HashMap<Long, Double>(); // articulo, cantidad.
                for (IVOrdenListaCCDTO fila : dto.getArticulos()) {
                    if (fila.getArticulo() != null
                            && (fila.getArticulo().getNumAtributos() == null || fila.getArticulo().getNumAtributos().intValue() == 0)) {
                        if (cantidades.containsKey(fila.getArticulo().getId())) {
                            cantidades.put(fila.getArticulo().getId(), cantidades.get(fila.getArticulo().getId())
                                    + (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                        } else {
                            cantidades.put(fila.getArticulo().getId(), (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                        }
                    }
                }
                for (Entry<Long, Double> item : cantidades.entrySet()) {

                    Double total = ivStocksCCBusiness.calcularTotal(new IVStocksCCDTO(new IVAlmacenCCDTO(dto.getCodOrigen()), new IVArticulosCCDTO(
                            item.getKey(), null)));
                    if (total == null || total < item.getValue()) {
                        // El almacen ({0}) no dispone de sufcientes existencias ({1}) para el artículo ({2})
                        DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
                        IVAlmacenCCDTO almacen = new IVAlmacenCCDTO(dto.getCodOrigen());
                        almacen = ivAlmacenCCBusiness.findById(almacen);
                        IVArticulosCCDTO articulo = new IVArticulosCCDTO(item.getKey(), null);
                        articulo = ivArticulosCCBusiness.findById(articulo);
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_SUPERA_STOCK,
                                almacen.getName(), df.format(total), articulo.getName()));
                    }
                }
            }
        }

        cerrarOrden(dto);
    }

    @Override
    protected void afterCreate(IVOrdenesCCDTO dto, IVOrdenesCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        // boolean guardarArticulo = false;

        if (dto.getArticulos() == null || dto.getArticulos().isEmpty()) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_LIST));
        } else {
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                    item.setCodOrden(dto.getId());
                    item.setOrden(dto);
                    ivOrdenListaCCBusiness.create(item);
                    // guardarArticulo = true;
                }
            }
            // if (!guardarArticulo) {
            // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_LIST));
            // }
        }

        dto.setFecOrden(new Date());
    }

    @Override
    protected void beforeModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NAME));
        }

        if (dto.getIndOrden() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Indicador de orden a NULO!"));
        }

        if (dto.getFecFin() != null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ORDEN_VAL_CLOSE));
        } else {
            eliminarArticulosNoRef(dto);
            this.cerrarOrden(dto);
        }
    }

    /**
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     */
    private void eliminarArticulosNoRef(IVOrdenesCCDTO dto) throws BusinessException, RuleException {
        IVOrdenesCCDTO old = findById(dto);
        HashMap<Long, IVOrdenListaCCDTO> mapaItem = new HashMap<Long, IVOrdenListaCCDTO>();

        if (old.getArticulos() != null && !old.getArticulos().isEmpty()) {
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                mapaItem.put(item.getCodSeq(), item);
            }

            for (IVOrdenListaCCDTO item : old.getArticulos()) {
                if (!mapaItem.containsKey(item.getCodSeq())) {
                    ivOrdenListaCCBusiness.delete(item);
                }
            }
        }
    }

    @Override
    protected void afterModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        if (dto.getArticulos() != null) {
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {

                    item.setOrden(dto);
                    if (item.getCodOrden() != null && item.getCodOrden().longValue() > 0l) {
                        ivOrdenListaCCBusiness.modify(item);
                    } else {
                        item.setCodOrden(dto.getId());
                        ivOrdenListaCCBusiness.create(item);
                    }
                }
            }
        }
    }

    /**
     * @param dto
     */
    private void cerrarOrden(IVOrdenesCCDTO dto) {

        boolean procesados = false;
        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            boolean cerrado = true;
            for (IVOrdenListaCCDTO item : dto.getArticulos()) {
                if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                    procesados = true;
                    if (item.getFecFin() == null) {
                        cerrado = false;
                        break;
                    }
                }
            }
            if (procesados && cerrado) {
                dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
                dto.setFecFin(new Date());
            }
        }
    }

    /**
     * @return the ivAlmacenCCBusiness
     */
    public IIVAlmacenCCBusiness getIvAlmacenCCBusiness() {
        return ivAlmacenCCBusiness;
    }

    /**
     * @param ivAlmacenCCBusiness
     *            the ivAlmacenCCBusiness to set
     */
    public void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

    /**
     * @return the ivProveedorCCBusiness
     */
    public IIVProveedorCCBusiness getIvProveedorCCBusiness() {
        return ivProveedorCCBusiness;
    }

    /**
     * @param ivProveedorCCBusiness
     *            the ivProveedorCCBusiness to set
     */
    public void setIvProveedorCCBusiness(IIVProveedorCCBusiness ivProveedorCCBusiness) {
        this.ivProveedorCCBusiness = ivProveedorCCBusiness;
    }

    /**
     * @return the ivOrdenListaCCBusiness
     */
    public IIVOrdenListaCCBusiness getIvOrdenListaCCBusiness() {
        return ivOrdenListaCCBusiness;
    }

    /**
     * @param ivOrdenListaCCBusiness
     *            the ivOrdenListaCCBusiness to set
     */
    public void setIvOrdenListaCCBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        this.ivOrdenListaCCBusiness = ivOrdenListaCCBusiness;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the ivStocksCCBusiness
     */
    public IIVStocksCCBusiness getIvStocksCCBusiness() {
        return ivStocksCCBusiness;
    }

    /**
     * @param ivStocksCCBusiness
     *            the ivStocksCCBusiness to set
     */
    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

    /**
     * @return the ivArticulosCCBusiness
     */
    public final IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    /**
     * @param ivArticulosCCBusiness
     *            the ivArticulosCCBusiness to set
     */
    public final void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

}
