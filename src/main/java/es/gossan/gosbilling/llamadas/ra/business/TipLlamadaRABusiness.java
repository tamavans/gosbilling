package es.gossan.gosbilling.llamadas.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.llamadas.ra.dto.TipLlamadaRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.TipLlamadaRAMapper;

public class TipLlamadaRABusiness extends AdapterBasicBusiness<TipLlamadaRADTO, TipLlamadaRAMapper> implements ITipLlamadaRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4356402171650719289L;

    @Override
    public void init() {
    }
}