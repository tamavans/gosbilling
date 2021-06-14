package es.gossan.gosbilling.almacen.cc.business;

import java.util.ArrayList;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.bean.TipoOrdenesEnum;
import es.gossan.gosbilling.almacen.cc.converter.ArticuloNameConverter;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVOrdenListaCCMapper;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

public class IVOrdenListaCCBusiness extends AdapterBasicBusiness<IVOrdenListaCCDTO, IVOrdenListaCCMapper> implements IIVOrdenListaCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 3955340266769502083L;

    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getArticulo() == null || dto.getArticulo().getId() == null) {
            // el articulo es obligatorio, revise el listado del articulos
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_ARTICULO));
        }

        if (dto.getNumUnidades() == null || dto.getNumUnidades().doubleValue() <= 0) {
            // el número de artículs, debe ser superior a 0, revise el listado de artículos
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NUM_UNIDADES));
        } else {
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() > 0
                    && (dto.getNumUnidades().doubleValue() % 1d != 0)) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NUM_UNIDADES_ARTICULO,
                        new ArticuloNameConverter().getAsString(null, null, dto.getArticulo())));
            }
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            insertarStock(dto);
            // if (dto.getOrden().getIndOrden() != null && TipoOrdenesEnum.ALMACEN_ALMACEN.getValue() == dto.getOrden().getIndOrden().intValue()) {
            //
            // }
            // if tipo de orden Almacen -> almacne hay que hacer un update si tiene atritutos el articulos si no inser en stock
            // en otro caso insert
        }
    }

    @Override
    protected void beforeModify(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
        IVOrdenListaCCDTO old = null;
        if (dto == null || dto.getCodSeq() == null || dto.getCodSeq().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto de entrada - dao: "
                    + getDao().getClass().getName());
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            old = findById(dto);
            if (old.getFecFin() == null) {
                insertarStock(dto);
            }
        }
    }

    @Override
    protected void beforeFindById(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
    }

    /**
     * @param dto
     */
    private void insertarStock(IVOrdenListaCCDTO dto) throws BusinessException, RuleException {
        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades().doubleValue());
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }

        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades().doubleValue());

            // solo para movimiento con atributos.
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() >= 1 && dto.getAtributosSeleccionados() != null
                    && !dto.getAtributosSeleccionados().isEmpty()) {
                stock.setAtributos(new ArrayList<IVStocksAtributosCCDTO>());
                for (IVStocksAtributosCCDTO item : dto.getAtributosSeleccionados()) {
                    item.setNewCodAlmacen(stock.getAlmacen().getId());
                    stock.getAtributos().add(item);
                }
            }
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }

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

}
