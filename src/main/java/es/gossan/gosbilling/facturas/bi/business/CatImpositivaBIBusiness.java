package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.exception.NotYetImplemented;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.CatImpositivaBIMapper;

public class CatImpositivaBIBusiness extends AdapterBasicBusiness<CatImpositivaBIDTO, CatImpositivaBIMapper> implements ICatImpositivaBIBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -15122194625341026L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CatImpositivaBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        throw new NotYetImplemented("No se ha implementado esta operación");
    }

    @Override
    protected void beforeDelete(CatImpositivaBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        throw new NotYetImplemented("No se ha implementado esta operación");
    }

    @Override
    protected void beforeModify(CatImpositivaBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        throw new NotYetImplemented("No se ha implementado esta operación");
    }
}
