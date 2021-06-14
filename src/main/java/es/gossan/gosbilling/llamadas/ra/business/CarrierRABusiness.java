package es.gossan.gosbilling.llamadas.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CarrierRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.CarrierRAMapper;

public class CarrierRABusiness extends AdapterBasicBusiness<CarrierRADTO, CarrierRAMapper> implements ICarrierRABusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 1468654815227656612L;

    @Override
    public void init() {
    }
}