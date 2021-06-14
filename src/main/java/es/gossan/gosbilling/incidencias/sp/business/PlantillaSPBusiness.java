package es.gossan.gosbilling.incidencias.sp.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.PlantillaSPMapper;

public class PlantillaSPBusiness extends AdapterBasicBusiness<PlantillaSPDTO, PlantillaSPMapper> implements IPlantillaSPBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 3224806192654213789L;

    private IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(PlantillaSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        List<PlantillaIncidenciaSPDTO> plantillasIncidencias;

        plantillasIncidencias = plantillaIncidenciaSPBusiness.find((new PlantillaIncidenciaSPDTO()).setPlantillaObject(dto));

        for (PlantillaIncidenciaSPDTO plantillaIncidencia : plantillasIncidencias) {
            plantillaIncidenciaSPBusiness.delete(plantillaIncidencia);
        }
    }

    @Override
    protected void afterCreate(PlantillaSPDTO dto, PlantillaSPDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        //
        // Guardo las incidencias
        //
        if (dto.getIncidencias() != null && !dto.getIncidencias().isEmpty()) {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : dto.getIncidencias()) {

                plantillaIncidencia.setPlantilla(dto);

                plantillaIncidenciaSPBusiness.create(plantillaIncidencia);
            }
        }
    }

    @Override
    protected void afterModify(PlantillaSPDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        //
        // Actualizo las incidencia
        //
        if (dto.getIncidencias() != null && !dto.getIncidencias().isEmpty()) {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : dto.getIncidencias()) {

                plantillaIncidencia.setPlantilla(dto);

                if (plantillaIncidencia.getId() != null) {
                    plantillaIncidenciaSPBusiness.modify(plantillaIncidencia);
                } else {
                    plantillaIncidenciaSPBusiness.create(plantillaIncidencia);
                }
            }
        }
    }

    @Override
    protected void beforeCreate(PlantillaSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
    }

    @Override
    protected void beforeModify(PlantillaSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
        }
    }

    public final IPlantillaIncidenciaSPBusiness getPlantillaIncidenciaSPBusiness() {
        return plantillaIncidenciaSPBusiness;
    }

    public final void setPlantillaIncidenciaSPBusiness(IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness) {
        this.plantillaIncidenciaSPBusiness = plantillaIncidenciaSPBusiness;
    }
}