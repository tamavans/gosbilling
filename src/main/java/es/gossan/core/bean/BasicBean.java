/**
 * 
 */
package es.gossan.core.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

/**
 * @author jmsanchezmartagon
 * 
 */
public abstract class BasicBean implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6079176046673663365L;

    private List<FacesMessage> initFacesMessages = new ArrayList<>();

    /**
     * inicializa las propiedades del bean.
     */
    public abstract void init();

    public void showInitFacesMessages() {
        for (FacesMessage facesMessage : initFacesMessages) {
            FacesContext.getCurrentInstance().addMessage(null, facesMessage);
        }
    }

    public void setInitFacesMessage(FacesMessage facesMessage) {
        initFacesMessages.add(facesMessage);
    }
}
