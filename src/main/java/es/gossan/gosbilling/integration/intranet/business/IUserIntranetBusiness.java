package es.gossan.gosbilling.integration.intranet.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.integration.intranet.dto.UserIntranetDTO;

public interface IUserIntranetBusiness {

    void create(String username) throws BusinessException, RuleException;

    UserIntranetDTO find(String username) throws BusinessException, RuleException;

    void delete(String username) throws BusinessException, RuleException;

    boolean isActive();

    void modidfy(String oldUserName, String newUserName) throws BusinessException, RuleException;

}
