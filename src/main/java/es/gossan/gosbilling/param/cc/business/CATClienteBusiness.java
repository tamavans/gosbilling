package es.gossan.gosbilling.param.cc.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.mapper.CATClienteMapper;

public class CATClienteBusiness extends AdapterBasicBusiness<CATClienteDTO, CATClienteMapper> implements ICATClienteBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1821514253776108282L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CATClienteDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateCATCliente(dto);
    }

    @Override
    protected void beforeModify(CATClienteDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateCATCliente(dto);
    }

    private void validateCATCliente(CATClienteDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_DEFULT));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws BusinessException {
        if (criteria == null || criteria.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            return getDao().obtenerCatCliente(criteria);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws BusinessException {
        if (numFactInterno == null) {
            return null;
        }
        try {
            return getDao().obtenerCatClientePorNumFactInterno(numFactInterno);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}
