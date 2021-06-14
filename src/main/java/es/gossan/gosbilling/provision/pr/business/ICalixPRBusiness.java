package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.provision.pr.mapper.CalixPRMapper;
import es.gossan.pr.dto.CalixPRDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICalixPRBusiness extends IBasicBusiness<CalixPRDTO, CalixPRMapper> {

    List<CalixPRDTO> findByLocalidad(long localidad) throws BusinessException;
}