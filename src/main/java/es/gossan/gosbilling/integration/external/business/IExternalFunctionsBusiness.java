package es.gossan.gosbilling.integration.external.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.StreamDTO;

public interface IExternalFunctionsBusiness {

    void init();

    boolean isActive();

    StreamDTO generarRecibo(long numFactInterno, String numFactura) throws BusinessException;

}
