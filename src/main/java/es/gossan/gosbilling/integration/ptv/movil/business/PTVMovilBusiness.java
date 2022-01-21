package es.gossan.gosbilling.integration.ptv.movil.business;

import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.it.telecom.ptv.rest.movil.client.model.Linea;
import es.gossan.it.telecom.ptv.rest.movil.client.model.LineasGetBonusPtvResponse;

public interface PTVMovilBusiness {

    Optional<LineasGetBonusPtvResponse> getBonusPtv() throws BusinessException;

    void init();

    Optional<Linea> advancedFind(String telefono) throws BusinessException;

}