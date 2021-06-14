package es.gossan.gosbilling.integration.alea.golix.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;

public interface IGolixBusiness {

    List<String> templates() throws BusinessException;

}