package es.gossan.gosbilling.direccion.cc.mapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio DireccionCC. * *
 * 
 * @author jmsanchezmartagon
 */
public interface DireccionCCMapper extends BaseMapperInterface<DireccionCCDTO> {

    DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException;

}