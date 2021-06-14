package es.gossan.gosbilling.direccion.cc.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.TipoCalleCCMapper;

public class TipoCalleCCBusiness extends AdapterBasicBusiness<TipoCalleCCDTO, TipoCalleCCMapper> implements ITipoCalleCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -1050030531779073019L;

    @Override
    public void init() {
    }
}