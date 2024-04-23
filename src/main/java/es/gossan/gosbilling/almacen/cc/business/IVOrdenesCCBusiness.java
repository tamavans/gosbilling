package es.gossan.gosbilling.almacen.cc.business;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.ClassIdEnum;
import es.gossan.core.business.error.GenericErrorEnum;
import es.gossan.core.business.error.IClassErrorEnum;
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

    private static final long serialVersionUID = -3395353042601164445L;

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: La orden está cerrada y no puede modificarse.
         */
        ERROR_1001("1001", "La orden está cerrada y no puede modificarse"), //
        /**
         * Description: No se puede crear una orden vacía. Debe agregar artículos al listado de artículos la orden
         */
        ERROR_1002("1002", "No se puede crear una orden vacía. Debe agregar artículos al listado de artículos la orden"), //
        /**
         * Description: Solo pueden modificarse órdenes que estén abiertas y sean de tipo PROVEEDOR a ALMACÉN
         */
        ERROR_1003("1003", "Solo pueden modificarse órdenes que estén abiertas y sean de tipo PROVEEDOR a ALMACÉN"), //

        ;

        private final String code;
        private final String description;

        private ClassErrorEnum(String code, String description) {
            this.code = code;
            this.description = description;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + description;
        }
    }

    private static final String IND_ORDEN = "indOrden";
    private static final String ARTICULOS = "articulos";
    private static final String COD_ORIGEN = "codOrigen";
    private static final String COD_DESTINO = "codDestino";
    private static final String PROVEEDOR = "proveedor";
    private static final String ALMACEN = "almacen";
    private static final String CLIENTE = "cliente";

    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IIVProveedorCCBusiness ivProveedorCCBusiness;
    private IIVOrdenListaCCBusiness ivOrdenListaCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IIVStocksCCBusiness ivStocksCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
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
                    case CLIENTE_ALMACEN:
                        dto.setClienteOrigen(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen())));
                        break;
                    default:
                        throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0012, IND_ORDEN, dto.getIndOrden());
                }
            }

            if (dto.getIndOrden() != null && dto.getCodDestino() != null) {
                switch (TipoOrdenesEnum.inverse(dto.getIndOrden())) {
                    case PROVEEDOR_ALMACEN:
                    case ALMACEN_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                    case ALMACEN_CLIENTE:
                        dto.setClienteDestino(clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino())));
                        break;
                    case CLIENTE_ALMACEN:
                        dto.setAlmacenDest(ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino(), null, null)));
                        break;
                    default:
                        throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0012, IND_ORDEN, dto.getIndOrden());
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
            default:
                break;
        }
    }

    @Override
    protected void securityModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ORDEN))
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
    }

    @Override
    protected void beforeCreate(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        dto.setFecFin(null);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NAME));

        if (dto.getIndOrden() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, IND_ORDEN);

        if (dto.getCodOrigen() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, COD_ORIGEN);

        if (dto.getCodDestino() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, COD_DESTINO);

        if (dto.getArticulos() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, ARTICULOS);

        if (dto.getArticulos().isEmpty())
            throw new BusinessException(ClassIdEnum.CLASS_0002, ClassErrorEnum.ERROR_1002);

        if (dto.getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {

            IVProveedorCCDTO origen = ivProveedorCCBusiness.findById(new IVProveedorCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, PROVEEDOR);

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

            // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
            // MAP articulo - cantidad
            Map<Long, Double> map = new HashMap<>();
            Double total = null;

            for (IVOrdenListaCCDTO item : dto.getArticulos()) {

                item.setFecFin(new Date());

                if (map.containsKey(item.getArticulo().getId())) {
                    total = map.get(item.getArticulo().getId());
                    total += item.getNumUnidades();
                } else {
                    total = item.getNumUnidades();
                }

                map.put(item.getArticulo().getId(), total);
            }

            // calcularTotal
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getCodOrigen(), null, null));
            stock.setArticulo(new IVArticulosCCDTO());
            Double iTotal = null;

            for (Entry<Long, Double> entry : map.entrySet()) {

                stock.getArticulo().setId(entry.getKey());
                iTotal = ivStocksCCBusiness.calcularTotal(stock);

                if (iTotal == null || entry.getValue().doubleValue() > iTotal.doubleValue())
                    // comprobar: No se pueden mover más articulos de los disponibles en el almacen origen.
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_TOTAL_MOV));
            }

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_CLIENTE.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

            ClienteCCDTO destino = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, CLIENTE);

            Map<Long, Double> cantidades = new HashMap<>(); // articulo, cantidad.

            for (IVOrdenListaCCDTO fila : dto.getArticulos()) {

                if (fila.getArticulo() != null
                        && (fila.getArticulo().getNumAtributos() == null || fila.getArticulo().getNumAtributos().intValue() == 0)) {

                    if (cantidades.containsKey(fila.getArticulo().getId())) {
                        cantidades.put(fila.getArticulo().getId(),
                                cantidades.get(fila.getArticulo().getId()) + (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                    } else {
                        cantidades.put(fila.getArticulo().getId(), (fila.getNumUnidades() != null ? fila.getNumUnidades() : 0d));
                    }
                }
            }

            for (Entry<Long, Double> item : cantidades.entrySet()) {

                Double total = ivStocksCCBusiness
                        .calcularTotal(new IVStocksCCDTO(new IVAlmacenCCDTO(dto.getCodOrigen()), new IVArticulosCCDTO(item.getKey(), null)));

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

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.CLIENTE_ALMACEN.getValue()) {

            ClienteCCDTO origen = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, CLIENTE);

            IVAlmacenCCDTO destino = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodDestino()));

            if (destino == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);

        } else if (dto.getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_BASURA.getValue()) {

            IVAlmacenCCDTO origen = ivAlmacenCCBusiness.findById(new IVAlmacenCCDTO(dto.getCodOrigen()));

            if (origen == null)
                throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0004, ALMACEN);
        }

        cerrarOrden(dto);
    }

    @Override
    protected void afterCreate(IVOrdenesCCDTO dto, IVOrdenesCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        if (dto.getArticulos() == null)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_LIST));

        if (dto.getArticulos().isEmpty())
            throw new BusinessException(ClassIdEnum.CLASS_0002, ClassErrorEnum.ERROR_1002);

        for (IVOrdenListaCCDTO item : dto.getArticulos()) {
            if (item.getArticulo() != null && item.getArticulo().getId() != null && item.getArticulo().getId().longValue() > 0l) {
                item.setCodOrden(dto.getId());
                item.setOrden(dto);
                ivOrdenListaCCBusiness.create(item);
            }
        }

        dto.setFecOrden(new Date());
    }

    @Override
    protected void beforeModify(IVOrdenesCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        IVOrdenesCCDTO old = findById(dto);
        dto.setFecFin(old.getFecFin());

        if (dto.getFecFin() != null)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ORDEN_VAL_CLOSE));

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NAME));

        if (dto.getIndOrden() == null)
            throw new BusinessException(ClassIdEnum.CLASS_0002, GenericErrorEnum.ERROR_0002, IND_ORDEN);

        eliminarArticulosNoRef(dto);
        this.cerrarOrden(dto);
    }

    private void eliminarArticulosNoRef(IVOrdenesCCDTO dto) throws BusinessException, RuleException {
        IVOrdenesCCDTO old = findById(dto);
        HashMap<Long, IVOrdenListaCCDTO> mapaItem = new HashMap<>();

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

                if (item.getArticulo() != null && item.getArticulo().getId() != null) {

                    item.setOrden(dto);
                    item.setCodOrden(dto.getId());

                    if (item.getCodSeq() != null) {
                        ivOrdenListaCCBusiness.modify(item);
                    } else {
                        ivOrdenListaCCBusiness.create(item);
                    }
                }
            }
        }
    }

    private void cerrarOrden(IVOrdenesCCDTO dto) {

        boolean procesados = false;

        if (dto.isAutoFinalizar() && dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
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

    public void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

    public void setIvProveedorCCBusiness(IIVProveedorCCBusiness ivProveedorCCBusiness) {
        this.ivProveedorCCBusiness = ivProveedorCCBusiness;
    }

    public void setIvOrdenListaCCBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        this.ivOrdenListaCCBusiness = ivOrdenListaCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

    public final void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

}
