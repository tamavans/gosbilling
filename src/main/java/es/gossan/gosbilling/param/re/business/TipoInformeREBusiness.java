package es.gossan.gosbilling.param.re.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;
import es.gossan.gosbilling.param.re.mapper.TipoInformeREMapper;

public class TipoInformeREBusiness extends AdapterBasicBusiness<TipoInformeREDTO, TipoInformeREMapper> implements ITipoInformeREBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7179667854211904912L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(TipoInformeREDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateRE(dto);
    }

    @Override
    protected void beforeModify(TipoInformeREDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateRE(dto);
    }

    /**
     * validar informes antes de la persistencia.
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    private void validateRE(TipoInformeREDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_TIPO_VAL_NAME));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_TIPO_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    protected void beforeDelete(TipoInformeREDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_TIP_INF));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        }
    }
}
