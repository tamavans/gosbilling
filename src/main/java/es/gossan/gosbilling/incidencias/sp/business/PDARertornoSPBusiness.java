package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.incidencias.sp.dto.PDARertornoSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.PDARertornoSPMapper;

public class PDARertornoSPBusiness extends AdapterBasicBusiness<PDARertornoSPDTO, PDARertornoSPMapper> implements IPDARertornoSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 755946425754151844L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(PDARertornoSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null || dto.getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().obtenerPDARetornoParteTrabajo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
    }
}