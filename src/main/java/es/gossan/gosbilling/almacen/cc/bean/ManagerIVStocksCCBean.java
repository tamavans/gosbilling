/**
 * 
 */
package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVAlmacenCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksCCBusiness;
import es.gossan.gosbilling.almacen.cc.converter.ArticuloNameConverter;
import es.gossan.gosbilling.almacen.cc.dto.IVAlmacenCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import jakarta.faces.application.ConfigurableNavigationHandler;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerIVStocksCCBean extends BasicBean {

    /**
     * serial uids
     */
    private static final long serialVersionUID = 4734067530422559316L;
    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(ManagerIVStocksCCBean.class);

    /**
     * Contiene la operaciones de negocio básicas para insertar, modificar, eliminar y buscar.
     */
    private IIVStocksCCBusiness business;
    private IIVAlmacenCCBusiness ivAlmacenCCBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;

    private List<SelectItem> almacenes;
    private List<SelectItem> articulos;

    /**
     * listado de elementos.
     */
    private List<IVStocksCCDTO> list = null;
    /**
     * elemento seleccionado.
     */
    private IVStocksCCDTO selected = null;

    /**
     * elemento de filtrado sobre el listado de elementos.
     */
    private IVStocksCCDTO criteria = null;

    @Override
    public void init() {

        setCriteria(new IVStocksCCDTO());
        getCriteria().setAlmacen(new IVAlmacenCCDTO());
        getCriteria().setArticulo(new IVArticulosCCDTO());

        setList(new ArrayList<IVStocksCCDTO>());

        try {
            almacenes = UtilsEnum.instance.parser2SelectItem(ivAlmacenCCBusiness.findAll(null));
            articulos = new ArrayList<SelectItem>();
            List<IVArticulosCCDTO> elist = ivArticulosCCBusiness.findAll(null);
            if (elist != null && !elist.isEmpty()) {
                ArticuloNameConverter anc = new ArticuloNameConverter();
                for (IVArticulosCCDTO ele : elist) {
                    articulos.add(new SelectItem(ele.getId(), anc.getAsString(null, null, ele)));
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

    /**
     * Busca entidades de dominio
     */
    public void find() {
        try {
            if (criteria != null) {
                if (!StringUtils.isBlank(criteria.getReferencia())) {

                    criteria.setReferencia("%" + StringUtils.trim(StringUtils.replace(criteria.getReferencia(), "%", "")) + "%");
                }
                list = business.find(criteria);
                if (!StringUtils.isBlank(criteria.getReferencia())) {
                    criteria.setReferencia(StringUtils.trim(StringUtils.replace(criteria.getReferencia(), "%", "")));
                }
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String prepareFree() {
        String outcome = null;
        if (getSelected() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.TIPO.name(), TipoStockAtrib.REF);
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ARTICULO.name(), getSelected().getArticulo().getId());
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ALMACEN.name(), getSelected().getAlmacen().getId());
            // return JSFOutCome.VIEW_CC_VI_STOCK_MANAGER.name();
            outcome = StaticRed.GESTION_EQUIPOS_STOCK + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID_ARTICULO.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getArticulo().getId()) + StaticRed.AND + AttributeEnum.ID_ALMACEN.name().toLowerCase() + "="
                    + getSelected().getAlmacen().getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "="
                    + String.valueOf(TipoStockAtrib.REF.getValue());
        }
        return outcome;
    }

    public String prepareUnLocked() {
        String outcome = null;

        if (getSelected() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.TIPO.name(), TipoStockAtrib.UNLOCK);
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ARTICULO.name(), getSelected().getArticulo().getId());
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ALMACEN.name(), getSelected().getAlmacen().getId());
            // return JSFOutCome.VIEW_CC_VI_STOCK_MANAGER.name();
            outcome = StaticRed.GESTION_EQUIPOS_STOCK + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID_ARTICULO.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getArticulo().getId()) + StaticRed.AND + AttributeEnum.ID_ALMACEN.name().toLowerCase() + "="
                    + getSelected().getAlmacen().getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "="
                    + String.valueOf(TipoStockAtrib.UNLOCK.getValue());
        }
        return outcome;
    }

    public String prepareLocked() {
        String outcome = null;

        if (getSelected() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.TIPO.name(), TipoStockAtrib.LOCK);
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ARTICULO.name(), getSelected().getArticulo().getId());
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ALMACEN.name(), getSelected().getAlmacen().getId());
            // return JSFOutCome.VIEW_CC_VI_STOCK_MANAGER.name();
            outcome = StaticRed.GESTION_EQUIPOS_STOCK + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID_ARTICULO.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getArticulo().getId()) + StaticRed.AND + AttributeEnum.ID_ALMACEN.name().toLowerCase() + "="
                    + getSelected().getAlmacen().getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "="
                    + String.valueOf(TipoStockAtrib.LOCK.getValue());
        }
        return outcome;
    }

    public String prepareAll() {
        String outcome = null;

        if (getSelected() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.TIPO.name(), TipoStockAtrib.ALL);
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ARTICULO.name(), getSelected().getArticulo().getId());
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ALMACEN.name(), getSelected().getAlmacen().getId());
            // return JSFOutCome.VIEW_CC_VI_STOCK_MANAGER.name();
            outcome = StaticRed.GESTION_EQUIPOS_STOCK + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID_ARTICULO.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getArticulo().getId()) + StaticRed.AND + AttributeEnum.ID_ALMACEN.name().toLowerCase() + "="
                    + getSelected().getAlmacen().getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "="
                    + String.valueOf(TipoStockAtrib.ALL.getValue());
        }
        return outcome;
    }

    public String prepareUpdate() {
        String outcome = null;

        if (getSelected() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ARTICULO.name(), getSelected().getArticulo().getId());
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ALMACEN.name(), getSelected().getAlmacen().getId());
            // return JSFOutCome.EDIT_CC_VI_STOCK_MANAGER.name();
            outcome = StaticRed.EDITAR_STOCK + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID_ARTICULO.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getArticulo().getId()) + StaticRed.AND + AttributeEnum.ID_ALMACEN.name().toLowerCase() + "="
                    + getSelected().getAlmacen().getId();
        }
        return outcome;
    }

    public void onRowDblselect(SelectEvent event) {

        if (getSelected() != null) {
            FacesContext context = FacesContext.getCurrentInstance();
            ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

            JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ARTICULO.name(), getSelected().getArticulo().getId());
            JSFUtils.instance.setSessionAttribute(AttributeEnum.ID_ALMACEN.name(), getSelected().getAlmacen().getId());
            handler.performNavigation(JSFOutCome.EDIT_CC_VI_STOCK_MANAGER.name());
        }

    }

    /**
     * @return the ivAlmacenCCBusiness
     */
    public IIVAlmacenCCBusiness getIvAlmacenCCBusiness() {
        return ivAlmacenCCBusiness;
    }

    /**
     * @param ivAlmacenCCBusiness
     *            the ivAlmacenCCBusiness to set
     */
    public void setIvAlmacenCCBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        this.ivAlmacenCCBusiness = ivAlmacenCCBusiness;
    }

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
     * @return the almacenes
     */
    public List<SelectItem> getAlmacenes() {
        return almacenes;
    }

    /**
     * @param almacenes
     *            the almacenes to set
     */
    public void setAlmacenes(List<SelectItem> almacenes) {
        this.almacenes = almacenes;
    }

    /**
     * @return the articulos
     */
    public List<SelectItem> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public void setArticulos(List<SelectItem> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the business
     */
    public IIVStocksCCBusiness getBusiness() {
        return business;
    }

    /**
     * @param business
     *            the business to set
     */
    public void setBusiness(IIVStocksCCBusiness business) {
        this.business = business;
    }

    /**
     * @return the list
     */
    public List<IVStocksCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<IVStocksCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public IVStocksCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(IVStocksCCDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the criteria
     */
    public IVStocksCCDTO getCriteria() {
        return criteria;
    }

    /**
     * @param criteria
     *            the criteria to set
     */
    public void setCriteria(IVStocksCCDTO criteria) {
        this.criteria = criteria;
    }

}
