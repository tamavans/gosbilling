package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IPenalizacionCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import jakarta.faces.application.ConfigurableNavigationHandler;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

/**
 * @author jmsanchezmartagon
 * 
 */
public class SearchPenalizacionCCBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 1348911476656362736L;

    private static final Logger logger = Logger.getLogger(SearchPenalizacionCCBean.class);

    private static final String COMODINLIKE = "%";

    private IPenalizacionCCBusiness penalizacionCCBusiness;

    private List<PenalizacionCCDTO> list;
    private String nameFilter;
    private PenalizacionCCDTO filter;
    private PenalizacionCCDTO selected;

    @Override
    public void init() {
        filter = new PenalizacionCCDTO();
        buscar();
    }

    public void buscar() {
        try {
            filter.setName(UtilsEnum.instance.comodinUnico(!StringUtils.isBlank(nameFilter) ? COMODINLIKE + nameFilter + COMODINLIKE : null));
            list = penalizacionCCBusiness.find(filter);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void onRowDblselect(SelectEvent event) {
        if (selected != null) {
            FacesContext context = FacesContext.getCurrentInstance();
            ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

            handler.performNavigation(StaticRed.EDITAR_PENALIZACION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + getSelected().getId());
        }
    }

    public String alta() {
        return StaticRed.EDITAR_PENALIZACION + StaticRed.JSF_STATIC_REDIRECT;
    }

    public String editarPenalizacion() {
        if (selected != null) {
            return StaticRed.EDITAR_PENALIZACION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + getSelected().getId();
        }
        return null;
    }

    public void delete() {
        if (selected != null) {
            try {
                penalizacionCCBusiness.delete(selected);
                list.remove(selected);
                selected = null;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public String getNameFilter() {
        return nameFilter;
    }

    public void setNameFilter(String nameFilter) {
        this.nameFilter = nameFilter;
    }

    public IPenalizacionCCBusiness getPenalizacionCCBusiness() {
        return penalizacionCCBusiness;
    }

    public void setPenalizacionCCBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        this.penalizacionCCBusiness = penalizacionCCBusiness;
    }

    public List<PenalizacionCCDTO> getList() {
        return list;
    }

    public void setList(List<PenalizacionCCDTO> list) {
        this.list = list;
    }

    public PenalizacionCCDTO getFilter() {
        return filter;
    }

    public void setFilter(PenalizacionCCDTO filter) {
        this.filter = filter;
    }

    public PenalizacionCCDTO getSelected() {
        return selected;
    }

    public void setSelected(PenalizacionCCDTO selected) {
        this.selected = selected;
    }

}
