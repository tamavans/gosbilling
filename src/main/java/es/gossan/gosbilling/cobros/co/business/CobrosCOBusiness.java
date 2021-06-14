package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.CobroCODTO;

public interface CobrosCOBusiness {
    void chargesCreditCard(CobroCODTO cobro) throws BusinessException, RuleException;
}
