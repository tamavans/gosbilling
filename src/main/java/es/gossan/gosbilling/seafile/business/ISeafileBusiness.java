package es.gossan.gosbilling.seafile.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;

public interface ISeafileBusiness {

    List<SeafileDTO> listUser(RequestSeafileDTO dto) throws BusinessException;

    SeafileDTO infoUser(RequestSeafileDTO dto) throws BusinessException;

    void createUser(RequestSeafileDTO dto) throws BusinessException, RuleException;

    void modifyUser(RequestSeafileDTO dto) throws BusinessException, RuleException;

    void deleteUser(RequestSeafileDTO dto) throws BusinessException;
}
