package es.gossan.gosbilling.incidencias.sp.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.PlanIncAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.PlanIncAsignacionesSPMapper;

public class PlanIncAsignacionesSPBusiness extends AdapterBasicBusiness<PlanIncAsignacionesSPDTO, PlanIncAsignacionesSPMapper> implements
        IPlanIncAsignacionesSPBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 4517158864012229534L;

    @Override
    public void init() {
    }
}