package es.gossan.gosbilling.comercial.mk.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PenalizacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.PenalizacionesMKMapper;

public class PenalizacionesMKBusiness extends AdapterBasicBusiness<PenalizacionesMKDTO, PenalizacionesMKMapper> implements IPenalizacionesMKBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -3534893300392784890L;

    @Override
    public void init() {
    }
}