package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosMastSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAtributosSPMapper;

public class IncidenciasAtributosSPBusiness extends AdapterBasicBusiness<IncidenciasAtributosSPDTO, IncidenciasAtributosSPMapper>
        implements IIncidenciasAtributosSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4840871478859504522L;

    private IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IncidenciasAtributosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null || dto.getAtributo() == null
                || dto.getAtributo().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        IncidenciasAtributosMastSPDTO atributo = incidenciasAtributosMastSPBusiness.findById(dto.getAtributo());
        if (atributo == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        if (atributo.isBindObligatorio() && StringUtils.isBlank(dto.getTxtValor()))
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_ATRIBUTO, atributo.getName()));

    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public List<IncidenciasAtributosSPDTO> obtenerAtributosIncidenciasParteTrabajo(IncidenciasAtributosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetro");
        }
        try {
            return getDao().obtenerAtributosIncidenciasParteTrabajo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(IncidenciasAtributosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el dto de entrada - dao: IncidenciasAtributos");
        }
    }

    public IIncidenciasAtributosMastSPBusiness getIncidenciasAtributosMastSPBusiness() {
        return incidenciasAtributosMastSPBusiness;
    }

    public void setIncidenciasAtributosMastSPBusiness(IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness) {
        this.incidenciasAtributosMastSPBusiness = incidenciasAtributosMastSPBusiness;
    }
}