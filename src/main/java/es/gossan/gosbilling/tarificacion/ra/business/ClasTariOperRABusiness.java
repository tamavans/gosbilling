package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.ClasTariOperRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.ClasTariOperRAMapper;

public class ClasTariOperRABusiness extends AdapterBasicBusiness<ClasTariOperRADTO, ClasTariOperRAMapper> implements IClasTariOperRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 3186176359692904567L;

    @Override
    public void init() {
    }
}