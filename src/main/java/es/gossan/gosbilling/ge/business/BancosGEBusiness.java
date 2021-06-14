package es.gossan.gosbilling.ge.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.dto.BancosGEDTO;
import es.gossan.gosbilling.ge.mapper.BancosGEMapper;

public class BancosGEBusiness extends AdapterBasicBusiness<BancosGEDTO, BancosGEMapper> implements IBancosGEBusiness {
    /**
     * serial uid
     * 
     */
    private static final long serialVersionUID = -1165281877642835358L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(BancosGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validarDatosBanco(dto);
    }

    @Override
    protected void beforeModify(BancosGEDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodBanco())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
        validarDatosBanco(dto);
    }

    @Override
    protected void beforeFindById(BancosGEDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodBanco())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
    }

    @Override
    protected void beforeDelete(BancosGEDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodBanco())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
    }

    /**
     * @param dto
     * @throws RuleException
     */
    private void validarDatosBanco(BancosGEDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getCodBanco()) || StringUtils.length(dto.getCodBanco()) > 10) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_COD_BANCO));
        }

        if (StringUtils.isBlank(dto.getName()) || StringUtils.length(dto.getName()) > 100) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_DES_BANCO));
        }

        if (StringUtils.isBlank(dto.getTxtSWIFT()) || StringUtils.length(dto.getTxtSWIFT()) > 11) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_BANCO_GE_VREQ_SWIFT));
        }
    }

}