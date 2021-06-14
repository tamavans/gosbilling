package es.gossan.gosbilling.llamadas.ra.business;

import java.util.Date;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaCableMovilRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.LlamadaCableMovilRAMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ILlamadaCableMovilRABusiness extends IBasicBusiness<LlamadaCableMovilRADTO, LlamadaCableMovilRAMapper> {

    Date findIniLlamada(LlamadaCableMovilRADTO dto) throws BusinessException;
}