package es.gossan.gosbilling.param.sp.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesUsuariosSPDTO;
import es.gossan.gosbilling.param.sp.mapper.AsignacionesUsuariosSPMapper;

public class AsignacionesUsuariosSPBusiness extends AdapterBasicBusiness<AsignacionesUsuariosSPDTO, AsignacionesUsuariosSPMapper> implements
        IAsignacionesUsuariosSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4882090645169676686L;

    @Override
    public void init() {
    }

}
