package es.gossan.gosbilling.integracion.tvplus.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.integracion.tvplus.dto.ParamValuesTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.PlanTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusAbstractDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusDTO;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusReadDTO;

public interface ITVPlusBusiness {

    UserTVPlusDTO createUser(UserTVPlusDTO dto) throws RuleException, BusinessException;

    UserTVPlusReadDTO updateUser(UserTVPlusDTO dto) throws RuleException, BusinessException;

    UserTVPlusReadDTO getUser(UserTVPlusAbstractDTO dto) throws BusinessException;

    List<PlanTVPlusDTO> getPlans() throws BusinessException;

    List<ParamValuesTVPlusDTO> statusUser() throws BusinessException;

    UserTVPlusReadDTO deleteUser(UserTVPlusAbstractDTO dto) throws BusinessException;
}
