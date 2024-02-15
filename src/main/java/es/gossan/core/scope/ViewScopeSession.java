package es.gossan.core.scope;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.config.Scope;

import jakarta.faces.context.FacesContext;

/**
 * Scope View, permanece activo mientras la vista exista.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ViewScopeSession implements Scope {

    private static final Logger logger = Logger.getLogger(ViewScopeSession.class);

    private final long TIME_OUT_CLEANER = 1000 * 60 * 60;
    private final long TIME_OUT_VIEW = 1000 * 60 * 10;

    private long timeToClean;

    public ViewScopeSession() {
        timeToClean = System.currentTimeMillis() + TIME_OUT_CLEANER;
    }

    @Override
    public Object get(String name, ObjectFactory<?> objectFactory) {
        Map<String, Object> instanceMap = getViewMap();

        Object instance = instanceMap.get(name);
        if (instance == null) {
            traceView();
            instance = objectFactory.getObject();
            instanceMap.put(name, instance);
        }
        return instance;
    }

    @Override
    public Object remove(String name) {
        Map<String, Object> instanceMap = getViewMap();
        return instanceMap.remove(name);
    }

    @Override
    public void registerDestructionCallback(String name, Runnable runnable) {
    }

    @Override
    public Object resolveContextualObject(String name) {
        return null;
    }

    @Override
    public String getConversationId() {
        return "GOS_VIEW_SCOPE";
    }

    @SuppressWarnings("unchecked")
    private synchronized Map<String, Object> getViewMap() {
        Map<String, Object> cacheView = null; // vista: contiene los objetos de la misma
        Map<String, Object> views = null; // contendor de vistas
        FacesContext fc = FacesContext.getCurrentInstance();
        Map<String, Object> sessionmap = fc.getExternalContext().getSessionMap();

        views = (Map<String, Object>) sessionmap.get("views");
        if (views == null) {
            views = new Hashtable<String, Object>(20, 0.8f);
            sessionmap.put("views", views);
        }

        String sid = (String) fc.getViewRoot().getAttributes().get("gosView");

        if (StringUtils.isBlank(sid)) {
            sid = String.valueOf(UUID.randomUUID().toString());
            fc.getViewRoot().getAttributes().put("gosView", sid);
            cacheView = new Hashtable<String, Object>(20, 0.8f);
            views.put(sid, cacheView);
        } else {
            cacheView = (Map<String, Object>) views.get(sid);
            if (cacheView == null) {
                logger.error("CacheView is NULL -- SID [" + String.valueOf(sid) + "] ");
                cacheView = new Hashtable<String, Object>(20);
                views.put(sid, cacheView);
            }
        }

        cacheView.put("__timeout__", System.currentTimeMillis() + TIME_OUT_VIEW);
        cacheView.put("__gosview__", sid);

        if (timeToClean - System.currentTimeMillis() < 0) {
            Map<String, Object> aux = null;
            List<Object> toDel = new ArrayList<Object>();
            for (Object omap : views.values()) {
                aux = (Map<String, Object>) omap;
                if ((Long) aux.get("__timeout__") - System.currentTimeMillis() < 0) {
                    toDel.add(aux.get("__gosview__"));
                }
            }
            for (Object o : toDel) {
                views.remove(o);
            }
            timeToClean = System.currentTimeMillis() + TIME_OUT_CLEANER;
        }
        // throw ViewExpiredException();
        return cacheView;
    }

    /**
     * 
     */
    private void traceView() {
        logger.debug("########################################################################");
        logger.debug("########################################################################");
        logger.debug("# CLIENTE ID " + FacesContext.getCurrentInstance().getViewRoot().getClientId());
        logger.debug("# ID " + FacesContext.getCurrentInstance().getViewRoot().getId());
        logger.debug("# GOSID " + (String) FacesContext.getCurrentInstance().getViewRoot().getAttributes().get("gosView"));
        logger.debug("# VIEW ID " + FacesContext.getCurrentInstance().getViewRoot().getViewId());
        logger.debug("# VIEW MAP " + FacesContext.getCurrentInstance().getViewRoot().getViewMap());
        logger.debug("# VIEW ROOT " + FacesContext.getCurrentInstance().getViewRoot());
        logger.debug("########################################################################");
        logger.debug("########################################################################");
    }

}
