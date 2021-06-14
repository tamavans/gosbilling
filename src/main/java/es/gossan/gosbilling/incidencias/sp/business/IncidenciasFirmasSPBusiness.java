package es.gossan.gosbilling.incidencias.sp.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasFirmasSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasFirmasSPMapper;

public class IncidenciasFirmasSPBusiness extends AdapterBasicBusiness<IncidenciasFirmasSPDTO, IncidenciasFirmasSPMapper> implements
        IIncidenciasFirmasSPBusiness {
    /**
     * serail uid
     */
    private static final long serialVersionUID = 4884465028816466684L;

    @Override
    public void init() {
    }
}