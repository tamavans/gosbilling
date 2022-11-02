package es.gossan.gosbilling.ge.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;
import es.gossan.gosbilling.ge.mapper.MotivosOperGEMapper;

public class MotivosOperGEBusiness extends AdapterBasicBusiness<MotivosOperGEDTO, MotivosOperGEMapper> implements IMotivosOperGEBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4779799704187143214L;

    @Override
    public void init() {
    }

    private void validate(MotivosOperGEDTO dto) throws RuleException, BusinessException {
        try {
            if (dto.getOperacion() == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_FIELD_OPERACION)));
            }

            if (StringUtils.isBlank(dto.getName())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_FIELD_MOTIVO)));
            } else {
                dto.setName(dto.getName().trim());
            }

            if (dto.getVisible() == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GE_MOTIVOS_OPERACION_FIELD_VISIBLE)));
            }

            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(MotivosOperGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(MotivosOperGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(MotivosOperGEDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }
}