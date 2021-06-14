package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface RetryCreateLineAteneaBusiness extends Serializable {

    String send(Long codCliente, Long codAbonado) throws RuleException, BusinessException;
}
