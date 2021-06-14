package es.gossan.gosbilling.clientes.cc.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteBloqueoCCMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IClienteBloqueoCCBusiness extends IBasicBusiness<ClienteBloqueoCCDTO, ClienteBloqueoCCMapper> {

    long bloqueado(ClienteBloqueoCCDTO dto) throws BusinessException;

    void bloquearPorIncidencia(ClienteBloqueoCCDTO dto) throws BusinessException;
}