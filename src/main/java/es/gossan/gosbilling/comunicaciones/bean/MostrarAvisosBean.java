package es.gossan.gosbilling.comunicaciones.bean;

import java.util.Arrays;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.comunicaciones.business.EnvioComunicacionesBusiness;
import es.gossan.gosbilling.comunicaciones.business.EnvioComunicacionesLogDTO;
import es.gossan.gosbilling.comunicaciones.business.IEnvioComunicacionesBusiness;

public class MostrarAvisosBean extends BasicBean {

    private static final long serialVersionUID = 2837861910149595747L;
    private Logger logger = Logger.getLogger(MostrarAvisosBean.class);

    private IAlarmasRABusiness alarmasRABusiness;
    private IEnvioComunicacionesBusiness envioComunicacionesBusiness;

    private boolean activeShippingProcess = false;
    private boolean stopShipping;

    private List<AlarmasRADTO> list = null;
    private AlarmasRADTO[] selected = null;
    private boolean visible;
    private String mailNotificaciones;

    @Override
    public void init() {
        selected = null;
        try {
            list = alarmasRABusiness.obtenerAvisosPendientes();
            activeShippingProcess = envioComunicacionesBusiness.isSending() || !envioComunicacionesBusiness.getListEnvioComunicacionesLog().isEmpty();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void eliminarSeleccionados(ActionEvent evt) {
        boolean error = false;
        if (selected != null && selected.length > 0) {
            for (AlarmasRADTO item : selected) {
                try {
                    alarmasRABusiness.delete(item);
                    list.remove(item);
                } catch (BusinessException e) {
                    error = true;
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException re) {
                    error = true;
                    logger.debug(re.getMessage());
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                }
            }

            if (!error) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_ELIMINAR)));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_ELIMINAR_ERROR)));
            }

        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_SELECCIONAR_ELEMENTO)));
        }
    }

    public void stopShipping() {
        envioComunicacionesBusiness.stopShipping();
        stopShipping = true;
    }

    public void restoreShipping() throws BusinessException {
        list = alarmasRABusiness.obtenerAvisosPendientes();
        activeShippingProcess = false;
        envioComunicacionesBusiness.getListEnvioComunicacionesLog().clear();
    }

    public void send() {
        if (selected == null || selected.length == 0) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_SELECCIONAR_ELEMENTO)));
            return;
        }
        try {
            envioComunicacionesBusiness.setAlarmasSeleccionadas(Arrays.asList(selected));
            envioComunicacionesBusiness.setMailNotificacion(mailNotificaciones);
            envioComunicacionesBusiness.send();
            for (AlarmasRADTO item : selected)
                list.remove(item);
            activeShippingProcess = true;
            stopShipping = false;
            visible = false;
            selected = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrir(ActionEvent evt) {
        visible = true;
        mailNotificaciones = "";
    }

    public void cerrar(ActionEvent evt) {
        visible = false;
    }

    public List<AlarmasRADTO> getList() {
        return list;
    }

    public void setList(List<AlarmasRADTO> list) {
        this.list = list;
    }

    public AlarmasRADTO[] getSelected() {
        return selected;
    }

    public void setSelected(AlarmasRADTO[] selected) {
        this.selected = selected;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public String getMailNotificaciones() {
        return mailNotificaciones;
    }

    public void setMailNotificaciones(String mailNotificaciones) {
        this.mailNotificaciones = mailNotificaciones;
    }

    public IAlarmasRABusiness getAlarmasRABusiness() {
        return alarmasRABusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public boolean isSending() {
        return envioComunicacionesBusiness.isSending();
    }

    public List<EnvioComunicacionesLogDTO> getListEnvioComunicacionesLog() {
        return envioComunicacionesBusiness.getListEnvioComunicacionesLog();
    }

    public boolean isActiveShippingProcess() {
        return activeShippingProcess;
    }

    public void setActiveShippingProcess(boolean activeShippingProcess) {
        this.activeShippingProcess = activeShippingProcess;
    }

    public float getPercentageSent() {
        return envioComunicacionesBusiness.getPercentageSent();
    }

    public boolean isStopShipping() {
        return stopShipping;
    }

    public void setEnvioComunicacionesBusiness(EnvioComunicacionesBusiness envioComunicacionesBusiness) {
        this.envioComunicacionesBusiness = envioComunicacionesBusiness;
    }
}
