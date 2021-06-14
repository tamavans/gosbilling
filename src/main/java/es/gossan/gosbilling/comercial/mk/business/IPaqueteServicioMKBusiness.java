package es.gossan.gosbilling.comercial.mk.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteServicioMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPaqueteServicioMKBusiness extends IBasicBusiness<PaqueteServicioMKDTO, PaqueteServicioMKMapper> {

    void modifyAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException;

    void createAll(List<PaqueteServicioMKDTO> servicios) throws BusinessException, RuleException;

    void borrarPorPaquete(PaqueteServicioMKDTO dto) throws BusinessException;
}