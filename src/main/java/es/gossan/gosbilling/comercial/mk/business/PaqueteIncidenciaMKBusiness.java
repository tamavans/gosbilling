package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteIncidenciaMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteIncidenciaMKMapper;

public class PaqueteIncidenciaMKBusiness extends AdapterBasicBusiness<PaqueteIncidenciaMKDTO, PaqueteIncidenciaMKMapper>
        implements IPaqueteIncidenciaMKBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -3534893300392784890L;

    @Override
    public void init() {
    }
}