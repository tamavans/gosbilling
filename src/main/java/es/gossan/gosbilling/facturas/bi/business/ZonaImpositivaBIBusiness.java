package es.gossan.gosbilling.facturas.bi.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.facturas.bi.dto.ZonaImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ZonaImpositivaBIMapper;

public class ZonaImpositivaBIBusiness extends AdapterBasicBusiness<ZonaImpositivaBIDTO, ZonaImpositivaBIMapper> implements IZonaImpositivaBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 416447536903315950L;

    @Override
    public void init() {
    }

    @Override
    public List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws BusinessException {
        try {
            return getDao().obtenerZonaImpositivaDefault();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}