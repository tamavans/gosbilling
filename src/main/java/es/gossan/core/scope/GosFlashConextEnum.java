package es.gossan.core.scope;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.jsf.utils.JSFUtils;

public enum GosFlashConextEnum {
    instance;

    public Map<String, Object> getFlashMap() {
        FlashSession fs = null;
        Long idConversacion = null;

        idConversacion = getConversacion();

        if (idConversacion == null) {
            fs = new FlashSession();
            FacesContext.getCurrentInstance().getExternalContext().getRequestMap().put(FlashScope.JSF_REQUEST_PARAM, String.valueOf(fs.getTime()));
            FacesContext.getCurrentInstance().getViewRoot().getViewMap().put(FlashScope.JSF_REQUEST_PARAM, String.valueOf(fs.getTime()));
            getListMapSession().add(fs);
        } else {
            List<FlashSession> list = getListMapSession();
            for (FlashSession item : list) {
                if (item.getTime() == idConversacion.longValue()) {
                    fs = item;
                    break;
                }
            }
            if (fs == null) {
                fs = new FlashSession();
                FacesContext.getCurrentInstance().getExternalContext().getRequestMap()
                        .put(FlashScope.JSF_REQUEST_PARAM, String.valueOf(fs.getTime()));
                FacesContext.getCurrentInstance().getViewRoot().getViewMap().put(FlashScope.JSF_REQUEST_PARAM, String.valueOf(fs.getTime()));
                list.add(fs);
            }
        }
        return fs.getMap();
    }

    /**
     * @param idConversacion
     * @return
     */
    private Long getConversacion() {
        Long idConversacion = null;
        String conversacion = (String) JSFUtils.instance.getViewMap(FlashScope.JSF_REQUEST_PARAM);

        if (StringUtils.isBlank(conversacion)) {
            conversacion = JSFUtils.instance.getParameter(FlashScope.JSF_REQUEST_PARAM);
            if (StringUtils.isBlank(conversacion)) {
                conversacion = (String) JSFUtils.instance.getRequestAttribute(FlashScope.JSF_REQUEST_PARAM);
                if (!StringUtils.isBlank(conversacion)) {
                    JSFUtils.instance.putViewMap(FlashScope.JSF_REQUEST_PARAM, conversacion);
                }
            } else {
                JSFUtils.instance.putViewMap(FlashScope.JSF_REQUEST_PARAM, conversacion);
            }
        }

        if (!StringUtils.isBlank(conversacion)) {
            try {
                idConversacion = Long.parseLong(conversacion);
            } catch (Exception ex) {
                idConversacion = null;
            }
        }
        return idConversacion;
    }

    /**
     * 
     */
    private List<FlashSession> getListMapSession() {
        List<FlashSession> list = (List<FlashSession>) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
                .get(FlashScope.FLASH_SCOPE);
        if (list == null) {
            list = new ArrayList<FlashSession>();
            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put(FlashScope.FLASH_SCOPE, list);
        } else {
            List<FlashSession> deleteItem = new ArrayList<FlashSession>();
            for (FlashSession item : list) {
                if (!item.isAlive()) {
                    deleteItem.add(item);
                }
            }
            for (FlashSession item : deleteItem) {
                list.remove(item);
            }
        }

        return list;
    }

}
