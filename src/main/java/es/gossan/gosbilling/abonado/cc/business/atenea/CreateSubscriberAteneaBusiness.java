package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;

public interface CreateSubscriberAteneaBusiness extends Serializable {

    void create(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException;

    void fixSubscriber(AbonadosCCDTO subscriber, String orderId) throws RuleException, BusinessException;
}
