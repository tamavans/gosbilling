package es.gossan.gosbilling.almacen.cc.business;

import java.util.ArrayList;
import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.ClassIdEnum;
import es.gossan.core.business.error.GenericErrorEnum;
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

    private static final long serialVersionUID = 3955340266769502083L;

    private static final String COD_SEQ = "codSeq";
    private static final String COD_ORDEN = "codOrden";

    private IIVStocksCCBusiness ivStocksCCBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        dto.setCodSeq(checkIfOrderExistAndAssignCodSeq(dto.getCodOrden()));

        if (dto.getArticulo() == null || dto.getArticulo().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_ARTICULO));
        }

        if (dto.getNumUnidades() == null || dto.getNumUnidades().doubleValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NUM_UNIDADES));
        }

        if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() > 0
                && (dto.getNumUnidades().doubleValue() % 1d != 0)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_IV_ORDEN_VAL_NUM_UNIDADES_ARTICULO,
                    new ArticuloNameConverter().getAsString(null, null, dto.getArticulo())));
        }

        if (dto.getCodOrden() == null) {
            throw new BusinessException(ClassIdEnum.CLASS_0004, GenericErrorEnum.ERROR_0002, COD_ORDEN);
        }

        if (dto.getCodOrden().intValue() <= 0) {
            throw new BusinessException(ClassIdEnum.CLASS_0004, GenericErrorEnum.ERROR_0005, COD_ORDEN);
        }

        if (dto.getEstado() == null || dto.getEstado().getId() == null) {
            dto.setEstado(new EstadosSPDTO(1l));
        }

        if (dto.getFecFin() != null) {
            dto.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            insertarStock(dto);
        }
    }

    private Long checkIfOrderExistAndAssignCodSeq(Long codOrden) throws BusinessException, RuleException {
        Long codSeq = 1L;
        IVOrdenListaCCDTO filter = new IVOrdenListaCCDTO();
        filter.setCodOrden(codOrden);
        List<IVOrdenListaCCDTO> result = this.find(filter);
        if (!result.isEmpty()) {
            for (IVOrdenListaCCDTO item : result) {
                if (item.getCodSeq() > codSeq)
                    codSeq = item.getCodSeq();
            }
            codSeq++;
        }
        return codSeq;
    }

    @Override
    protected void beforeModify(IVOrdenListaCCDTO dto) throws RuleException, BusinessException {
        IVOrdenListaCCDTO old = null;
        if (dto == null) {
            throw new BusinessException(ClassIdEnum.CLASS_0004, GenericErrorEnum.ERROR_0001);
        }

        if (dto.getCodSeq() == null) {
            throw new BusinessException(ClassIdEnum.CLASS_0004, GenericErrorEnum.ERROR_0002, COD_SEQ);
        }

        if (dto.getCodSeq().intValue() <= 0) {
            throw new BusinessException(ClassIdEnum.CLASS_0004, GenericErrorEnum.ERROR_0005, COD_SEQ);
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
        // No queremos lanzar ningún error si no hay resultado.
    }

    private void insertarStock(IVOrdenListaCCDTO dto) throws BusinessException, RuleException {
        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades());
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }

        if (dto.getOrden().getIndOrden() != null && dto.getOrden().getIndOrden().intValue() == TipoOrdenesEnum.ALMACEN_ALMACEN.getValue()) {
            IVStocksCCDTO stock = new IVStocksCCDTO();
            stock.setArticulo(dto.getArticulo());
            stock.setAlmacen(new IVAlmacenCCDTO(dto.getOrden().getCodDestino(), null, null));
            stock.setUnidades(dto.getNumUnidades());

            // solo para movimiento con atributos.
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos() >= 1 && dto.getAtributosSeleccionados() != null
                    && !dto.getAtributosSeleccionados().isEmpty()) {
                stock.setAtributos(new ArrayList<>());
                for (IVStocksAtributosCCDTO item : dto.getAtributosSeleccionados()) {
                    item.setNewCodAlmacen(stock.getAlmacen().getId());
                    stock.getAtributos().add(item);
                }
            }
            stock.setCodOrden(dto.getCodOrden());
            ivStocksCCBusiness.create(stock);
        }
    }

    public void setIvStocksCCBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        this.ivStocksCCBusiness = ivStocksCCBusiness;
    }

}
