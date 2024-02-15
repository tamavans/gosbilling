package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPlanComisionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PlanComisionesMKDTO;
import jakarta.faces.application.ConfigurableNavigationHandler;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerPlanComisionesMKBean extends CRUDBean<PlanComisionesMKDTO, IPlanComisionesMKBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;
    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(ManagerPlanComisionesMKBean.class);

    @Override
    public void init() {
        clean(null);
        setList(new ArrayList<PlanComisionesMKDTO>());

        if (StringUtils.contains(FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath(), "manager-plan-comisiones")) {
            super.find();
        } else {
            PlanComisionesMKDTO item = processRequest();
            if (item != null) {
                try {
                    item = getBusiness().findById(item);
                } catch (BusinessException e) {
                    // Error de sistema
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                    item = new PlanComisionesMKDTO();
                } catch (RuleException e) {
                    // Error de sistema
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    item = new PlanComisionesMKDTO();
                }
                setDto(item);
            }
        }
    }

    private PlanComisionesMKDTO processRequest() {
        PlanComisionesMKDTO item = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                item = new PlanComisionesMKDTO();
                item.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                item = null;
            }
        }

        return item;
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new PlanComisionesMKDTO());
        setCriteria(new PlanComisionesMKDTO());
    }

    @Override
    public void find() {
        String oldName = getCriteria().getName();
        getCriteria().setName(UtilsEnum.instance.settingFilter(getCriteria().getName(), 1));
        super.find();
        getCriteria().setName(oldName);
    }

    public String prepareUpdate() {
        if (getSelected() != null && getSelected().getId() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.PROV_ELEMENT.name(), getSelected());
            // return JSFOutCome.MODIFY.name();
            return StaticRed.EDICION_PLAN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + getSelected().getId();
        }
        return null;
    }

    public String rangosComisiones() {
        if (getSelected() != null && getSelected().getId() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.PROV_ELEMENT.name(), getSelected());
            // return JSFOutCome.MODIFY.name();
            return StaticRed.RANGO_PLAN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + getSelected().getId();
        }
        return null;
    }

    public void onRowDblselect(SelectEvent event) {

        if (getSelected() != null) {
            FacesContext context = FacesContext.getCurrentInstance();
            ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

            handler.performNavigation(
                    StaticRed.EDICION_PLAN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + getSelected().getId());
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
                setOutcome(StaticRed.BUSCAR_PLAN + StaticRed.JSF_STATIC_REDIRECT);
                break;
            case DELETE:
                setDto(new PlanComisionesMKDTO());
                find();
                break;
            default:
                break;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    public String volverEditar() {
        return StaticRed.BUSCAR_PLAN + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return logger;
    }

}
