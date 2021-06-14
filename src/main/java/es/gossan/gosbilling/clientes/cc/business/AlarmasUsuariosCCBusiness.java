package es.gossan.gosbilling.clientes.cc.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.clientes.cc.dto.AlarmasUsuariosCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.AlarmasUsuariosCCMapper;

public class AlarmasUsuariosCCBusiness extends AdapterBasicBusiness<AlarmasUsuariosCCDTO, AlarmasUsuariosCCMapper> implements
        IAlarmasUsuariosCCBusiness {
    /**
     * serail uid
     */
    private static final long serialVersionUID = 1013289066078970567L;

    @Override
    public void init() {
    }
}