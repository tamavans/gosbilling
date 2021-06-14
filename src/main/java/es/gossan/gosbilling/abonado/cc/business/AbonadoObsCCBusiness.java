package es.gossan.gosbilling.abonado.cc.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoObsCCMapper;

public class AbonadoObsCCBusiness extends AdapterBasicBusiness<AbonadoObsCCDTO, AbonadoObsCCMapper> implements IAbonadoObsCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1396008535748717479L;

    public enum OPERACIONES {
        BAJA, REHABILITAR;
    }

    @Override
    public void init() {
    }
}