/**
 * 
 */
package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.context.RequestContext;
import org.primefaces.event.CloseEvent;
import org.springframework.context.annotation.Scope;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCATArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCATArticulosCCDTO;

/**
 * @author jmsanchezmartagon Gestiona el compomente de búsqueda de artículos.
 */
@Scope("view")
public class IVArticulosSearchComponent extends BasicBean {

    /**
     * SERIAL UID
     */
    private static final long serialVersionUID = -6980227467928560956L;
    /**
     * logger
     */
    private static final Logger logger = Logger.getLogger(IVArticulosSearchComponent.class);

    /**
     * interfaz para localizar articulos.
     */
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IIVCATArticulosCCBusiness ivCATArticulosCCBusiness;

    private IVArticulosCCDTO filtro;
    private IVArticulosCCDTO selected;
    private List<SelectItem> categorias;
    private List<IVArticulosCCDTO> list;
    private List<ListenerArticulosSearch> listeners = null;

    /**
     * indicador que marca si el popup es visible
     */
    private boolean visible;

    @Override
    public void init() {
        filtro = new IVArticulosCCDTO();
        filtro.setCategoria(new IVCATArticulosCCDTO());
        visible = false;
        listeners = new ArrayList<ListenerArticulosSearch>();
        try {
            categorias = UtilsEnum.instance.parser2SelectItem(ivCATArticulosCCBusiness.findAll(null));
        } catch (Exception e) {
            categorias = null;
            logger.error(e.getMessage(), e);
        }
    }

    public void find() {
        try {
            if (StringUtils.isBlank(filtro.getName())) {
                filtro.setName(null);
            } else {
                filtro.setName("%" + filtro.getName() + "%");
            }
            if (StringUtils.isBlank(filtro.getTxtMarca())) {
                filtro.setTxtMarca(null);
            } else {
                filtro.setTxtMarca("%" + filtro.getTxtMarca() + "%");
            }
            if (StringUtils.isBlank(filtro.getTxtModelo())) {
                filtro.setTxtModelo(null);
            } else {
                filtro.setTxtModelo("%" + filtro.getTxtModelo() + "%");
            }
            list = ivArticulosCCBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
        }
    }

    /**
     * Acción por defecto al seleccionar
     */
    public void seleccionar() {
        if (selected != null) {
            this.notificarListeners();
            visible = false;
            RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", false);
        } else {
            RequestContext.getCurrentInstance().addCallbackParam("errorValidacion", true);
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_SELECT)));
        }
    }

    /**
     * Muestra el popup
     */
    public void mostrar() {
        visible = true;
    }

    public boolean addListener(ListenerArticulosSearch listener) {
        boolean contains = false; // indica si el listener ya fue registrado.
        if (listeners != null) {
            if (!listeners.isEmpty()) {
                for (ListenerArticulosSearch l : listeners) {
                    if (listener.getIDBean() == l.getIDBean()) {
                        contains = true;
                        break;
                    }
                }
            }
            if (!contains) {
                listeners.add(listener);
            }
        }
        return contains;
    }

    private void notificarListeners() {
        if (listeners != null && !listeners.isEmpty()) {
            for (ListenerArticulosSearch itemDir : listeners) {
                itemDir.guardar(Arrays.asList(selected));
            }
        }
    }

    public void handleClose(CloseEvent event) {
        visible = false;
    }

    public void cerrar(ActionEvent event) {
        visible = false;
    }

    // GETTER && SETTER
    /**
     * @return the ivArticulosCCBusiness
     */
    public IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    /**
     * @param ivArticulosCCBusiness
     *            the ivArticulosCCBusiness to set
     */
    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    /**
     * @return the filtro
     */
    public IVArticulosCCDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(IVArticulosCCDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the list
     */
    public List<IVArticulosCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<IVArticulosCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public IVArticulosCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(IVArticulosCCDTO selected) {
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
     * @return the ivCATArticulosCCBusiness
     */
    public IIVCATArticulosCCBusiness getIvCATArticulosCCBusiness() {
        return ivCATArticulosCCBusiness;
    }

    /**
     * @param ivCATArticulosCCBusiness
     *            the ivCATArticulosCCBusiness to set
     */
    public void setIvCATArticulosCCBusiness(IIVCATArticulosCCBusiness ivCATArticulosCCBusiness) {
        this.ivCATArticulosCCBusiness = ivCATArticulosCCBusiness;
    }

    /**
     * @return the categorias
     */
    public List<SelectItem> getCategorias() {
        return categorias;
    }

    /**
     * @param categorias
     *            the categorias to set
     */
    public void setCategorias(List<SelectItem> categorias) {
        this.categorias = categorias;
    }

}
