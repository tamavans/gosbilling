package es.gossan.gosbilling.integration.iptv.business;

import java.io.Serializable;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.integration.iptv.dto.IPTVIntegrationDTO;

public interface IIPTVIntegrationBusiness extends Serializable {

    void createUser(IPTVIntegrationDTO dto) throws RuleException, BusinessException;

    void createUserPackage(IPTVIntegrationDTO dto) throws RuleException, BusinessException;

    void deleteUser(IPTVIntegrationDTO dto) throws BusinessException;

    boolean existsUser(IPTVIntegrationDTO dto) throws BusinessException;

}
