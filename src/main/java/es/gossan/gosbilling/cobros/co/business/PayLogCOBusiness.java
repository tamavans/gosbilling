package es.gossan.gosbilling.cobros.co.business;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.cobros.co.dto.PayLogCODTO;
import es.gossan.gosbilling.cobros.co.mapper.PayLogCOMapper;

public class PayLogCOBusiness extends AdapterBasicBusiness<PayLogCODTO, PayLogCOMapper> implements IPayLogCOBusiness {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -2655721625918217672L;

    @Override
    public void init() {

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long estado(PayLogCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().estado(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

}