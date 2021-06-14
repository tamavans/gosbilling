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
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.comunicaciones.procesos.EnvioAlarmaProceso;

public class MostrarAvisosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2837861910149595747L;

    private Logger logger = Logger.getLogger(MostrarAvisosBean.class);

    private IAlarmasRABusiness alarmasRABusiness;

    private List<AlarmasRADTO> list = null;
    private AlarmasRADTO[] selected = null;
    private boolean visible;
    private String mailNotificaciones;

    @Override
    public void init() {
        selected = null;
        try {
            list = alarmasRABusiness.obtenerAvisosPendientes();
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

    public void enviarSeleccionados(ActionEvent evt) {
        if (selected != null && selected.length > 0) {
            // Este bloque debe ser sincronizado, no queremos mas de un proceso en ejecución.
            synchronized (this) {
                Boolean run = (Boolean) FacesContext.getCurrentInstance().getExternalContext().getApplicationMap().get(EnvioAlarmaProceso.TOKEN);
                logger.info("Control Hilo Envio avisos: " + String.valueOf(run));
                if (run == null || Boolean.FALSE.equals(run)) {
                    FacesContext.getCurrentInstance().getExternalContext().getApplicationMap().put(EnvioAlarmaProceso.TOKEN, Boolean.TRUE);
                    EnvioAlarmaProceso proceso = new EnvioAlarmaProceso(FacesContext.getCurrentInstance().getExternalContext().getApplicationMap());

                    proceso.setAlarmasSeleccionadas(Arrays.asList(selected));
                    proceso.setMailNotificacion(mailNotificaciones);
                    proceso.start();
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_PROCESO_INFO)));
                } else {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_PROCESO_EN_EJECUCION)));
                }
            }
            visible = false;
            for (AlarmasRADTO item : selected)
                list.remove(item);
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_MOSTRAR_AVISOS_SELECCIONAR_ELEMENTO)));
        }
    }

    public void abrir(ActionEvent evt) {
        visible = true;
        mailNotificaciones = "";
    }

    public void cerrar(ActionEvent evt) {
        visible = false;
    }

    /**
     * @return the alarmasRABusiness
     */
    public IAlarmasRABusiness getAlarmasRABusiness() {
        return alarmasRABusiness;
    }

    /**
     * @param alarmasRABusiness
     *            the alarmasRABusiness to set
     */
    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    /**
     * @return the list
     */
    public List<AlarmasRADTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AlarmasRADTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public AlarmasRADTO[] getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(AlarmasRADTO[] selected) {
        this.selected = selected;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the mailNotificaciones
     */
    public String getMailNotificaciones() {
        return mailNotificaciones;
    }

    /**
     * @param mailNotificaciones
     *            the mailNotificaciones to set
     */
    public void setMailNotificaciones(String mailNotificaciones) {
        this.mailNotificaciones = mailNotificaciones;
    }

}
