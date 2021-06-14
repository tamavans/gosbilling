package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.comercial.mk.mapper.GRPServicioConceptoMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IGRPServicioConceptoBusiness extends IBasicBusiness<GRPServicioConceptoDTO, GRPServicioConceptoMapper> {

    GRPServicioConceptoDTO obtenerIntervalo(GRPServicioConceptoDTO dto) throws BusinessException;
}