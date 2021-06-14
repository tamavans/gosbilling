package es.gossan.gosbilling.cajas.co.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;
import es.gossan.gosbilling.cajas.co.mapper.OperacionesCajaCOMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IOperacionesCajaCOBusiness extends IBasicBusiness<OperacionesCajaCODTO, OperacionesCajaCOMapper> {

    double calcularTotalEnCaja(OperacionesCajaCODTO dto) throws BusinessException;
}