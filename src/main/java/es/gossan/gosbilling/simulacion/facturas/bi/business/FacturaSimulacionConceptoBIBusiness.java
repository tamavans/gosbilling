package es.gossan.gosbilling.simulacion.facturas.bi.business;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionConceptoBIDTO;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionConceptoBIMapper;

public class FacturaSimulacionConceptoBIBusiness extends AdapterBasicBusiness<FacturaSimulacionConceptoBIDTO, FacturaSimulacionConceptoBIMapper>
        implements IFacturaSimulacionConceptoBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 5034525914038331132L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaSimulacionConceptoBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        if (dto.getFactura() == null && dto.getFactura().getId() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto.id de entrada - dao: "
                    + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int deleteAll() throws BusinessException {
        try {
            return getDao().deleteAll();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}