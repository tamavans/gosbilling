package es.gossan.core.scope;

import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.config.Scope;
import org.springframework.web.context.request.FacesRequestAttributes;

import jakarta.faces.context.FacesContext;

/**
 * Scope View, permanece activo mientras la vista exista.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class FlashScope implements Scope {

    private static Logger logger = Logger.getLogger(FlashScope.class);
    public static final String FLASH_SCOPE_CALLBACKS = "flashScope.callbacks";
    public static final String FLASH_SCOPE = "flashScope.session";
    public static final String JSF_REQUEST_PARAM = "conversacion";

    public synchronized Object get(String name, ObjectFactory<?> objectFactory) {
        Object instance = GosFlashConextEnum.instance.getFlashMap().get(name);
        if (instance == null) {
            traceView();
            instance = objectFactory.getObject();
            GosFlashConextEnum.instance.getFlashMap().put(name, instance);
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    public Object remove(String name) {
        Object instance = GosFlashConextEnum.instance.getFlashMap().remove(name);
        if (instance != null) {
            Map<String, Runnable> callbacks = (Map<String, Runnable>) GosFlashConextEnum.instance.getFlashMap().get(FLASH_SCOPE_CALLBACKS);
            if (callbacks != null) {
                callbacks.remove(name);
            }
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    public void registerDestructionCallback(String name, Runnable runnable) {
        Map<String, Runnable> callbacks = (Map<String, Runnable>) GosFlashConextEnum.instance.getFlashMap().get(FLASH_SCOPE_CALLBACKS);
        if (callbacks != null) {
            callbacks.put(name, runnable);
        }
    }

    public Object resolveContextualObject(String name) {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        FacesRequestAttributes facesRequestAttributes = new FacesRequestAttributes(facesContext);
        return facesRequestAttributes.resolveReference(name);
    }

    public String getConversationId() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        FacesRequestAttributes facesRequestAttributes = new FacesRequestAttributes(facesContext);
        return facesRequestAttributes.getSessionId() + "-" + facesContext.getViewRoot().getViewId();
    }

    /**
     * 
     */
    private void traceView() {
        logger.debug("########################################################################");
        logger.info("########################################################################");
        logger.debug("# CLIENTE ID (Flash) " + FacesContext.getCurrentInstance().getViewRoot().getClientId());
        logger.debug("# ID (Flash) " + FacesContext.getCurrentInstance().getViewRoot().getId());
        logger.info("# VIEW ID (Flash) " + FacesContext.getCurrentInstance().getViewRoot().getViewId());
        logger.debug("# VIEW MAP (Flash) " + FacesContext.getCurrentInstance().getViewRoot().getViewMap());
        logger.debug("# VIEW ROOT (Flash) " + FacesContext.getCurrentInstance().getViewRoot());
        logger.info("########################################################################");
        logger.debug("########################################################################");
    }

}
