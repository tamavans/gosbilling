package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteAgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteAgrupacionesMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPaqueteAgrupacionesMKBusiness extends IBasicBusiness<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper> {

    void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws BusinessException;
}