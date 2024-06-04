package es.gossan.gosbilling.provision.pr.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.gosbilling.provision.pr.dto.SIILogManualPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.SIILogManualPRMapper;

public class SIILogManualPRBusiness extends AdapterBasicBusiness<SIILogManualPRDTO, SIILogManualPRMapper> implements ISIILogManualPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -2785000063447876623L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(SIILogManualPRDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null)
            dto.setUser(user.getUsername());
        else
            dto.setUser("-");
        dto.setStatus(SIILogStatus.PENDING.value());
    }
}