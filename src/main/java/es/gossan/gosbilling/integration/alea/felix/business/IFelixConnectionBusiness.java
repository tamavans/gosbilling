package es.gossan.gosbilling.integration.alea.felix.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.provision.pr.dto.FelixPRDTO;

public interface IFelixConnectionBusiness {

    FelixPRDTO getConnection() throws BusinessException, RuleException;

    FelixPRDTO getConnection(DireccionCCDTO direccion) throws BusinessException, RuleException;

    boolean isShareConn(FelixPRDTO conn);
}
