package es.gossan.gosbilling.operaciones.qe.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.operaciones.qe.dto.OperacionesQEDTO;
import es.gossan.gosbilling.operaciones.qe.mapper.OperacionesQEMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
@Deprecated
public interface IOperacionesQEBusiness extends IBasicBusiness<OperacionesQEDTO, OperacionesQEMapper> {

    int rehabilitarAbonado(OperacionesQEDTO dto) throws BusinessException;
}