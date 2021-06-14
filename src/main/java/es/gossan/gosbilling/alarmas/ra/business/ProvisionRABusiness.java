package es.gossan.gosbilling.alarmas.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.alarmas.ra.dto.ProvisionRADTO;
import es.gossan.gosbilling.alarmas.ra.mapper.ProvisionRAMapper;

public class ProvisionRABusiness extends AdapterBasicBusiness<ProvisionRADTO, ProvisionRAMapper> implements IProvisionRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -789325153267024028L;

    @Override
    public void init() {
    }

}