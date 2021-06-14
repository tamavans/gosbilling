package es.gossan.gosbilling.direccion.cc.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.DireccionCCMapper;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IDireccionCCBusiness extends IBasicBusiness<DireccionCCDTO, DireccionCCMapper> {

    DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException;
}