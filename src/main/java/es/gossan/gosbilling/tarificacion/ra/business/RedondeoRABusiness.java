package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.tarificacion.ra.dto.RedondeoRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.RedondeoRAMapper;

public class RedondeoRABusiness extends AdapterBasicBusiness<RedondeoRADTO, RedondeoRAMapper> implements IRedondeoRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 3186176359692904567L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeModify(RedondeoRADTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto de entrada - dao:  # El dto es nulo - "
                    + getDao().getClass().getName());
        }
    }
}