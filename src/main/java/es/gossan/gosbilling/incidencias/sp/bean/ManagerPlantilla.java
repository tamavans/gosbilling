package es.gossan.gosbilling.incidencias.sp.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.business.IPlantillaSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaSPDTO;

public class ManagerPlantilla extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4241927767966948516L;
    private static final Logger logger = Logger.getLogger(ManagerPlantilla.class);

    private IPlantillaSPBusiness plantillaSPBusiness;
    private PlantillaSPDTO selected;
    private List<PlantillaSPDTO> list;
    private List<PlantillaSPDTO> filterValue;

    public void init() {
        try {
            list = plantillaSPBusiness.findAll(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void delete() {
        try {
            plantillaSPBusiness.delete(selected);

            list.remove(selected);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String create() {
        return StaticRed.CALL_CENTER_EDITAR_PLANTILLA + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String edit() {
        return StaticRed.CALL_CENTER_EDITAR_PLANTILLA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                + String.valueOf(selected.getId());
    }

    public final IPlantillaSPBusiness getPlantillaSPBusiness() {
        return plantillaSPBusiness;
    }

    public final PlantillaSPDTO getSelected() {
        return selected;
    }

    public final List<PlantillaSPDTO> getList() {
        return list;
    }

    public final List<PlantillaSPDTO> getFilterValue() {
        return filterValue;
    }

    public final void setPlantillaSPBusiness(IPlantillaSPBusiness plantillaSPBusiness) {
        this.plantillaSPBusiness = plantillaSPBusiness;
    }

    public final void setSelected(PlantillaSPDTO selected) {
        this.selected = selected;
    }

    public final void setList(List<PlantillaSPDTO> list) {
        this.list = list;
    }

    public final void setFilterValue(List<PlantillaSPDTO> filterValue) {
        this.filterValue = filterValue;
    }
}
