package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.provision.pr.dto.EjecucionesPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.EjecucionesPRMapper;

public class EjecucionesPRBusiness extends AdapterBasicBusiness<EjecucionesPRDTO, EjecucionesPRMapper> implements IEjecucionesPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    public void init() {
    }
}