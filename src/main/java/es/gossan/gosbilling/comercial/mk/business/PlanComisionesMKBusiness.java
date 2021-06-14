package es.gossan.gosbilling.comercial.mk.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PlanComisionesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PlanComisionesMKMapper;

public class PlanComisionesMKBusiness extends AdapterBasicBusiness<PlanComisionesMKDTO, PlanComisionesMKMapper> implements IPlanComisionesMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -4056055677935728854L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PlanComisionesMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PLAN_COM_NOMBRE_OBL));
        }
    }

    @Override
    protected void beforeModify(PlanComisionesMKDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PLAN_COM_NOMBRE_OBL));
        }
    }

    @Override
    protected void beforeDelete(PlanComisionesMKDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            Integer count = super.getDao().enUso(dto);
            if (count != null && count.intValue() > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PLAN_DEL_IN_USE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}