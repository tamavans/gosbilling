package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.facturas.bi.dto.DatosGeneralesBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.DatosGeneralesBIMapper;

public class DatosGeneralesBIBusiness extends AdapterBasicBusiness<DatosGeneralesBIDTO, DatosGeneralesBIMapper> implements IDatosGeneralesBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4938009300446890124L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public DatosGeneralesBIDTO obtenerDatosGenerales() throws BusinessException {
        DatosGeneralesBIDTO dato = null;
        List<DatosGeneralesBIDTO> list = null;
        try {
            list = getDao().getAll();
            if (list != null && !list.isEmpty()) {
                dato = list.get(0);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return dato;
    }
}