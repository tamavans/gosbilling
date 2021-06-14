package es.gossan.gosbilling.integration.radius.business;

import java.io.Serializable;
import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusServiceDTO;
import es.gossan.gosbilling.integration.radius.dto.RadiusUserGroupDTO;

public interface IRadiusBusiness extends Serializable {

    RadiusDTO create(RadiusDTO entity) throws BusinessException, RuleException;

    void delete(RadiusDTO entity) throws BusinessException, RuleException;

    Boolean existe(RadiusDTO dto) throws BusinessException, RuleException;

    void disable(RadiusDTO dto) throws BusinessException, RuleException;

    void enable(RadiusDTO dto) throws BusinessException, RuleException;

    Boolean isEnable(RadiusDTO dto) throws BusinessException, RuleException;

    List<RadiusServiceDTO> services() throws BusinessException, RuleException;

    List<RadiusUserGroupDTO> userGroups() throws BusinessException, RuleException;

}
