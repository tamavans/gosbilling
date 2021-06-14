package es.gossan.gosbilling.param.sp.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.param.sp.dto.RelTipoResultadoSPDTO;
import es.gossan.gosbilling.param.sp.mapper.RelTipoResultadoSPMapper;

public class RelTipoResultadoSPBusiness extends AdapterBasicBusiness<RelTipoResultadoSPDTO, RelTipoResultadoSPMapper>
        implements IRelTipoResultadoSPBusiness {

    /**
     * uid
     */
    private static final long serialVersionUID = 8685947340268782395L;

    @Override
    public void init() {

    }

    @Override
    protected void securityModify(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void beforeFindById(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getResultado() == null || dto.getResultado().getId() == null || dto.getTipo() == null
                || dto.getTipo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeDelete(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        // TODO Auto-generated method stub
        super.beforeDelete(dto);
    }

}
