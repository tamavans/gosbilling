package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.gosbilling.provision.pr.dto.ConceptoAteneaPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ConceptosAteneaPRMapper;

public class ConceptosAteneaPRBusiness extends AdapterBasicBusiness<ConceptoAteneaPRDTO, ConceptosAteneaPRMapper>
        implements IConceptosAteneaPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    public void init() {
    }

}