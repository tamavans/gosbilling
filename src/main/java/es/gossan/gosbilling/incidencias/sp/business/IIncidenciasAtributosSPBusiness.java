package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAtributosSPMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasAtributosSPBusiness extends IBasicBusiness<IncidenciasAtributosSPDTO, IncidenciasAtributosSPMapper> {

    List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws BusinessException;
}