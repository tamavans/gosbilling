package es.gossan.gosbilling.simulacion.facturas.bi.business;

import java.sql.SQLException;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionAbonadoBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionConceptoBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionBIMapper;

public class FacturaSimulacionBIBusiness extends AdapterBasicBusiness<FacturaSimulacionBIDTO, FacturaSimulacionBIMapper>
        implements IFacturaSimulacionBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 7650490256948514481L;

    private static final Logger logger = Logger.getLogger(FacturaSimulacionBIBusiness.class);

    private IFacturaSimulacionAbonadoBIBusiness facturaSimulacionAbonadoBIBusiness;
    private IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaSimulacionBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        if (dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterDelete(FacturaSimulacionBIDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        facturaSimulacionAbonadoBIBusiness.delete(new FacturaSimulacionAbonadoBIDTO(dto.getId()));
        facturaSimulacionConceptoBIBusiness.delete(new FacturaSimulacionConceptoBIDTO(dto.getId()));
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long facturasProcesadas(FacturaSimulacionBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }
            return getDao().facturasProcesadas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<FacturaBIDTO> findLikeFactura(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }

            FacturaBIDTO f = new FacturaBIDTO() {
                private static final long serialVersionUID = 1125412543452356L;

                @SuppressWarnings("unused")
                public final List<DomainDTO> getListadoDominio() {
                    return JSFUtils.instance.getUser().getDominios();
                }
            };

            try {
                BeanUtils.copyProperties(f, dto);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            return getDao().findLikeFactura(f);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int borrarTodasSimulaciones() throws BusinessException {
        try {
            facturaSimulacionAbonadoBIBusiness.deleteAll();
            facturaSimulacionConceptoBIBusiness.deleteAll();
            return getDao().deleteAll();
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public FacturaSimulacionBIDTO totalesFacturas(FacturaSimulacionBIDTO dto) throws BusinessException {
        try {
            return getDao().totalesFacturas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteCiclo(FacturaSimulacionBIDTO dto) throws BusinessException {
        try {
            getDao().deleteCiclo(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the facturaSimulacionAbonadoBIBusiness
     */
    public IFacturaSimulacionAbonadoBIBusiness getFacturaSimulacionAbonadoBIBusiness() {
        return facturaSimulacionAbonadoBIBusiness;
    }

    /**
     * @param facturaSimulacionAbonadoBIBusiness
     *            the facturaSimulacionAbonadoBIBusiness to set
     */
    public void setFacturaSimulacionAbonadoBIBusiness(IFacturaSimulacionAbonadoBIBusiness facturaSimulacionAbonadoBIBusiness) {
        this.facturaSimulacionAbonadoBIBusiness = facturaSimulacionAbonadoBIBusiness;
    }

    /**
     * @return the facturaSimulacionConceptoBIBusiness
     */
    public IFacturaSimulacionConceptoBIBusiness getFacturaSimulacionConceptoBIBusiness() {
        return facturaSimulacionConceptoBIBusiness;
    }

    /**
     * @param facturaSimulacionConceptoBIBusiness
     *            the facturaSimulacionConceptoBIBusiness to set
     */
    public void setFacturaSimulacionConceptoBIBusiness(IFacturaSimulacionConceptoBIBusiness facturaSimulacionConceptoBIBusiness) {
        this.facturaSimulacionConceptoBIBusiness = facturaSimulacionConceptoBIBusiness;
    }

}