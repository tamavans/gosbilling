package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.TipValorMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.TipValorMKRAMapper;

public class TipValorMKRABusiness extends AdapterBasicBusiness<TipValorMKRADTO, TipValorMKRAMapper> implements ITipValorMKRABusiness {
    /**
     * serail uid
     */
    private static final long serialVersionUID = -1019968009199045885L;

    @Override
    public void init() {
    }
}