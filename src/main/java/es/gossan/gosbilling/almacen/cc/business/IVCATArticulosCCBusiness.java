package es.gossan.gosbilling.almacen.cc.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVCATArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVCATArticulosCCMapper;

public class IVCATArticulosCCBusiness extends AdapterBasicBusiness<IVCATArticulosCCDTO, IVCATArticulosCCMapper> implements IIVCATArticulosCCBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6996513674855617247L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IVCATArticulosCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(IVCATArticulosCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    private void validar(IVCATArticulosCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CAT_ARTICULO_NAME_REQUIRED));
        }

        Long count = null;
        try {
            count = getDao().exists(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        if (count != null && count.longValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CAT_ARTICULO_NAME_EXISTS));
        }
    }

    @Override
    protected void beforeDelete(IVCATArticulosCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        Long count = null;
        try {
            count = getDao().isUsed(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (count != null && count.longValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CAT_ARTICULO_DEL_IN_USE));
        }
    }
}
