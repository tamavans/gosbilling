package es.gossan.gosbilling.cobros.co.business;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.DatosGeneralesCODTO;
import es.gossan.gosbilling.cobros.co.mapper.DatosGeneralesCOMapper;

public class DatosGeneralesCOBusiness extends AdapterBasicBusiness<DatosGeneralesCODTO, DatosGeneralesCOMapper> implements IDatosGeneralesCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -8233481955079301451L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public DatosGeneralesCODTO obtenerDatos() throws BusinessException {
        try {
            List<DatosGeneralesCODTO> l = this.find(null);
            if (l != null && !l.isEmpty()) {
                return l.get(0);
            }
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return null;
    }

}