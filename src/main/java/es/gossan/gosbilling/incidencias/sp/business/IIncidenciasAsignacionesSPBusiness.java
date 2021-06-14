package es.gossan.gosbilling.incidencias.sp.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAsignacionesSPMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasAsignacionesSPBusiness extends IBasicBusiness<IncidenciasAsignacionesSPDTO, IncidenciasAsignacionesSPMapper> {

    void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws BusinessException;

    void deleteIncidencia(long id) throws BusinessException;
}