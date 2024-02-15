package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.business.IAsistenteCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class ManagerAsistente extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4241927767966948516L;
    private static final Logger logger = Logger.getLogger(ManagerAsistente.class);

    private IAsistenteCLBusiness asistenteCLBusiness;
    private AsistenteCLDTO selected;
    private List<AsistenteCLDTO> list;
    private List<AsistenteCLDTO> filterValue;

    public void init() {
        try {
            list = asistenteCLBusiness.findAll(null);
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
            asistenteCLBusiness.delete(selected);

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

    public String nuevoAsistente() {
        return StaticRed.CALL_CENTER_EDITAR_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String editar() {
        return StaticRed.CALL_CENTER_EDITAR_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                + String.valueOf(selected.getId());
    }

    public String editarPantallaInicial() {
        return StaticRed.CALL_CENTER_EDITAR_PANTLLA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_ASISTENTE.name().toLowerCase() + "="
                + String.valueOf(selected.getId());
    }

    /**
     * @return the asistenteCLBusiness
     */
    public final IAsistenteCLBusiness getAsistenteCLBusiness() {
        return asistenteCLBusiness;
    }

    /**
     * @param asistenteCLBusiness
     *            the asistenteCLBusiness to set
     */
    public final void setAsistenteCLBusiness(IAsistenteCLBusiness asistenteCLBusiness) {
        this.asistenteCLBusiness = asistenteCLBusiness;
    }

    /**
     * @return the selected
     */
    public final AsistenteCLDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public final void setSelected(AsistenteCLDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the list
     */
    public final List<AsistenteCLDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<AsistenteCLDTO> list) {
        this.list = list;
    }

    /**
     * @return the filterValue
     */
    public final List<AsistenteCLDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public final void setFilterValue(List<AsistenteCLDTO> filterValue) {
        this.filterValue = filterValue;
    }

}
