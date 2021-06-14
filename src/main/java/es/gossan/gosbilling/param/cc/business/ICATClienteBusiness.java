package es.gossan.gosbilling.param.cc.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.mapper.CATClienteMapper;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ICATClienteBusiness extends IBasicBusiness<CATClienteDTO, CATClienteMapper> {

    CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws BusinessException;

    CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws BusinessException;
}
