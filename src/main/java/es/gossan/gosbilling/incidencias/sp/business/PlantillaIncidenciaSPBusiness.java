package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.incidencias.sp.dto.PlanIncAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.PlantillaIncidenciaSPMapper;

public class PlantillaIncidenciaSPBusiness extends AdapterBasicBusiness<PlantillaIncidenciaSPDTO, PlantillaIncidenciaSPMapper> implements
        IPlantillaIncidenciaSPBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 1101809793911035290L;

    private IPlanIncAsignacionesSPBusiness planIncAsignacionesSPBusiness;

    @Override
    public void init() {
    }

    private void deletePlanIncAsignacion(Long codPlantillaIncidencia) throws RuleException, BusinessException {
        List<PlanIncAsignacionesSPDTO> plantillasIncidenciasAsignaciones;

        plantillasIncidenciasAsignaciones = planIncAsignacionesSPBusiness.find((new PlanIncAsignacionesSPDTO()
                .setCodPlantillaIncidenciaObject(codPlantillaIncidencia)));

        for (PlanIncAsignacionesSPDTO plantillaIncidenciaAsignaciones : plantillasIncidenciasAsignaciones) {
            planIncAsignacionesSPBusiness.delete(plantillaIncidenciaAsignaciones);
        }
    }

    private void createPlanIncAsignacion(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException {
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (PlanIncAsignacionesSPDTO asignacion : dto.getAsignaciones()) {

                asignacion.setCodPlantillaIncidencia(dto.getId());

                planIncAsignacionesSPBusiness.create(asignacion);
            }
        }
    }

    @Override
    protected void beforeDelete(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        deletePlanIncAsignacion(dto.getId());
    }

    @Override
    protected void afterCreate(PlantillaIncidenciaSPDTO dto, PlantillaIncidenciaSPDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        createPlanIncAsignacion(dto);
    }

    @Override
    protected void afterModify(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        deletePlanIncAsignacion(dto.getId());

        createPlanIncAsignacion(dto);
    }

    public final IPlanIncAsignacionesSPBusiness getPlanIncAsignacionesSPBusiness() {
        return planIncAsignacionesSPBusiness;
    }

    public final void setPlanIncAsignacionesSPBusiness(IPlanIncAsignacionesSPBusiness planIncAsignacionesSPBusiness) {
        this.planIncAsignacionesSPBusiness = planIncAsignacionesSPBusiness;
    }
}