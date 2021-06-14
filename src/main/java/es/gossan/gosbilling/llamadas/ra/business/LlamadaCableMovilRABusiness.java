package es.gossan.gosbilling.llamadas.ra.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaCableMovilRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.LlamadaCableMovilRAMapper;

public class LlamadaCableMovilRABusiness extends AdapterBasicBusiness<LlamadaCableMovilRADTO, LlamadaCableMovilRAMapper> implements
        ILlamadaCableMovilRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -3661387950665208315L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Date findIniLlamada(LlamadaCableMovilRADTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getNumLlamante())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findIniLlamada(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}