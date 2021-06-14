package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.provision.pr.dto.AccionesProgramadasPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.AccionesProgramadasPRMapper;

public class AccionesProgramadasPRBusiness extends AdapterBasicBusiness<AccionesProgramadasPRDTO, AccionesProgramadasPRMapper>
        implements IAccionesProgramadasPRBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4946769645247439766L;

    @Override
    public void init() {
    }
}