package es.gossan.gosbilling.comercial.mk.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.ServiciosMKMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IServiciosMKBusiness extends IBasicBusiness<ServiciosMKDTO, ServiciosMKMapper> {

    void modifyAll(List<ServiciosMKDTO> servicios) throws RuleException, BusinessException;

    List<String> obtenerPaquetes(ServiciosMKDTO dto) throws BusinessException;

    List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws BusinessException;

    List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws BusinessException;
}