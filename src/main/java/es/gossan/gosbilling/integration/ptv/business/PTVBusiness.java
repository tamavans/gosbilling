package es.gossan.gosbilling.integration.ptv.business;

import java.util.List;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.it.telecom.ptv.model.GetBonosResponse;
import es.gossan.it.telecom.ptv.model.GetTarifasResponse;

public interface PTVBusiness {

    Optional<List<GetTarifasResponse>> getTarifas() throws BusinessException;

    Optional<List<GetBonosResponse>> getBonos() throws BusinessException;

    void init();

}