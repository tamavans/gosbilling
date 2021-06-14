package es.gossan.gosbilling.facturas.bi.business;

import java.sql.SQLException;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.NumSerieBIMapper;

public class NumSerieBIBusiness extends AdapterBasicBusiness<NumSerieBIDTO, NumSerieBIMapper> implements INumSerieBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6369479330993314307L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(NumSerieBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }
    }

    @Override
    protected void beforeDelete(NumSerieBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e.getMessage());
        }
    }
}
