package es.gossan.gosbilling.sms.cc.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.sms.cc.dto.SMSDTO;

public interface ISMSFacade {

    /**
     * realiza el envio de sms
     * 
     * @param smsdto
     * @throws BusinessException
     */

    void enviar(SMSDTO smsdto) throws BusinessException, RuleException;

    /**
     * consulta el credito
     * 
     * @param smsdto
     * @return
     * @throws BusinessException
     */
    SMSDTO consulta() throws BusinessException, RuleException;
}
