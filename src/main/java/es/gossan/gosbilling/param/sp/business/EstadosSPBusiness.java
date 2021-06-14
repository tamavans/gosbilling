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
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.mapper.EstadosSPMapper;

public class EstadosSPBusiness extends AdapterBasicBusiness<EstadosSPDTO, EstadosSPMapper> implements IEstadosSPBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 2850089530835732523L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(EstadosSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateEstadosSP(dto);
    }

    @Override
    protected void beforeModify(EstadosSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateEstadosSP(dto);
    }

    @Override
    protected void beforeDelete(EstadosSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_ESTADOS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        }
    }

    private void validateEstadosSP(EstadosSPDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ESTADOS_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ESTADOS_VAL_DEF));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SP_ESTADOS_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}
