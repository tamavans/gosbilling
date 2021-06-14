package es.gossan.core.mail.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public interface IConfigMailBusiness {
    ConfigMailDTO ofGsParam() throws BusinessException;

    ConfigMailDTO ofCliente(ClienteCCDTO cliente) throws BusinessException;
}
