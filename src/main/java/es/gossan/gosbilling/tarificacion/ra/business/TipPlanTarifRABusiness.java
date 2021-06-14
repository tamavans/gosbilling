package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.TipPlanTarifRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.TipPlanTarifRAMapper;

public class TipPlanTarifRABusiness extends AdapterBasicBusiness<TipPlanTarifRADTO, TipPlanTarifRAMapper> implements ITipPlanTarifRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -52958819719335237L;

    @Override
    public void init() {
    }
}