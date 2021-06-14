package es.gossan.gosbilling.clientes.cc.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteFacturasCCMapper;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IClienteFacturasCCBusiness extends IBasicBusiness<ClienteFacturasCCDTO, ClienteFacturasCCMapper> {
    List<String> validarDelete(ClienteFacturasCCDTO dto) throws BusinessException;
}