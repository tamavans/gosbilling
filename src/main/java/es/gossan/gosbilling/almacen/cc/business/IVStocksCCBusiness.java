package es.gossan.gosbilling.almacen.cc.business;

import java.sql.SQLException;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVStocksCCMapper;

public class IVStocksCCBusiness extends AdapterBasicBusiness<IVStocksCCDTO, IVStocksCCMapper> implements IIVStocksCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -3735376017551452245L;

    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVStocksCCDTO dto) throws RuleException, BusinessException {
    }

    @Override
    protected IVStocksCCDTO doCreate(IVStocksCCDTO dto) throws BusinessInternalException {
        try {
            if (getDao().exsist(dto) < 1) {
                return super.doCreate(dto);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return dto;
    }

    @Override
    protected void afterCreate(IVStocksCCDTO dto, IVStocksCCDTO created) throws RuleException, BusinessException {
        IVArticulosCCDTO articulo;
        int seq = 0;
        super.afterCreate(dto, created);

        if (dto != null) {
            try {

                if (dto.getAtributos() == null || dto.getAtributos().isEmpty()) {
                    Integer val = getDao().calcularSeqMaxima(dto);
                    seq = (val != null) ? val.intValue() + 1 : 1;
                    val = null;
                    articulo = ivArticulosCCBusiness.findById(dto.getArticulo());
                    for (double i = 0, MMAX = dto.getUnidades() != null ? dto.getUnidades() : 1; i < MMAX; i++) {
                        // Si no tiene atributos no se crean.
                        for (int j = 0, max = (articulo != null && articulo.getNumAtributos() != null) ? articulo.getNumAtributos().intValue() : 0; j < max; j++) {
                            if (j == 0) {
                                ivStocksAtributosCCBusiness.create(new IVStocksAtributosCCDTO((long) (seq + i), dto, (long) (j + 1), null, null,
                                        false, dto.getCodOrden()));
                            } else {
                                ivStocksAtributosCCBusiness.create(new IVStocksAtributosCCDTO((long) (seq + i), dto, (long) (j + 1), null, null,
                                        false));
                            }
                        }
                    }
                } else {
                    // Caso almacen --> Almacen; tipo orden 3
                    Integer val = getDao().calcularSeqMaxima(dto); // Articulo y almacen nuevo
                    seq = (val != null) ? val.intValue() + 1 : 1;
                    val = null;
                    for (IVStocksAtributosCCDTO item : dto.getAtributos()) {
                        item.setNewCodSeq((long) seq);
                        // item.setCodOrden(dto.getCodOrden()); en principio lo anulamos por que nos interesa mantener la orden del proveedor.
                        ivStocksAtributosCCBusiness.actualizarAlmacen2Almacen(item); // update del viejo al nuevo. Actualizamos almacen y secuencia.
                        seq++;
                    }

                }
            } catch (GossanMapperException e) {
                throw new BusinessException(e.getMessage(), e);
            } catch (SQLException e) {
                throw new BusinessException(e.getMessage(), e);
            }
        }
    }

    @Override
    protected void beforeFindById(IVStocksCCDTO dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindById(IVStocksCCDTO dto) throws RuleException, BusinessException {
        dto.setAtributos(ivStocksAtributosCCBusiness.findWithAbonado(new IVStocksAtributosCCDTO(dto)));
    }

    @Override
    protected void beforeModify(IVStocksCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getArticulo() == null || dto.getArticulo().getId() == null || dto.getArticulo().getId().intValue() <= 0
                || dto.getAlmacen() == null || dto.getAlmacen().getId() == null || dto.getAlmacen().getId().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto de entrada - dao: "
                    + getDao().getClass().getName());
        }
    }

    /**
     * @return the ivArticulosCCBusiness
     */
    public IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    /**
     * @param ivArticulosCCBusiness
     *            the ivArticulosCCBusiness to set
     */
    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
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

    /**
     * {@inheritDoc}
     */
    @Override
    public Double calcularTotal(IVStocksCCDTO dto) throws BusinessException {
        Double value = null;
        try {
            // value = getDao().calcularTotal(dto);
            Double entradas = getDao().calcularEntradasTotales(dto);
            Double salidas = getDao().calcularSalidasTotales(dto);
            value = ((entradas != null) ? entradas.doubleValue() : 0) - ((salidas != null) ? salidas.doubleValue() : 0);
        } catch (GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
        return value != null ? value : 0d;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Double calcularAsignados(IVStocksCCDTO dto) throws BusinessException {
        Double value = null;
        try {
            if (dto.getArticulo().getNumAtributos() == null) {
                dto.setArticulo(ivArticulosCCBusiness.findById(dto.getArticulo()));
            }
            if (dto.getArticulo().getNumAtributos() != null && dto.getArticulo().getNumAtributos().intValue() > 0) {
                value = 0d;
                Integer i = getDao().calcularAsignados(dto);
                if (i != null) {
                    value = i.doubleValue();
                }
            } else {
                value = getDao().calcularSalidasTotales(dto);
                Double entradasSinProveedor = getDao().calcularEntradasTotalesMenosProveedor(dto);
                value = (value != null ? value : 0d) - (entradasSinProveedor != null ? entradasSinProveedor : 0d);
            }
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
        return value != null ? value : 0d;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer calcularLibres(IVStocksCCDTO dto) throws BusinessException {
        Integer value = null;
        try {
            value = getDao().calcularLibres(dto);
        } catch (GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
        return value != null ? value : 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer calcularSinReferencia(IVStocksCCDTO dto) throws BusinessException {
        Integer value = null;
        try {
            value = getDao().calcularSinReferencia(dto);
        } catch (GossanMapperException e) {
            throw new BusinessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
        return value != null ? value : 0;
    }

}
