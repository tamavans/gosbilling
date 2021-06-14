package es.gossan.gosbilling.comercial.mk.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.ComercialMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.ComercialMKMapper;

public class ComercialMKBusiness extends AdapterBasicBusiness<ComercialMKDTO, ComercialMKMapper> implements IComercialMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 19462005097885998L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ComercialMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_NOMBRE));

        if (dto.getPlan() == null || dto.getPlan().getId() == null)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_PLAN));
    }

    @Override
    protected void beforeModify(ComercialMKDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (StringUtils.isBlank(dto.getName()))
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_NOMBRE));

        if (dto.getPlan() == null || dto.getPlan().getId() == null)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMERCIAL_VALIDAR_PLAN));
    }

}