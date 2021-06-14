package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.callcenter.cl.business.IPantallaCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;

public class NuevaPantallaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4508926253453249905L;
    private static final Logger logger = Logger.getLogger(NuevaPantallaBean.class);

    private IPantallaCLBusiness pantallaCLBusiness;

    private PantallaCLDTO siguientePantalla;
    private List<PantallaCLDTO> list;
    private PantallaCLDTO selected;
    private boolean nextScreen = false;
    private CallBackAction cba;
    private String update;

    @Override
    public void init() {
    }

    public void abrirDialog(CallBackAction cba, AsistenteCLDTO asistente, PantallaCLDTO pactual, String update) {
        this.cba = cba;
        nextScreen = true;
        siguientePantalla = new PantallaCLDTO();
        siguientePantalla.setCodAsistente(asistente.getId());
        this.update = update;
        try {
            list = pantallaCLBusiness.find(new PantallaCLDTO(pactual.getId()).setCodAsistenteObject(asistente.getId()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void nueva(ActionEvent evt) {
        if (StringUtils.isBlank(siguientePantalla.getTxtNombre())) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_VAL_NAME)));
        } else {
            this.nextScreen = false;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            if (cba != null) {
                cba.action();
            }
        }
    }

    public void seleccionar(ActionEvent evt) {
        if (selected != null) {
            this.nextScreen = false;
            this.siguientePantalla = selected;
            if (cba != null) {
                cba.action();
            }
        }
    }

    public void desvincular(ActionEvent evt) {
        this.nextScreen = false;
        this.siguientePantalla = null;
        selected = null;
        if (cba != null) {
            cba.action();
        }
    }

    public void cerrar(ActionEvent evt) {
        this.nextScreen = false;
    }

    /**
     * @return the pantallaCLBusiness
     */
    public final IPantallaCLBusiness getPantallaCLBusiness() {
        return pantallaCLBusiness;
    }

    /**
     * @param pantallaCLBusiness
     *            the pantallaCLBusiness to set
     */
    public final void setPantallaCLBusiness(IPantallaCLBusiness pantallaCLBusiness) {
        this.pantallaCLBusiness = pantallaCLBusiness;
    }

    /**
     * @return the siguientePantalla
     */
    public final PantallaCLDTO getSiguientePantalla() {
        return siguientePantalla;
    }

    /**
     * @param siguientePantalla
     *            the siguientePantalla to set
     */
    public final void setSiguientePantalla(PantallaCLDTO siguientePantalla) {
        this.siguientePantalla = siguientePantalla;
    }

    /**
     * @return the list
     */
    public final List<PantallaCLDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<PantallaCLDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public final PantallaCLDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public final void setSelected(PantallaCLDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the nextScreen
     */
    public final boolean isNextScreen() {
        return nextScreen;
    }

    /**
     * @param nextScreen
     *            the nextScreen to set
     */
    public final void setNextScreen(boolean nextScreen) {
        this.nextScreen = nextScreen;
    }

    /**
     * @return the update
     */
    public final String getUpdate() {
        return update;
    }

    /**
     * @param update
     *            the update to set
     */
    public final void setUpdate(String update) {
        this.update = update;
    }

}
