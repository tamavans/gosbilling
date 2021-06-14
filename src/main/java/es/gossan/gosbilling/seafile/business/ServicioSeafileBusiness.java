package es.gossan.gosbilling.seafile.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.seafile.dto.ServicioSeafileDTO;
import es.gossan.gosbilling.seafile.mapper.ServicioSeafileMapper;

public class ServicioSeafileBusiness extends AdapterBasicBusiness<ServicioSeafileDTO, ServicioSeafileMapper> implements IServicioSeafileBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5094176203779377985L;

    @Override
    public void init() {
    }

}