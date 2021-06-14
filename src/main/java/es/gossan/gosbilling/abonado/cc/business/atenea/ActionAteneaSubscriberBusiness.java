package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;

public interface ActionAteneaSubscriberBusiness extends Serializable {

    void cancelNewLine(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void cancelPortability(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void lockNonPayment(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void lockLost(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void unLockStatus(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void cancelMigration(AbonadosCCDTO subscriber) throws RuleException, BusinessException;
}
