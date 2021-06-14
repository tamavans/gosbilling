package es.gossan.gosbilling.cajas.co.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.cajas.co.dto.MonedasCODTO;
import es.gossan.gosbilling.cajas.co.mapper.MonedasCOMapper;

public class MonedasCOBusiness extends AdapterBasicBusiness<MonedasCODTO, MonedasCOMapper> implements IMonedasCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -5954584268103219875L;

    @Override
    public void init() {
    }
}