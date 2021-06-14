package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;

public interface IPasarelaPagoCOBusiness {

    void sendPayEmailSMS(CarteraCODTO deuda) throws BusinessException, RuleException;

    void sendCharge(CarteraCODTO deuda) throws BusinessException, RuleException;
}
