package es.gossan.gosbilling.incidencias.sp.business;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAsignacionesSPMapper;

public class IncidenciasAsignacionesSPBusiness extends AdapterBasicBusiness<IncidenciasAsignacionesSPDTO, IncidenciasAsignacionesSPMapper> implements
        IIncidenciasAsignacionesSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -712847755936701496L;

    @Override
    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidenciaPaso() == null || dto.getIncidenciaPaso().getIncidencia() == null
                || dto.getIncidenciaPaso().getIncidencia().getId() == null || dto.getIncidenciaPaso().getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            getDao().actualizarIncidenciasAsignaciones(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteIncidencia(long id) throws BusinessException {
        try {
            getDao().deleteIncidencia(id);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}