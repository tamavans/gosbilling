package es.gossan.gosbilling.incidencias.sp.business;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosMastSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAtributosMastSPMapper;

public class IncidenciasAtributosMastSPBusiness extends AdapterBasicBusiness<IncidenciasAtributosMastSPDTO, IncidenciasAtributosMastSPMapper>
        implements IIncidenciasAtributosMastSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 9200237466547199710L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IncidenciasAtributosMastSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validarDTO(dto);
    }

    @Override
    protected void beforeModify(IncidenciasAtributosMastSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validarDTO(dto);
    }

    private void validarDTO(IncidenciasAtributosMastSPDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.INCIDENCIAS_ATRIBUTOS_EMPTY_NAME));
        }
    }
}