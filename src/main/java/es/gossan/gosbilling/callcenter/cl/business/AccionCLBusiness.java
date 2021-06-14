package es.gossan.gosbilling.callcenter.cl.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.callcenter.cl.dto.AccionAsignacionesCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AccionCLDTO;
import es.gossan.gosbilling.callcenter.cl.mapper.AccionCLMapper;

public class AccionCLBusiness extends AdapterBasicBusiness<AccionCLDTO, AccionCLMapper> implements IAccionCLBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 5712482691017051551L;

    private IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(AccionCLDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            dto = doFindById(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        /*
         * Elimino las asignaciones asociadas al asistente
         */
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AccionAsignacionesCLDTO item : dto.getAsignaciones()) {
                accionAsignacionesCLBusiness.delete(item);
            }
        }
    }

    private void tratarAsignaciones(AccionCLDTO dto) throws BusinessException, RuleException {
        List<AccionAsignacionesCLDTO> listAccionAsignacionesCLDTO;

        // Busco las asignaciones del asistente
        listAccionAsignacionesCLDTO = accionAsignacionesCLBusiness.find(new AccionAsignacionesCLDTO(dto.getId(), null));

        // Elimino las asignaciones del asistente
        for (AccionAsignacionesCLDTO item : listAccionAsignacionesCLDTO) {
            accionAsignacionesCLBusiness.delete(item);
        }

        // Creo las nuevas asignaciones
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AccionAsignacionesCLDTO item : dto.getAsignaciones()) {

                item.setCodAccion(dto.getId());

                item = accionAsignacionesCLBusiness.create(item);
            }
        }
    }

    @Override
    protected void afterCreate(AccionCLDTO dto, AccionCLDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        this.tratarAsignaciones(dto);
    }

    @Override
    protected void afterModify(AccionCLDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        this.tratarAsignaciones(dto);
    }

    public final IAccionAsignacionesCLBusiness getAccionAsignacionesCLBusiness() {
        return accionAsignacionesCLBusiness;
    }

    public final void setAccionAsignacionesCLBusiness(IAccionAsignacionesCLBusiness accionAsignacionesCLBusiness) {
        this.accionAsignacionesCLBusiness = accionAsignacionesCLBusiness;
    }
}