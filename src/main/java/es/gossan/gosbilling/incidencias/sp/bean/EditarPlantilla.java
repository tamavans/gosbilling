package es.gossan.gosbilling.incidencias.sp.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.incidencias.sp.business.IPlantillaIncidenciaSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IPlantillaSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaSPDTO;

public class EditarPlantilla extends BasicBean {
    private static final String ITEM = "item";

    private static final long serialVersionUID = 8915699315977109664L;
    private static final Logger logger = Logger.getLogger(EditarPlantilla.class);

    private IPlantillaSPBusiness plantillaSPBusiness;
    private IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness;

    private EditarPlantillaIncidenciaPopup editarPlantillaIncidenciaPopup;

    private PlantillaSPDTO dto = null;
    private List<PlantillaIncidenciaSPDTO> listPlantillasIncidencias = new ArrayList<PlantillaIncidenciaSPDTO>();
    private List<PlantillaIncidenciaSPDTO> listPlantillasIncidenciasDelete = new ArrayList<PlantillaIncidenciaSPDTO>();
    private PlantillaIncidenciaSPDTO selectedPlantillaIncidencia;

    @Override
    public void init() {
        try {
            dto = plantillaSPBusiness.findById(new PlantillaSPDTO(Long.parseLong(JSFUtils.instance
                    .getParameter(AttributeEnum.ID.name().toLowerCase()))));

            listPlantillasIncidencias = dto.getIncidencias();
        } catch (Exception ex) {
            logger.error(ex.getMessage());
            dto = new PlantillaSPDTO();
        }
    }

    public void setSelectedPlantillaIncidencia(ActionEvent event) {
        this.selectedPlantillaIncidencia = (PlantillaIncidenciaSPDTO) event.getComponent().getAttributes().get(ITEM);
    }

    public void deleteSelectedPlantillaIncidencia() {
        //
        // Sólo almaceno para eliminar las que existen en BD
        //
        if (this.selectedPlantillaIncidencia.getId() != null) {
            listPlantillasIncidenciasDelete.add(this.selectedPlantillaIncidencia);
        }
        listPlantillasIncidencias.remove(this.selectedPlantillaIncidencia);
    }

    public void modifyPlantillaIncidencia() {

        editarPlantillaIncidenciaPopup.setDto(this.selectedPlantillaIncidencia);

        editarPlantillaIncidenciaPopup.setCallBackGuardar(new CallBackAction() {
            @Override
            public void action() {
            }
        });

        editarPlantillaIncidenciaPopup.show();
    }

    public void createPlantillaIncidencia() {

        editarPlantillaIncidenciaPopup.setDto(new PlantillaIncidenciaSPDTO());

        editarPlantillaIncidenciaPopup.setCallBackGuardar(new CallBackAction() {
            @Override
            public void action() {
                listPlantillasIncidencias.add(editarPlantillaIncidenciaPopup.getDto());
            }
        });

        editarPlantillaIncidenciaPopup.show();
    }

    public String cancelar() {
        return StaticRed.CALL_CENTER_MANAGER_PLANTILLA + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String guardar() {
        String retorno = "";

        try {
            for (PlantillaIncidenciaSPDTO plantillaIncidencia : listPlantillasIncidenciasDelete) {
                plantillaIncidenciaSPBusiness.delete(plantillaIncidencia);
            }

            dto.setIncidencias(listPlantillasIncidencias);

            if (dto.getId() == null) {
                plantillaSPBusiness.create(dto);
            } else {
                plantillaSPBusiness.modify(dto);
            }

            retorno = StaticRed.CALL_CENTER_MANAGER_PLANTILLA + StaticRed.JSF_STATIC_REDIRECT;

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return retorno;
    }

    public final IPlantillaSPBusiness getPlantillaSPBusiness() {
        return plantillaSPBusiness;
    }

    public final IPlantillaIncidenciaSPBusiness getPlantillaIncidenciaSPBusiness() {
        return plantillaIncidenciaSPBusiness;
    }

    public final PlantillaSPDTO getDto() {
        return dto;
    }

    public final List<PlantillaIncidenciaSPDTO> getListPlantillasIncidencias() {
        return listPlantillasIncidencias;
    }

    public final void setPlantillaSPBusiness(IPlantillaSPBusiness plantillaSPBusiness) {
        this.plantillaSPBusiness = plantillaSPBusiness;
    }

    public final void setPlantillaIncidenciaSPBusiness(IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness) {
        this.plantillaIncidenciaSPBusiness = plantillaIncidenciaSPBusiness;
    }

    public final void setDto(PlantillaSPDTO dto) {
        this.dto = dto;
    }

    public final void setListPlantillasIncidencias(List<PlantillaIncidenciaSPDTO> listPlantillasIncidencias) {
        this.listPlantillasIncidencias = listPlantillasIncidencias;
    }

    public final EditarPlantillaIncidenciaPopup getEditarPlantillaIncidenciaPopup() {
        return editarPlantillaIncidenciaPopup;
    }

    public final void setEditarPlantillaIncidenciaPopup(EditarPlantillaIncidenciaPopup editarPlantillaIncidenciaPopup) {
        this.editarPlantillaIncidenciaPopup = editarPlantillaIncidenciaPopup;
    }
}
