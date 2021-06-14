package es.gossan.gosbilling.callcenter.cl.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.PantallaCLMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPantallaCLBusiness extends IBasicBusiness<PantallaCLDTO, PantallaCLMapper> {

    void deleteAll(Long codAsistente) throws RuleException, BusinessException;
}