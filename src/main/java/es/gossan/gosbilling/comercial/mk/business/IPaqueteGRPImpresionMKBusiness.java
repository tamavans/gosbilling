package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteGRPImpresionMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteGRPImpresionMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPaqueteGRPImpresionMKBusiness extends IBasicBusiness<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper> {

    void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws BusinessException;
}