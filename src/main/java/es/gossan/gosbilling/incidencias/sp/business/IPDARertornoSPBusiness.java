package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.incidencias.sp.dto.PDARertornoSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.PDARertornoSPMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPDARertornoSPBusiness extends IBasicBusiness<PDARertornoSPDTO, PDARertornoSPMapper> {

    List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws BusinessException;
}