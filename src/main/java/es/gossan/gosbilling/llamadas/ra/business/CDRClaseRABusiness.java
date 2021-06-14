package es.gossan.gosbilling.llamadas.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.llamadas.ra.dto.CDRClaseRADTO;
import es.gossan.gosbilling.llamadas.ra.mapper.CDRClaseRAMapper;

public class CDRClaseRABusiness extends AdapterBasicBusiness<CDRClaseRADTO, CDRClaseRAMapper> implements ICDRClaseRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -588322154822311754L;

    @Override
    public void init() {
    }
}