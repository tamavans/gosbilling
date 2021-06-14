package es.gossan.gosbilling.provision.pr.business;

import java.util.List;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.PaqueteServicioGolixPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.PaqueteServicioGolixPRMapper;

public interface IPaqueteServicioGolixPRBusiness extends IBasicBusiness<PaqueteServicioGolixPRDTO, PaqueteServicioGolixPRMapper> {

    void modifyAll(List<PaqueteServicioGolixPRDTO> dto) throws BusinessException, RuleException;

    void createAll(List<PaqueteServicioGolixPRDTO> dto) throws BusinessException, RuleException;

}