package es.gossan.gosbilling.callcenter.cl.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.BlackListCLMapper;

public class BlackListCLBusiness extends AdapterBasicBusiness<BlackListCLDTO, BlackListCLMapper> implements IBlackListCLBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -8127905305134378509L;

    @Override
    public void init() {
    }

    private boolean identificacionFiscalUnica(BlackListCLDTO dto) throws BusinessException {
        try {
            return !getDao().identificacionFiscalUnica(dto).isEmpty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validatedBefore(BlackListCLDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtNombre()) || StringUtils.isBlank(dto.getTxtIdentificadorFiscal())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }

        dto.setTxtIdentificadorFiscal(StringUtils.trim(dto.getTxtIdentificadorFiscal()));

        if (identificacionFiscalUnica(dto)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BLACK_LIST_IDENTIFICACION_FISCAL_DUPLICADA));
        }
    }

    protected void beforeCreate(BlackListCLDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validatedBefore(dto);
    };

    @Override
    protected void beforeModify(BlackListCLDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validatedBefore(dto);
    }

    public List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
        try {
            return getDao().findOR(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}