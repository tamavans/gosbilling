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
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.mapper.TiposSPMapper;

public class TiposSPBusiness extends AdapterBasicBusiness<TiposSPDTO, TiposSPMapper> implements ITiposSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -4853842891153490615L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TiposSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateTiposSP(dto);
    }

    @Override
    protected void beforeModify(TiposSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateTiposSP(dto);
    }

    @Override
    protected void beforeDelete(TiposSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TIPOS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        }
    }

    private void validateTiposSP(TiposSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TIPOS_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_TIPOS_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}
