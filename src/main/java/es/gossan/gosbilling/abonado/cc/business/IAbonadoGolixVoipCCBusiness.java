package es.gossan.gosbilling.abonado.cc.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixVoipCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoGolixVoipCCMapper;

public interface IAbonadoGolixVoipCCBusiness extends IBasicBusiness<AbonadoGolixVoipCCDTO, AbonadoGolixVoipCCMapper> {

    void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException;

    void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException;

    void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException;

    void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException;

}