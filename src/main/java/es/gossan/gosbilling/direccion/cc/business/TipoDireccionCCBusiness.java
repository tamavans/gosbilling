package es.gossan.gosbilling.direccion.cc.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.mapper.TipoDireccionCCMapper;

public class TipoDireccionCCBusiness extends AdapterBasicBusiness<TipoDireccionCCDTO, TipoDireccionCCMapper> implements ITipoDireccionCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -270512408162009728L;

    @Override
    public void init() {
    }
}