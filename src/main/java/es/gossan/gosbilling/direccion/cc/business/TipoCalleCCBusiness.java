package es.gossan.gosbilling.direccion.cc.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.TipoCalleCCMapper;

public class TipoCalleCCBusiness extends AdapterBasicBusiness<TipoCalleCCDTO, TipoCalleCCMapper> implements ITipoCalleCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -1050030531779073019L;

    @Override
    public void init() {
        // No hacemos nada
    }

    private void validate(TipoCalleCCDTO dto) throws RuleException, BusinessException {

        int stringLength;

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getName())) > 10) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME), String.valueOf(stringLength),
                    String.valueOf(10)));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    protected void beforeCreate(TipoCalleCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validate(dto);
    }

    @Override
    protected void beforeModify(TipoCalleCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validate(dto);
    }

    @Override
    protected void beforeDelete(TipoCalleCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }
}