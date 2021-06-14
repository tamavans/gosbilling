package es.gossan.gosbilling.provision.pr.business;

import java.util.Date;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.provision.pr.dto.ProvisionPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ProvisionPRMapper;

public class ProvisionPRBusiness extends AdapterBasicBusiness<ProvisionPRDTO, ProvisionPRMapper> implements IProvisionPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 517602050475307154L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ProvisionPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        dto.setBoolProvision(0);
        dto.setFecProvision(new Date());
    }
}