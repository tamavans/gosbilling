package es.gossan.gosbilling.abonado.cc.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoGolixCCMapper;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;

public class AbonadoGolixCCBusiness extends AdapterBasicBusiness<AbonadoGolixCCDTO, AbonadoGolixCCMapper> implements IAbonadoGolixCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 6667389968555705662L;

    @Override
    public void init() {

    }

    @Override
    protected void beforeDelete(AbonadoGolixCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeDelete(dto);
    }

    @Override
    protected void beforeCreate(AbonadoGolixCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        super.beforeCreate(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeModify(AbonadoGolixCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeModify(dto);

        validarValues(dto);
    }

    @Override
    protected void beforeFindById(AbonadoGolixCCDTO dto) throws RuleException, BusinessException {
        validarAbonado(dto);

        dto.setId(dto.getAbonado().getId());

        super.beforeFindById(dto);
    }

    private void validarValues(AbonadoGolixCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getSerialNumber())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_SERIAL_NUMBER));
        }

        if (StringUtils.isBlank(dto.getIdHogar())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_PROVISION_GOLIX_VALIDATION_ID_HOGAR));
        }
    }

    private void validarAbonado(AbonadoGolixCCDTO dto) throws BusinessException {
        if (dto.getAbonado() == null || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha informado el abonado o el id del abonado es nulo");
        }
    }

    @Override
    public void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
            if (dto.getAbonadoGolix() == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha informado el abonadoGolix");
            }

            dto.getAbonadoGolix().setAbonado(new AbonadosCCDTO(dto.getId()));

            create(dto.getAbonadoGolix());
        }
    }

    @Override
    public void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException {
        if (dtoOld.getCodProvision() != null && dtoOld.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
            abonadosCCBusinessBeforeDelete(dtoOld);
        }

        abonadosCCBusinessBeforeCreate(dto);
    }

    @Override
    public void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
            dto.setAbonadoGolix(new AbonadoGolixCCDTO());
            dto.getAbonadoGolix().setAbonado(new AbonadosCCDTO(dto.getId()));
            dto.setAbonadoGolix(findById(dto.getAbonadoGolix()));
        }
    }

    @Override
    public void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException {
        AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
        abonadoGolix.setAbonado(new AbonadosCCDTO(dto.getId()));
        delete(abonadoGolix);
    }
}
