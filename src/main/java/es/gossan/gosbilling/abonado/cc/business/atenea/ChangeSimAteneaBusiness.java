package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface ChangeSimAteneaBusiness extends Serializable {

    void changeSIM(Long codAbonado, String newIccid, boolean charge) throws RuleException, BusinessException;
}
