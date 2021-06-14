package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.cobros.co.dto.CtasPagosCODTO;
import es.gossan.gosbilling.cobros.co.mapper.CtasPagosCOMapper;

public class CtasPagosCOBusiness extends AdapterBasicBusiness<CtasPagosCODTO, CtasPagosCOMapper> implements ICtasPagosCOBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6512983150363965172L;

    @Override
    public void init() {
    }
}