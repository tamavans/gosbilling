package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface ContractAdditionalBonusBusiness extends Serializable {

    void crontract(Long customerId, Long subscriberId, Long[] selectedBonus) throws RuleException, BusinessException;
}
