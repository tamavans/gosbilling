package es.gossan.gosbilling.provision.pr.business;

import java.util.Map;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.provision.pr.dto.ServiciosAteneaPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServiciosAteneaPRMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IServiciosAteneaPRBusiness extends IBasicBusiness<ServiciosAteneaPRDTO, ServiciosAteneaPRMapper> {

    Map<Long, ServiciosAteneaPRDTO> mapServicicesByPackage(long codPaquete) throws BusinessException;
}