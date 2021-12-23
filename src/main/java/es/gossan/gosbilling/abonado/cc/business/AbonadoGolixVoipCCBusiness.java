package es.gossan.gosbilling.abonado.cc.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixVoipCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoGolixVoipCCMapper;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;

public class AbonadoGolixVoipCCBusiness extends AdapterBasicBusiness<AbonadoGolixVoipCCDTO, AbonadoGolixVoipCCMapper>
        implements IAbonadoGolixVoipCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 6667389968555705662L;

    @Override
    public void init() {

    }

    @Override
    protected void beforeDelete(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeDelete(dto);
    }

    @Override
    protected void beforeCreate(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        super.beforeCreate(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeModify(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeModify(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeFindById(AbonadoGolixVoipCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeFindById(dto);
    }

    private void validarValues(AbonadoGolixVoipCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getDialContext())) {
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VOIP_VALIDATION_DIAL_CONTEXT));
        }
    }

    private void validarAbonado(AbonadoGolixVoipCCDTO dto) throws BusinessException {
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha informado el abonado o el id del abonado es nulo");
        }
    }

    @Override
    public void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {
            if (dto.getAbonadoGolixVoip() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha informado el abonadoGolixVoip");
            }

            dto.getAbonadoGolixVoip().setAbonado(new AbonadosCCDTO(dto.getId()));

            create(dto.getAbonadoGolixVoip());
        }
    }

    @Override
    public void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException {
        if (dtoOld.getCodProvision() != null && dtoOld.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {
            abonadosCCBusinessBeforeDelete(dtoOld);
        }

        abonadosCCBusinessBeforeCreate(dto);
    }

    @Override
    public void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {
            dto.setAbonadoGolixVoip(new AbonadoGolixVoipCCDTO());
            dto.getAbonadoGolixVoip().setAbonado(new AbonadosCCDTO(dto.getId()));
            dto.setAbonadoGolixVoip(findById(dto.getAbonadoGolixVoip()));
        }
    }

    @Override
    public void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException {
        AbonadoGolixVoipCCDTO abonadoGolixVoip = new AbonadoGolixVoipCCDTO();
        abonadoGolixVoip.setAbonado(new AbonadosCCDTO(dto.getId()));
        delete(abonadoGolixVoip);
    }
}
