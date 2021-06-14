package es.gossan.gosbilling.direccion.cc.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.direccion.cc.dto.CallejeroCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.CallejeroCCMapper;

public class CallejeroCCBusiness extends AdapterBasicBusiness<CallejeroCCDTO, CallejeroCCMapper> implements ICallejeroCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 4780102564618677866L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(CallejeroCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodCallejero())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(CallejeroCCDTO dto) throws RuleException, BusinessException {
        // super.afterFindById(dto);
    }
}