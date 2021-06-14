package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;

import javax.faces.application.ConfigurableNavigationHandler;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;
import org.springframework.context.annotation.Scope;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVProveedorCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVProveedorCCDTO;
import es.gossan.gosbilling.direccion.cc.bean.ListenerDireccionCC;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionCCBean;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;

/**
 * @author jmsanchezmartagon
 * 
 */
@Scope("view")
public class ManagerIVProveedorCCBean extends CRUDBean<IVProveedorCCDTO, IIVProveedorCCBusiness> implements ListenerDireccionCC {

    // private static final String DIR_PROVEEDOR = "_dir_prov";
    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;
    /**
     * log4classs
     */
    public static final Logger logger = Logger.getLogger(ManagerIVProveedorCCBean.class);

    private IDireccionCCBusiness direccionCCBusiness;

    private ManagerDireccionCCBean managerDireccionCC;

    private DireccionCCDTO direccion;

    @Override
    public void init() {
        clean(null);
        setList(new ArrayList<IVProveedorCCDTO>());
        super.find();
        direccion = new DireccionCCDTO();
        IVProveedorCCDTO item = processRequest();
        if (item != null) {
            try {
                item = getBusiness().findById(item);
            } catch (BusinessException e) {
                // Error de sistema
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                item = new IVProveedorCCDTO();
            } catch (RuleException e) {
                // Error de sistema
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                item = new IVProveedorCCDTO();
            }
            setDto(item);
            inicializarDireccion(item);
        }
        managerDireccionCC.setNotificacionDirecta(this);
        this.refrescarDireccion();
    }

