package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.ServicioGolixPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioGolixPRMapper;

public interface IServicioGolixPRBusiness extends IBasicBusiness<ServicioGolixPRDTO, ServicioGolixPRMapper> {

    void modifyAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException;

    void createAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException;

    void deleteAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException;

}