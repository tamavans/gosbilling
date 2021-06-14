package es.gossan.gosbilling.pda.sp.business;

import java.util.Date;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.pda.sp.dto.GeoPositionPDASPDTO;
import es.gossan.gosbilling.pda.sp.mapper.GeoPositionPDASPMapper;

public class GeoPositionPDASPBusiness extends AdapterBasicBusiness<GeoPositionPDASPDTO, GeoPositionPDASPMapper> implements IGeoPositionPDASPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1103257361063717421L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Date> comboFecha(GeoPositionPDASPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodTecnico() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().comboFecha(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws BusinessException {
        try {
            return getDao().obtenerPosicionTecnicos();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

}