    private IVProveedorCCDTO processRequest() {
        IVProveedorCCDTO item = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                item = new IVProveedorCCDTO();
                item.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                item = null;
            }
        }

        return item;
    }

    private void inicializarDireccion(IVProveedorCCDTO item) {
        if (item.getDireccion() != null && item.getDireccion().getId() != null && item.getDireccion().getId().longValue() > 0) {

            try {
                direccion = direccionCCBusiness.findById(item.getDireccion());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
            }

        }
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new IVProveedorCCDTO());
        getDto().setDireccion(new DireccionCCDTO());
        setCriteria(new IVProveedorCCDTO());
        getCriteria().setDireccion(new DireccionCCDTO());
    }

    @Override
    public void find() {
        String oldName = getCriteria().getName();
        String oldContacto = getCriteria().getTxtContacto();
        String oldDepto = getCriteria().getTxtDepto();
        String oldTelef = getCriteria().getTxtTelefono();
        String oldFax = getCriteria().getTxtFax();
        String oldEmail = getCriteria().getTxtEmail();
        String oldCCC = getCriteria().getTxtCcc();
        String oldNotas = getCriteria().getTxtNotas();
        getCriteria().setName(UtilsEnum.instance.settingFilter(getCriteria().getName(), getCriteria().getFilterName()));
        getCriteria().setTxtContacto(UtilsEnum.instance.settingFilter(getCriteria().getTxtContacto(), getCriteria().getFiltertxtContacto()));
        getCriteria().setTxtDepto(UtilsEnum.instance.settingFilter(getCriteria().getTxtDepto(), getCriteria().getFiltertxtDepto()));
        getCriteria().setTxtTelefono(UtilsEnum.instance.settingFilter(getCriteria().getTxtTelefono(), getCriteria().getFiltertxtTelefono()));
        getCriteria().setTxtFax(UtilsEnum.instance.settingFilter(getCriteria().getTxtFax(), getCriteria().getFiltertxtFax()));
        getCriteria().setTxtEmail(UtilsEnum.instance.settingFilter(getCriteria().getTxtEmail(), getCriteria().getFiltertxtEmail()));
        getCriteria().setTxtCcc(UtilsEnum.instance.settingFilter(getCriteria().getTxtCcc(), getCriteria().getFiltertxtCcc()));
        getCriteria().setTxtNotas(UtilsEnum.instance.settingFilter(getCriteria().getTxtNotas(), getCriteria().getFiltertxtNotas()));
        super.find();
        getCriteria().setName(oldName);
        getCriteria().setTxtContacto(oldContacto);
        getCriteria().setTxtDepto(oldDepto);
        getCriteria().setTxtTelefono(oldTelef);
        getCriteria().setTxtFax(oldFax);
        getCriteria().setTxtEmail(oldEmail);
        getCriteria().setTxtCcc(oldCCC);
        getCriteria().setTxtNotas(oldNotas);

    }

    public String prepareUpdate() {
        if (getSelected() != null && getSelected().getId() != null) {
            // JSFUtils.instance.setSessionAttribute(AttributeEnum.PROV_ELEMENT.name(), getSelected());
            // return JSFOutCome.MODIFY.name();
            return StaticRed.EDICION_PROVEEDOR + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + getSelected().getId();
        }
        return null;
    }

    public void onRowDblselect(SelectEvent event) {

        if (getSelected() != null) {
            FacesContext context = FacesContext.getCurrentInstance();
            ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

            JSFUtils.instance.setSessionAttribute(AttributeEnum.PROV_ELEMENT.name(), getSelected());
            handler.performNavigation(JSFOutCome.MODIFY.name());
        }
    }

    public String prepareCeateOrden() {
        if (getSelected() != null) {
            return StaticRed.CREAR_ORDEN
                    + StaticRed.JSF_STATIC_REDIRECT
                    + AttributeEnum.PROV_ELEMENT.name().toLowerCase()
                    + "="
                    + String.valueOf(getSelected().getId() + StaticRed.AND + AttributeEnum.TIPO_ORDEN_ALMACEN.name().toLowerCase() + "="
                            + String.valueOf(TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue()));

        }
        return null;
    }

    public String prepareSearchOrden() {
        if (getSelected() != null) {
            return StaticRed.BUSCAR_ORDEN + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.PROV_ELEMENT.name().toLowerCase() + "="
                    + String.valueOf(getSelected().getId());
        }
        return null;
    }

    @Override
    public void saveOrUpdate() {
        this.getDto().setDireccion(direccion);
        super.saveOrUpdate();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
                setOutcome(JSFOutCome.SUCCESS.name());
                break;
            case DELETE:
                setDto(new IVProveedorCCDTO());
                find();
                break;

            default:
                break;
        }
    }

    @Override
    public void guardarDireccion(DireccionCCDTO dir) {
        direccion = dir;
    }

    public void abrirGestorDirecciones() {

        if (direccion != null && direccion.getLocalidad() != null && direccion.getLocalidad().getId() != null) {
            direccion.getTipoDireccion().setId(TipoDireccionEnum.PROVEEDOR.getValor());
            managerDireccionCC.inicializarDireccion(direccion);
            managerDireccionCC.mostrar(false);
        } else {
            managerDireccionCC.getDireccion().getTipoDireccion().setId(TipoDireccionEnum.PROVEEDOR.getValor());
            managerDireccionCC.mostrar(true);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    public void refrescarDireccion() {
        // No será necesario con el ámbito view
        // DireccionCCDTO dir = (DireccionCCDTO) JSFUtils.instance.getViewMap(DIR_PROVEEDOR);
        // if (dir != null) {
        // direccion = dir;
        // }
    }

    public String volverEditar() {
        return StaticRed.BUSCAR_PROVEEDOR + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return logger;
    }

    /**
     * @return the managerDireccionCC
     */
    public ManagerDireccionCCBean getManagerDireccionCC() {
        return managerDireccionCC;
    }

    /**
     * @param managerDireccionCC
     *            the managerDireccionCC to set
     */
    public void setManagerDireccionCC(ManagerDireccionCCBean managerDireccionCC) {
        this.managerDireccionCC = managerDireccionCC;
    }

    /**
     * @return the direccion
     */
    public DireccionCCDTO getDireccion() {
        refrescarDireccion();
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    @Override
    public long getIDBean() {
        return serialVersionUID;
    }

    /**
     * @return the direccionCCBusiness
     */
    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    /**
     * @param direccionCCBusiness
     *            the direccionCCBusiness to set
     */
    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

}
