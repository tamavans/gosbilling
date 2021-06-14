package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.FelixTemplatePRDTO;
import es.gossan.gosbilling.provision.pr.mapper.FelixTemplatePRMapper;

public interface IFelixTemplatePRBusiness extends IBasicBusiness<FelixTemplatePRDTO, FelixTemplatePRMapper> {

    void saveAll(List<FelixTemplatePRDTO> dto) throws BusinessException, RuleException;
}
