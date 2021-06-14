package es.gossan.gosbilling.param.sp.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.sp.dto.RelTipoTrabajoSPDTO;
import es.gossan.gosbilling.param.sp.mapper.RelTipoTrabajoSPMapper;

public class RelTipoTrabajoSPBusiness extends AdapterBasicBusiness<RelTipoTrabajoSPDTO, RelTipoTrabajoSPMapper> implements IRelTipoTrabajoSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 915241445871313996L;

    @Override
    public void init() {
    }

    @Override
    protected void securityModify(RelTipoTrabajoSPDTO dto) throws RuleException, BusinessException {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void beforeFindById(RelTipoTrabajoSPDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getTrabajo() == null || dto.getTrabajo().getId() == null || dto.getTipo() == null || dto.getTipo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }
}
