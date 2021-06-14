package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

/**
 * Proceso Crear Cuota
 * 
 * Proceso Crear Paquete
 * 
 * 
 * @author jmsanchezmartagon
 * 
 */
public class EliminarServicioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    private static Logger logger = Logger.getLogger(EliminarServicioBean.class);

    private IServiciosMKBusiness serviciosMKBusiness;
    private List<ServiciosMKDTO> list = null;
    private ServiciosMKDTO[] selected = null;
    private List<ServiciosMKDTO> filteredValue = null;

    @Override
    public void init() {
        try {
            list = serviciosMKBusiness.obtenerServiciosSinAsignar();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

    }

    public void eliminar(ActionEvent evt) {
        try {
            if (selected != null && selected.length > 0) {
                for (ServiciosMKDTO s : selected) {
                    serviciosMKBusiness.delete(s);
                }
                selected = null;
                list = serviciosMKBusiness.obtenerServiciosSinAsignar();
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELIMINAR_SERVICIO_SUCCESS)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String volver() {
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * @return the serviciosMKBusiness
     */
    public final IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    /**
     * @param serviciosMKBusiness
     *            the serviciosMKBusiness to set
     */
    public final void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    /**
     * @return the list
     */
    public final List<ServiciosMKDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<ServiciosMKDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public final ServiciosMKDTO[] getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public final void setSelected(ServiciosMKDTO[] selected) {
        this.selected = selected;
    }

    /**
     * @return the filteredValue
     */
    public final List<ServiciosMKDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public final void setFilteredValue(List<ServiciosMKDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

}
