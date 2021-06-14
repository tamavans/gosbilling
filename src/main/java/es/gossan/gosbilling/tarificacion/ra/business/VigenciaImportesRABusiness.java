package es.gossan.gosbilling.tarificacion.ra.business;

import java.util.Date;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.tarificacion.ra.dto.VigenciaImportesRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.VigenciaImportesRAMapper;

public class VigenciaImportesRABusiness extends AdapterBasicBusiness<VigenciaImportesRADTO, VigenciaImportesRAMapper> implements
        IVigenciaImportesRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 7136926451695933152L;

    @Override
    public void init() {
    }

    @Override
    public Date findExportar(VigenciaImportesRADTO dto) throws BusinessException {
        Date fecha = null;
        try {
            fecha = getDao().findExportar(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return fecha;
    }
}