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

    public static class Item {
        private String name;
        private String label;

        public Item(String name, String label) {
            this.name = name;
            this.label = label;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }
    }

    private static final long serialVersionUID = 1082241948700120672L;

    private List<CheckItem> list;
    private transient CallBackAction cbAction;
    private String cookie;

    private boolean visible;

    public CheckBoxPopup() {
        // No hacemos nada
    }

    @Override
    public void init() {
        list = null;
        cbAction = null;
    }

    public void init(List<Item> items, CallBackAction cbAction, Class<? extends BasicDTO> base, String cookie) {
        this.cookie = cookie;
        visible = false;

        List<String> datos = recuperarCookie(base);

        list = new ArrayList<>();
        this.cbAction = cbAction;

        if (items != null && !items.isEmpty()) {
            for (Item item : items) {
                list.add(new CheckItem(null, item.name, item.label, datos.contains(item.name)));
            }
        }

    }

    public List<Item> obtenerElmentosSeleccionados() {
        List<Item> datos = new ArrayList<>();

        for (CheckItem checkItem : list) {
            if (Boolean.TRUE.equals(checkItem.getSelected())) {
                datos.add(new Item(checkItem.getName(), checkItem.getLabel()));
            }
        }

        return datos;
    }

    /**
     * Recuperar cookie del navegador y transformar en listado de elementos.
     * 
     * @return
     */
    private List<String> recuperarCookie(Class<? extends BasicDTO> base) {
        List<String> fields = new ArrayList<>();
        String cookieValue = JSFUtils.instance.getCookie(cookie);

        if (!StringUtils.isBlank(cookieValue)) {
            for (String attr : cookieValue.split(" ")) {
                try {
                    if (base.getDeclaredField(attr) != null) {
                        fields.add(attr);
                    }
                } catch (SecurityException | NoSuchFieldException e) {
                    // No hacemos nada
                }
            }
        }

        return fields;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void doAction(ActionEvent event) {
        List<Item> elementos = obtenerElmentosSeleccionados();
        if (elementos != null && !elementos.isEmpty()) {
            if (cbAction != null) {
                StringBuilder sbuild = new StringBuilder();

                for (Item item : elementos) {
                    sbuild.append(item.getName()).append(" ");
                }

                JSFUtils.instance.setCookie(cookie, sbuild.toString());
                cbAction.action();
            }
            visible = false;
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VAL_SELECT)));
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

    public List<CheckItem> getList() {
        return list;
    }

    public void setList(List<CheckItem> list) {
        this.list = list;
    }

    public CallBackAction getCbAction() {
        return cbAction;
    }

    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

}
