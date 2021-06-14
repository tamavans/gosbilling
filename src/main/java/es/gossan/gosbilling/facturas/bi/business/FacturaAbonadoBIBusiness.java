package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.dto.FacturaAbonadoBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaAbonadoBIMapper;

public class FacturaAbonadoBIBusiness extends AdapterBasicBusiness<FacturaAbonadoBIDTO, FacturaAbonadoBIMapper> implements IFacturaAbonadoBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 511723823421987107L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaAbonadoBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        if (dto.getFactura() == null && dto.getFactura().getId() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto.id de entrada - dao: "
                    + getDao().getClass().getName());
        }
    }
}