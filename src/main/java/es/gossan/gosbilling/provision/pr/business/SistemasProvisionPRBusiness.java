package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.provision.pr.dto.SistemasProvisionPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.SistemasProvisionPRMapper;

public class SistemasProvisionPRBusiness extends AdapterBasicBusiness<SistemasProvisionPRDTO, SistemasProvisionPRMapper>
        implements ISistemasProvisionPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 517602050475307154L;

    @Override
    public void init() {
    }

}