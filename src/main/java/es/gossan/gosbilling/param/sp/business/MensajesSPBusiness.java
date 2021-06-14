package es.gossan.gosbilling.param.sp.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.sp.dto.MensajesSPDTO;
import es.gossan.gosbilling.param.sp.mapper.MensajesSPMapper;

public class MensajesSPBusiness extends AdapterBasicBusiness<MensajesSPDTO, MensajesSPMapper> implements IMensajesSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -8106380473782826888L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(MensajesSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateEstadosSP(dto);
    }

    @Override
    protected void beforeModify(MensajesSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateEstadosSP(dto);
    }

    private void validateEstadosSP(MensajesSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_MENSAJES_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_MENSAJES_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}
