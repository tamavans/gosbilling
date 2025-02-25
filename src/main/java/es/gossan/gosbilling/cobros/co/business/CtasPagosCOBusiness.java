package es.gossan.gosbilling.cobros.co.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.dto.CtasPagosCODTO;
import es.gossan.gosbilling.cobros.co.mapper.CtasPagosCOMapper;

public class CtasPagosCOBusiness extends AdapterBasicBusiness<CtasPagosCODTO, CtasPagosCOMapper> implements ICtasPagosCOBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6512983150363965172L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CtasPagosCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);

        if (existsId(dto) > 0)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));

        CtasPagosCODTO tmp = new CtasPagosCODTO();
        tmp.setName(dto.getName());

        if (existsName(tmp) > 0)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
    }

    @Override
    protected void beforeModify(CtasPagosCODTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validate(dto);

        if (existsName(dto) > 0)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
    }

    private void validate(CtasPagosCODTO dto) throws RuleException {
        if (dto.getId() == null)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CTAS_PAGOS_FIELD_ID)));

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.ES_GOSSAN_GOSBILLING_CO_CTAS_PAGOS_FIELD_NAME)));

        afterValidate(dto);
    }

    private void afterValidate(CtasPagosCODTO dto) {
        dto.setName(StringUtils.trim(dto.getName()));
    }

    private Long existsName(CtasPagosCODTO dto) throws BusinessException {
        try {
            return getDao().existsName(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private Long existsId(CtasPagosCODTO dto) throws BusinessException {
        try {
            return getDao().existsId(dto);
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}