package es.gossan.gosbilling.param.gs.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.mapper.ParamGSMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IParamGSBusiness extends IBasicBusiness<ParamGSDTO, ParamGSMapper> {

    ParamGSDTO obtenerParametro(FinalParamGSEnum param) throws BusinessException;

    ParamGSDTO obtenerParametro(String param) throws BusinessException;
}