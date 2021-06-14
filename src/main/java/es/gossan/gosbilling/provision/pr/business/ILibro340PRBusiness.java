package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.provision.pr.dto.Libro340PRDTO;
import es.gossan.gosbilling.provision.pr.mapper.Libro340PRMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ILibro340PRBusiness extends IBasicBusiness<Libro340PRDTO, Libro340PRMapper> {

    Integer consultaSecuencia(Libro340PRDTO dto) throws BusinessException;
}