package es.gossan.gosbilling.integration.ptv.ftth.business;

import java.util.List;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.it.telecom.ptv.ftth.client.model.ResponseGetRates;

public interface PTVFtthBusiness {

    void init();

    Optional<List<ResponseGetRates>> getRates() throws BusinessException;

}