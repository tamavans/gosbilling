package es.gossan.gosbilling.clientes.cc.business;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public interface IClienteCheckDomainBusiness extends Serializable {

    void comprobarDominio(ClienteCCDTO dto) throws RuleException, BusinessException;
}
