package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.ArrayList;

import javax.faces.application.ConfigurableNavigationHandler;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.mindmap.DefaultMindmapNode;
import org.primefaces.model.mindmap.MindmapNode;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.callcenter.cl.business.IAsistenteCLBusiness;
import es.gossan.gosbilling.callcenter.cl.business.IPantallaCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AccionCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class EditarPantallaAsistente extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 9075282375553733518L;
    private static final Logger logger = Logger.getLogger(EditarPantallaAsistente.class);
    public static final String TOKEN_CLIENTE = "<id_cliente_felix>";

    private IPantallaCLBusiness pantallaCLBusiness;
    private IAsistenteCLBusiness asistenteCLBusiness;
    private IParamGSBusiness paramGSBusiness;
    private NuevaPantallaBean nuevaPantallaBean;
    private NuevaAccionBean nuevaAccionBean;

    private AsistenteCLDTO asistente;
    private PantallaCLDTO dto;
    private int tipo = 0; // tipo de pantalla
    private int tipoURL = 0; // tipo de URL (Felix, u otra)
    private AccionCLDTO accionSeleccionada;

    // Navegacion
    private MindmapNode mindmapView;

    @Override
    public void init() {
        try {
            asistente = asistenteCLBusiness.findById(new AsistenteCLDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ASISTENTE
                    .name().toLowerCase()))));
            String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
            if (!StringUtils.isBlank(sid)) {
                dto = pantallaCLBusiness.findById(new PantallaCLDTO(Long.parseLong(sid)));
                tipo = StringUtils.isBlank(dto.getUrl()) ? 0 : 1;
                tipoURL = dto.getIndURLAlea() != null && dto.getIndURLAlea().intValue() == 1 ? 0 : 1;
            } else {
                if (asistente.getPantallaInicioCLDTO() == null) {
                    dto = new PantallaCLDTO();
                    dto.setCodAsistente(asistente.getId());

                } else {
                    dto = pantallaCLBusiness.findById(asistente.getPantallaInicioCLDTO());
                    tipo = StringUtils.isBlank(dto.getUrl()) ? 0 : 1;
                    tipoURL = dto.getIndURLAlea() != null && dto.getIndURLAlea().intValue() == 1 ? 0 : 1;
                }
            }

            if (dto.getSiguientePantallaCLDTO() != null && dto.getSiguientePantallaCLDTO().getId() != null) {
                dto.setSiguientePantallaCLDTO(pantallaCLBusiness.findById(new PantallaCLDTO(dto.getSiguientePantallaCLDTO().getId())));
            }

            if (dto.getAcciones() == null) {
                dto.setAcciones(new ArrayList<AccionCLDTO>());
            }
            // navegacion
            mindmapView = null;
            inicializarMindmap();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * 
     */
    private void inicializarMindmap() {
        if (dto.getAcciones() != null && !dto.getAcciones().isEmpty()) {
            mindmapView = new DefaultMindmapNode(dto.getTxtNombre(), dto.getId(), "FFCC00", false);
            for (AccionCLDTO item : dto.getAcciones()) {
                if (item.getSiguientePantalla() != null && item.getSiguientePantalla().getId() != null) {
                    mindmapView.addNode(new DefaultMindmapNode(item.getTxtNombre(), item.getSiguientePantalla().getId(), "6e9ebf", true));
                } else {
                    mindmapView.addNode(new DefaultMindmapNode(item.getTxtNombre(), item.getId(), "FFCC00", false));
                }
            }
        }
    }

    public void editarAccion(ActionEvent evt) {
        accionSeleccionada = (AccionCLDTO) evt.getComponent().getAttributes().get("ele");
        if (accionSeleccionada != null) {
            nuevaAccionBean.abrirDialog(null, dto, accionSeleccionada, ":formCU:listaAcciones, :formCU:accMind:mindmap");
        }
    }

    public void anadirAccion(ActionEvent evt) {
        nuevaAccionBean.abrirDialog(new CallBackAction() {
            @Override
            public void action() {
                if (nuevaAccionBean.getAccion() != null)
                    dto.getAcciones().add(nuevaAccionBean.getAccion());
                inicializarMindmap();
            }
        }, dto, null, ":formCU:listaAcciones, :formCU:accMind:mindmap");
    }

    public void preparaEliminarAccion(ActionEvent evt) {
        AccionCLDTO item = (AccionCLDTO) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            accionSeleccionada = item;
        } else {
            accionSeleccionada = null;
        }
    }

    public void eliminarAccion(ActionEvent evt) {
        if (accionSeleccionada != null) {
            dto.getAcciones().remove(accionSeleccionada);
            inicializarMindmap();
        }
    }

    public void seleccionarPantallaURL(ActionEvent evt) {
        nuevaPantallaBean.abrirDialog(new CallBackAction() {
            @Override
            public void action() {
                dto.setSiguientePantallaCLDTO(nuevaPantallaBean.getSiguientePantalla());
            }
        }, asistente, dto, ":formCU:updateURLSigPantalla");
    }

    public void onNodeMMapSelect(SelectEvent event) {
        MindmapNode node = (MindmapNode) event.getObject();
        Long idnode = (Long) node.getData();
        if (idnode != null) {
            String ok = guardar();
            if (!StringUtils.isBlank(ok)) {
                FacesContext context = FacesContext.getCurrentInstance();
                ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

                handler.performNavigation(StaticRed.CALL_CENTER_EDITAR_PANTLLA + StaticRed.JSF_STATIC_REDIRECT
                        + AttributeEnum.ID.name().toLowerCase() + "=" + String.valueOf(idnode) + StaticRed.AND
                        + AttributeEnum.COD_ASISTENTE.name().toLowerCase() + "=" + String.valueOf(asistente.getId()));
            }
        }
    }

    public void guardarYAvanzar(ActionEvent evt) {
        AccionCLDTO accion = (AccionCLDTO) evt.getComponent().getAttributes().get("ele");
        if (accion != null && accion.getSiguientePantalla() != null && accion.getSiguientePantalla().getId() != null) {
            String ok = guardar();
            if (!StringUtils.isBlank(ok)) {
                FacesContext context = FacesContext.getCurrentInstance();
                ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

                handler.performNavigation(StaticRed.CALL_CENTER_EDITAR_PANTLLA + StaticRed.JSF_STATIC_REDIRECT
                        + AttributeEnum.ID.name().toLowerCase() + "=" + String.valueOf(accion.getSiguientePantalla().getId()) + StaticRed.AND
                        + AttributeEnum.COD_ASISTENTE.name().toLowerCase() + "=" + String.valueOf(asistente.getId()));
            }
        }
    }

    public void guardarYAvanzarURL(ActionEvent evt) {
        if (dto.getSiguientePantallaCLDTO() != null && dto.getSiguientePantallaCLDTO().getId() != null) {
            String ok = guardar();
            if (!StringUtils.isBlank(ok)) {
                FacesContext context = FacesContext.getCurrentInstance();
                ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

                handler.performNavigation(StaticRed.CALL_CENTER_EDITAR_PANTLLA + StaticRed.JSF_STATIC_REDIRECT
                        + AttributeEnum.ID.name().toLowerCase() + "=" + String.valueOf(dto.getSiguientePantallaCLDTO().getId()) + StaticRed.AND
                        + AttributeEnum.COD_ASISTENTE.name().toLowerCase() + "=" + String.valueOf(asistente.getId()));
            }
        }

    }

    public String guardar() {
        String outcome = null;
        try {
            if (tipo == 1) { // url
                if (tipoURL == 0) {
                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_URL);
                    if (!StringUtils.isBlank(param.getValor())) {
                        dto.setUrl(param.getValor() + "/html/customer/" + TOKEN_CLIENTE + "?product_package_group_id=");
                    } else {
                        // Felix no está configurado, póngase en contacto con soporte.
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_FELIX_NOCONF)));
                    }
                    dto.setIndURLAlea(1);
                } else {
                    dto.setIndURLAlea(0);
                    if (StringUtils.isBlank(dto.getUrl())) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_VAL_URL));
                    }
                }
                dto.setAcciones(null);
            } else {
                // acciones
                if (StringUtils.isBlank(dto.getTxtNombre())) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PANTALLA_ASISTENTE_VAL_NAME));
                }
                dto.setUrl(StringUtils.EMPTY);
                dto.setIndURLAlea(null);
            }

            if (dto.getId() == null) {
                pantallaCLBusiness.create(dto);
                if (asistente.getPantallaInicioCLDTO() == null) {
                    asistente.setPantallaInicioCLDTO(dto);
                    asistenteCLBusiness.actualizarPantallaInicio(asistente);
                }
            } else {
                pantallaCLBusiness.modify(dto);
            }
            outcome = StaticRed.CALL_CENTER_MANAGER_ASISTENTE + StaticRed.JSF_STATIC_REDIRECT;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    public String guardarYContinuar() {
        String outcome = null;
        String ok = guardar();
        if (!StringUtils.isBlank(ok)) {
            outcome = StaticRed.CALL_CENTER_EDITAR_PANTLLA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_ASISTENTE.name().toLowerCase() + "="
                    + String.valueOf(asistente.getId()) + StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + "=" + String.valueOf(dto.getId());
        }
        return outcome;
    }

    public final String eliminarPantalla() {
        String outcome = null;
        if (dto.getId() != null) {
            try {
                pantallaCLBusiness.delete(dto);
                outcome = StaticRed.CALL_CENTER_EDITAR_PANTLLA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_ASISTENTE.name().toLowerCase()
                        + "=" + String.valueOf(asistente.getId());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    /**
     * @return the pantallaCLBusiness
     */
    public final IPantallaCLBusiness getPantallaCLBusiness() {
        return pantallaCLBusiness;
    }

    /**
     * @param pantallaCLBusiness
     *            the pantallaCLBusiness to set
     */
    public final void setPantallaCLBusiness(IPantallaCLBusiness pantallaCLBusiness) {
        this.pantallaCLBusiness = pantallaCLBusiness;
    }

    /**
     * @return the asistenteCLBusiness
     */
    public final IAsistenteCLBusiness getAsistenteCLBusiness() {
        return asistenteCLBusiness;
    }

    /**
     * @param asistenteCLBusiness
     *            the asistenteCLBusiness to set
     */
    public final void setAsistenteCLBusiness(IAsistenteCLBusiness asistenteCLBusiness) {
        this.asistenteCLBusiness = asistenteCLBusiness;
    }

    /**
     * @return the asistente
     */
    public final AsistenteCLDTO getAsistente() {
        return asistente;
    }

    /**
     * @param asistente
     *            the asistente to set
     */
    public final void setAsistente(AsistenteCLDTO asistente) {
        this.asistente = asistente;
    }

    /**
     * @return the dto
     */
    public final PantallaCLDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public final void setDto(PantallaCLDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the tipo
     */
    public final int getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public final void setTipo(int tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the accionSeleccionada
     */
    public final AccionCLDTO getAccionSeleccionada() {
        return accionSeleccionada;
    }

    /**
     * @param accionSeleccionada
     *            the accionSeleccionada to set
     */
    public final void setAccionSeleccionada(AccionCLDTO accionSeleccionada) {
        this.accionSeleccionada = accionSeleccionada;
    }

    /**
     * @return the tipoURL
     */
    public final int getTipoURL() {
        return tipoURL;
    }

    /**
     * @param tipoURL
     *            the tipoURL to set
     */
    public final void setTipoURL(int tipoURL) {
        this.tipoURL = tipoURL;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the nuevaPantallaBean
     */
    public final NuevaPantallaBean getNuevaPantallaBean() {
        return nuevaPantallaBean;
    }

    /**
     * @param nuevaPantallaBean
     *            the nuevaPantallaBean to set
     */
    public final void setNuevaPantallaBean(NuevaPantallaBean nuevaPantallaBean) {
        this.nuevaPantallaBean = nuevaPantallaBean;
    }

    /**
     * @return the nuevaAccionBean
     */
    public final NuevaAccionBean getNuevaAccionBean() {
        return nuevaAccionBean;
    }

    /**
     * @param nuevaAccionBean
     *            the nuevaAccionBean to set
     */
    public final void setNuevaAccionBean(NuevaAccionBean nuevaAccionBean) {
        this.nuevaAccionBean = nuevaAccionBean;
    }

    /**
     * @return the mindmapView
     */
    public final MindmapNode getMindmapView() {
        return mindmapView;
    }

    /**
     * @param mindmapView
     *            the mindmapView to set
     */
    public final void setMindmapView(MindmapNode mindmapView) {
        this.mindmapView = mindmapView;
    }

}
