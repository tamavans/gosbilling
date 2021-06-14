package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.it.atenea.model.line.update.UpdateLine;

public interface UpdateSubscriberAteneaBusiness extends Serializable {

    void update(AbonadosCCDTO subscriber, UpdateLine updatePackageAtenea) throws RuleException, BusinessException;
}
