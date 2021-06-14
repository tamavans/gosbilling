package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.provision.pr.dto.IPTVPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.IPTVPRMapper;

public class IPTVPRBusiness extends AdapterBasicBusiness<IPTVPRDTO, IPTVPRMapper> implements IIPTVPRBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 8735552759978770657L;

    @Override
    public void init() {
    }
}