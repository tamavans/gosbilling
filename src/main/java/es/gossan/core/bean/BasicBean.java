package es.gossan.core.bean;

import java.io.Serializable;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

public abstract class BasicBean implements Serializable {

    private static final long serialVersionUID = 6079176046673663365L;

    private Map<String, FacesMessage> initFacesMessages = new TreeMap<>();

    /**
     * Inicializa las propiedades del bean.
     */
    public abstract void init();

    public void showInitFacesMessages() {
        for (Entry<String, FacesMessage> entry : initFacesMessages.entrySet()) {
            FacesContext.getCurrentInstance().addMessage(entry.getKey(), entry.getValue());
        }
    }

    public void setInitFacesMessage(FacesMessage facesMessage) {
        initFacesMessages.put(null, facesMessage);
    }

    /**
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     * @param clientId
     *            Identificador de cliente que mostrará el mensaje.
     * @param params
     *            Parámetros a mostrar en el mensaje.
     */
    public void setIniFacesMessageInfo(String key, String clientId, String... params) {
        initFacesMessages.put(clientId,
                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(key, params)));
    }

    /**
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     */
    public void setFacesMessageInfo(String key) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(key)));
    }

    /**
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     * @param clientId
     *            Identificador de cliente que mostrará el mensaje.
     * @param params
     *            Parámetros a mostrar en el mensaje.
     */
    public void setFacesMessageInfo(String key, String clientId, String... params) {
        FacesContext.getCurrentInstance().addMessage(clientId,
                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(key, params)));
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setInitFacesMessageManagerException(Throwable th, Logger logger) {
        if (th instanceof BusinessException) {
            logger.error(th.getMessage(), th);

            BusinessException be = (BusinessException) th;

            for (String message : be.getMessages()) {
                setInitFacesMessage(new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(message)));
            }
        } else if (th instanceof RuleException) {
            logger.warn(th.getMessage(), th);

            RuleException re = (RuleException) th;

            for (String message : re.getMessages()) {
                setInitFacesMessage(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, message));
            }
        } else {
            logger.fatal(th.getMessage(), th);
            setInitFacesMessage(new FacesMessage(FacesMessage.SEVERITY_FATAL, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_FATAL.getCode())));
        }
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setFacesMessageManagerException(Throwable th, Logger logger) {
        if (th instanceof BusinessException) {
            logger.error(th.getMessage(), th);

            BusinessException be = (BusinessException) th;

            for (String message : be.getMessages()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(message)));
            }
        } else if (th instanceof RuleException) {
            logger.warn(th.getMessage(), th);

            RuleException re = (RuleException) th;

            for (String message : re.getMessages()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, message));
            }
        } else {
            logger.fatal(th.getMessage(), th);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_FATAL.getCode())));
        }
    }
}
