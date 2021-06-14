package es.gossan.gosbilling.param.sp.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;
import es.gossan.gosbilling.param.sp.mapper.NotificacionesSPMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface INotificacionesSPBusiness extends IBasicBusiness<NotificacionesSPDTO, NotificacionesSPMapper> {

    NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) throws BusinessException;

}
