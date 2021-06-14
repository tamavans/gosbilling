package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public interface ChangeSubscriberAteneaBusiness extends Serializable {

    public void changeCustomer(AbonadosCCDTO subscriber) throws RuleException, BusinessException;
}
