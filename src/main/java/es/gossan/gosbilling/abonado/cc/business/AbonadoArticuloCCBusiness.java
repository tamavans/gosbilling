package es.gossan.gosbilling.abonado.cc.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoArticuloCCMapper;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;

public class AbonadoArticuloCCBusiness extends AdapterBasicBusiness<AbonadoArticuloCCDTO, AbonadoArticuloCCMapper>
        implements IAbonadoArticuloCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7356091892572615402L;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected AbonadoArticuloCCDTO doCreate(AbonadoArticuloCCDTO dto) throws BusinessInternalException {

        long codSec = 0l;

        try {

            if (dto.getId() == null && dto.getEquipo() != null) { // solo si tiene stock
                // Es una operación de alta.
                IVStocksAtributosCCDTO item = new IVStocksAtributosCCDTO();
                item.setCodAtributo(1l);
                item.setStock(dto.getEquipo().getStock());
                item.setTxtAtributo(dto.getRefArticulo());
                if (dto.getEquipo().getCodSeq() != null && dto.getEquipo().getCodSeq().intValue() > 0) {
                    item.setCodSeq(dto.getEquipo().getCodSeq());
                }

                List<IVStocksAtributosCCDTO> listado = ivStocksAtributosCCBusiness.find(item);
                if (listado != null && listado.size() == 1) {
                    item = listado.get(0);
                    item.setCodAbonado(dto.getAbonado().getId());
                    ivStocksAtributosCCBusiness.modify(item);
                }
            }

            codSec = getDao().existeAbonadoArticulo(dto);

            dto.setId(codSec + 1);

            super.doCreate(dto);
        } catch (SQLException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        } catch (GossanMapperException e) {
            throw new BusinessInternalException(e.getMessage(), e);
        }

        return dto;
    }

    @Override
    protected void beforeModify(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        dto.setIndSnmpCiclico(0);
        dto.setNumReintentosSnmp(0l);
        dto.setNumSegundosCiclo(0l);
        dto.setMarcaDesinstalar(false);
        dto.setRefArticulo(StringUtils.trim(dto.getRefArticulo()));
        dto.setNumSerie(StringUtils.trim(dto.getNumSerie()));

        AbonadoArticuloCCDTO orig;
        try {
            orig = getDao().getById(dto);
            dto.setMarcaDesinstalar(orig.getFecDesinst() == null && dto.getFecDesinst() != null);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void afterModify(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException {
        // TODO Auto-generated method stub
        super.afterModify(dto);

        if (dto.getFecDesinst() != null && dto.isMarcaDesinstalar()) {
            // TXT_ATRIBUTO = ?, COD_ABONADO = ? WHERE COD_ARTICULO = ? AND COD_ALMACEN = ? AND COD_SEQ = ? AND COD_ATRIBUTO =?
            if (dto.getEquipo() != null && dto.getEquipo().getTxtAtributo() != null && dto.getEquipo().getStock() != null
                    && dto.getEquipo().getStock().getAlmacen() != null && dto.getEquipo().getStock().getArticulo() != null
                    && dto.getEquipo().getStock().getAlmacen().getId() != null && dto.getEquipo().getStock().getArticulo().getId() != null
                    && dto.getEquipo().getCodSeq() != null && dto.getEquipo().getCodAtributo() != null) {
                dto.getEquipo().setCodAbonado(null);
                ivStocksAtributosCCBusiness.modify(dto.getEquipo());
            }
        }
    }

    @Override
    protected void beforeCreate(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        dto.setIndSnmpCiclico(0);
        dto.setNumReintentosSnmp(0l);
        dto.setNumSegundosCiclo(0l);
        dto.setRefArticulo(StringUtils.trim(dto.getRefArticulo()));
        dto.setNumSerie(StringUtils.trim(dto.getNumSerie()));
    }

    @Override
    protected void afterDelete(AbonadoArticuloCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        if (dto.getEquipo() != null && dto.getEquipo().getTxtAtributo() != null && dto.getEquipo().getStock() != null
                && dto.getEquipo().getStock().getAlmacen() != null && dto.getEquipo().getStock().getArticulo() != null
                && dto.getEquipo().getStock().getAlmacen().getId() != null && dto.getEquipo().getStock().getArticulo().getId() != null
                && dto.getEquipo().getCodSeq() != null && dto.getEquipo().getCodAtributo() != null) {
            dto.getEquipo().setCodAbonado(null);
            ivStocksAtributosCCBusiness.modify(dto.getEquipo());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarProcesoEnvio(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodUltimaAlarma() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().actualizarProcesoEnvio(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null || dto.getArticulosAFiltrar() == null || dto.getAbonado() == null || dto.getAbonado().getCliente() == null
                || dto.getAbonado().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerArticulosInstalados(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * Devuelve todas las referencias de los artículos asociados al cliente a través de sus abonados.
     */
    public List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getCliente() == null || dto.getAbonado().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros. Código de Cliente");
        }
        try {
            return getDao().obtenerMacClientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the ivStocksAtributosCCBusiness
     */
    public IIVStocksAtributosCCBusiness getIvStocksAtributosCCBusiness() {
        return ivStocksAtributosCCBusiness;
    }

    /**
     * @param ivStocksAtributosCCBusiness
     *            the ivStocksAtributosCCBusiness to set
     */
    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }
}