package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.AgrupacionesDescuentosMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAgrupacionesDescuentosMKBusiness extends IBasicBusiness<AgrupacionesDescuentosMKDTO, AgrupacionesDescuentosMKMapper> {

    void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws BusinessException;

    void persistirRelacion(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException;
}