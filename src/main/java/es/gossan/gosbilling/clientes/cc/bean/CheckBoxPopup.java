package es.gossan.gosbilling.clientes.cc.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.core.utils.bean.CheckItem;

public class CheckBoxPopup extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1082241948700120672L;

    private List<CheckItem> list;
    private CallBackAction cbAction;
    private String cookie;

    private boolean visible;

    public CheckBoxPopup() {
    }

    @Override
    public void init() {
        list = null;
        cbAction = null;
    }

    public void init(List<String> items, CallBackAction cbAction, Class<? extends BasicDTO> base, String cookie, String label) {
        this.cookie = cookie;
        visible = false;

        List<String> datos = recuperarCookie(base);

        list = new ArrayList<CheckItem>();
        this.cbAction = cbAction;

        if (items != null && !items.isEmpty()) {
            for (String name : items) {
                list.add(new CheckItem(null, name, UtilsMessagesEnum.instance.getMessage(label + name), datos.contains(name)));
            }
        }

    }

    /**
     * devuelve los elementos seleccionados
     * 
     * @return
     */
    public List<String> obtenerElmentosSeleccionados() {
        List<String> datos = new ArrayList<String>();

        for (CheckItem item : list) {
            if (Boolean.TRUE.equals(item.getSelected())) {
                datos.add(item.getName());
            }
        }

        return datos;
    }

    /**
     * recuperar cookie del navegador y transformar en listado de elementos.
     * 
     * @return
     */
    private List<String> recuperarCookie(Class<? extends BasicDTO> base) {
        List<String> fields = new ArrayList<String>();
        String cookieValue = JSFUtils.instance.getCookie(cookie);

        if (!StringUtils.isBlank(cookieValue)) {
            for (String attr : cookieValue.split(" ")) {
                try {
                    if (base.getDeclaredField(attr) != null) {
                        fields.add(attr);
                    }
                } catch (SecurityException e) {

                } catch (NoSuchFieldException e) {
                }
            }
        }

        return fields;
    }

    public void doAction(ActionEvent evt) {
        List<String> elementos = obtenerElmentosSeleccionados();
        if (elementos != null && !elementos.isEmpty()) {
            if (cbAction != null) {
                StringBuilder sbuild = new StringBuilder();

                for (String item : elementos) {
                    sbuild.append(item).append(" ");
                }

                JSFUtils.instance.setCookie(cookie, sbuild.toString());
                cbAction.action();
            }
            visible = false;
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VAL_SELECT)));
        }
    }

    public void markItem(String ele) {
        if (list != null && !list.isEmpty()) {
            for (CheckItem item : list) {
                if (StringUtils.equalsIgnoreCase(item.getName(), ele)) {
                    item.setSelected(true);
                }
            }
        }
    }

    /**
     * @return the list
     */
    public List<CheckItem> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<CheckItem> list) {
        this.list = list;
    }

    /**
     * @return the cbAction
     */
    public CallBackAction getCbAction() {
        return cbAction;
    }

    /**
     * @param cbAction
     *            the cbAction to set
     */
    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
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

}
