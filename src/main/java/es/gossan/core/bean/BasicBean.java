package es.gossan.core.bean;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public abstract class BasicBean implements Serializable {

    public static class ManagerExceptionListener {
        /**
         * Permite realizar otras operaciones al finalizar el tratamiento de una business excepción
         */
        public void business() {
            // Por defecto no hacemos nada
        }

        /**
         * Permite realizar otras operaciones al finalizar el tratamiento de una rule excepción
         */
        public void rule() {
            // Por defecto no hacemos nada
        }

        /**
         * Permite realizar otras operaciones al finalizar el tratamiento de una excepción diferente a business y rule
         */
        public void other() {
            // Por defecto no hacemos nada
        }
    }

    private static final long serialVersionUID = 6079176046673663365L;

    private Map<String, FacesMessage> initFacesMessages = new LinkedHashMap<>();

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
        setFacesMessageInfo(key, null);
    }

    /**
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     */
    public void setFacesMessageInfo(String key, String clientId) {
        FacesContext.getCurrentInstance().addMessage(clientId,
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
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     */
    public void setFacesMessageWarn(String key) {
        setFacesMessageWarn(key, null);
    }

    /**
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     */
    public void setFacesMessageWarn(String key, String clientId) {
        FacesContext.getCurrentInstance().addMessage(clientId,
                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(key)));
    }

    /**
     * @param key
     *            Será un valor de {@link FinalKeyPropertiesEnum}
     * @param clientId
     *            Identificador de cliente que mostrará el mensaje.
     * @param params
     *            Parámetros a mostrar en el mensaje.
     */
    public void setFacesMessageWarn(String key, String clientId, String... params) {
        FacesContext.getCurrentInstance().addMessage(clientId,
                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(key, params)));
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setInitFacesMessageManagerException(Throwable th, Logger logger) {
        setInitFacesMessageManagerException(th, logger, new ManagerExceptionListener());
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setInitFacesMessageManagerException(Throwable th, Logger logger, ManagerExceptionListener managerExceptionListener) {
        if (th instanceof BusinessException be) {
            logger.error(th.getMessage(), th);

            for (String message : be.getMessages()) {
                setInitFacesMessage(new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(message)));
            }
            managerExceptionListener.business();
        } else if (th instanceof RuleException re) {
            logger.warn(th.getMessage(), th);

            for (String message : re.getMessages()) {
                setInitFacesMessage(new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, message));
            }
            managerExceptionListener.rule();
        } else {
            logger.fatal(th.getMessage(), th);
            setInitFacesMessage(new FacesMessage(FacesMessage.SEVERITY_FATAL, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_FATAL.getCode())));
            managerExceptionListener.other();
        }
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setFacesMessageManagerException(Throwable th, Logger logger) {
        setFacesMessageManagerException(null, th, logger, new ManagerExceptionListener());
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setFacesMessageManagerException(String clientId, Throwable th, Logger logger) {
        setFacesMessageManagerException(clientId, th, logger, new ManagerExceptionListener());
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setFacesMessageManagerException(Throwable th, Logger logger, ManagerExceptionListener managerExceptionListener) {
        setFacesMessageManagerException(null, th, logger, managerExceptionListener);
    }

    /**
     * Dependiendo del tipo de excepción (Business, Rule u otra) mostrará un mensaje de error, warning o fatal.
     */
    public void setFacesMessageManagerException(String clientId, Throwable th, Logger logger, ManagerExceptionListener managerExceptionListener) {
        if (th instanceof BusinessException be) {
            logger.error(th.getMessage(), th);

            for (String message : be.getMessages()) {
                FacesContext.getCurrentInstance().addMessage(clientId,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(message)));
            }

            managerExceptionListener.business();
        } else if (th instanceof RuleException re) {
            logger.warn(th.getMessage(), th);

            for (String message : re.getMessages()) {
                FacesContext.getCurrentInstance().addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, message));
            }

            managerExceptionListener.rule();
        } else if (th instanceof MailBusinessException) {
            logger.error(th.getMessage(), th);
            FacesContext.getCurrentInstance().addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_SEND_MAIL)));
        } else {
            logger.fatal(th.getMessage(), th);
            FacesContext.getCurrentInstance().addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_FATAL, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_FATAL.getCode())));
            managerExceptionListener.other();
        }
    }
}
