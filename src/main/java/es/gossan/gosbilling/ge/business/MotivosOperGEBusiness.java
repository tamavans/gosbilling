package es.gossan.gosbilling.ge.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;
import es.gossan.gosbilling.ge.mapper.MotivosOperGEMapper;

public class MotivosOperGEBusiness extends AdapterBasicBusiness<MotivosOperGEDTO, MotivosOperGEMapper> implements IMotivosOperGEBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4779799704187143214L;

    @Override
    public void init() {
    }
}