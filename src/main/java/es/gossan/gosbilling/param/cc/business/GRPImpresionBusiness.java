package es.gossan.gosbilling.param.cc.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;
import es.gossan.gosbilling.param.cc.mapper.GRPImpresionMapper;

public class GRPImpresionBusiness extends AdapterBasicBusiness<GRPImpresionDTO, GRPImpresionMapper> implements IGRPImpresionBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2661092215254943533L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(GRPImpresionDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateGRPImpresion(dto);
    }

    @Override
    protected void beforeModify(GRPImpresionDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateGRPImpresion(dto);
    }

    private void validateGRPImpresion(GRPImpresionDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GRP_IMPRESION_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GRP_IMPRESION_VAL_DEFULT));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GRP_IMPRESION_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

}
