package es.gossan.gosbilling.direccion.cc.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.direccion.cc.dto.CallCallesCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.CallCallesCCMapper;

public class CallCallesCCBusiness extends AdapterBasicBusiness<CallCallesCCDTO, CallCallesCCMapper> implements ICallCallesCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 818917199501383871L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CallCallesCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CALL_CALLES_VAL_NAME));
        }

        try {
            Long value = getDao().nombreUnico(dto);
            if (value != null && value.longValue() > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CALL_CALLES_VAL_NAME_UNICO));
            }
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }
}