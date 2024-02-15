package es.gossan.gosbilling.callcenter.cl.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.callcenter.cl.business.IAsistenteCLBusiness;
import es.gossan.gosbilling.callcenter.cl.business.IPantallaCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.AccionAsignacionesCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AccionCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteAsignacionesCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.AsistenteCLDTO;
import es.gossan.gosbilling.callcenter.cl.dto.PantallaCLDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class ViewAsistente extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1485519240639202749L;
    private static final Logger logger = Logger.getLogger(ViewAsistente.class);

    private IAsistenteCLBusiness asistenteCLBusiness;
    private IPantallaCLBusiness pantallaCLBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IParamGSBusiness paramGSBusiness;

    private IAleaBusiness aleaBusiness;
    private AsistenteCLDTO asistente;
    private ViewPantalla view;
    private Stack<ViewPantalla> pilaNavegacion = null;
    private Stack<ViewPantalla> pilaPapelera = null;

    private Long resultado = null;
    private List<SelectItem> estados = null; // si no
    private boolean atras = false;
    private boolean finalizar = false; // muestra la pantalla de finalizacion del asistente.
    private boolean cerrar = false;// muestra el id de la incidencia creada.
    private ClienteCCDTO cliente = null;
    private IncidenciasPasosSPDTO incidenciapaso = null;

    @Override
    public void init() {
        pilaNavegacion = new Stack<ViewPantalla>();
        pilaPapelera = new Stack<ViewPantalla>();
        try {
            cliente = clienteCCBusiness
                    .findById(new ClienteCCDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()))));
            asistente = asistenteCLBusiness
                    .findById(new AsistenteCLDTO(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()))));
            if (asistente.getPantallaInicioCLDTO() != null && asistente.getPantallaInicioCLDTO().getId() != null) {
                loadView(asistente.getPantallaInicioCLDTO());
                estados = new ArrayList<SelectItem>();
                resultado = EstadosSPEnum.INICIAL.getValue();
                estados.add(new SelectItem(EstadosSPEnum.FINAL.getValue(), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI)));
                estados.add(
                        new SelectItem(EstadosSPEnum.INICIAL.getValue(), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO)));
                atras = false;
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, "El asistente no tiene pantalla de inicio"));
            }

            try {
                aleaBusiness.configure(cliente);
            } catch (RuleException | BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    private final void loadView(PantallaCLDTO pantalla) {
        try {
            pantalla = pantallaCLBusiness.findById(pantalla);
            if (pantalla != null) {
                view = new ViewPantalla();
                view.setPantalla(pantalla);
                if (StringUtils.isBlank(pantalla.getUrl())) {
                    view.setSelected(null);
                } else {
                    if (pantalla.getIndURLAlea() != null && pantalla.getIndURLAlea().intValue() == 1) {
                        CustomerDTO clienteFelix = aleaBusiness.obtenerCliente(String.valueOf(cliente.getCodCliente()));
                        // CustomerDTO clienteFelix = new CustomerDTO();
                        // clienteFelix.setId("https://wik-flx1.alea-soluciones.com:9199/wik/customer/a1edcf0");
                        // clienteFelix.setProduct_package_groups(Arrays
                        // .asList(new String[] { "https://wik-flx1.alea-soluciones.com:9199/wik/product_package_group/0bdf2c5" }));
                        if (clienteFelix != null && clienteFelix.getProduct_package_groups() != null
                                && !clienteFelix.getProduct_package_groups().isEmpty()) {
                            String ppackage = clienteFelix.getProduct_package_groups().iterator().next();
                            pantalla.setUrl(StringUtils.replace(pantalla.getUrl(), EditarPantallaAsistente.TOKEN_CLIENTE,
                                    StringUtils.substring(clienteFelix.getId(), StringUtils.lastIndexOf(clienteFelix.getId(), "/") + 1))
                                    + StringUtils.substring(ppackage, StringUtils.lastIndexOf(ppackage, "/") + 1));
                        }
                    } else {
                        int pos = StringUtils.indexOf(pantalla.getUrl(), "?");
                        if (pos < 0) {
                            pantalla.setUrl(
                                    pantalla.getUrl() + "?" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(cliente.getId()));
                        } else {
                            if (pos == pantalla.getUrl().length() - 1) {
                                pantalla.setUrl(
                                        pantalla.getUrl() + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(cliente.getId()));
                            } else {
                                pantalla.setUrl(pantalla.getUrl() + "&" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                        + String.valueOf(cliente.getId()));
                            }
                        }
                    }
                    view.setSelected(new AccionCLDTO(pantalla.getSiguientePantallaCLDTO()));
                }
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void siguiente(ActionEvent e) {
        pilaNavegacion.push(view);
        if (view.getSelected().getSiguientePantalla() != null && view.getSelected().getSiguientePantalla().getId() != null) {
            if (!pilaPapelera.isEmpty()) {
                ViewPantalla vaux = pilaPapelera.pop();
                if (view.getSelected().getSiguientePantalla().getId().longValue() == vaux.getPantalla().getId().longValue()) {
                    view = vaux;
                } else {
                    loadView(view.getSelected().getSiguientePantalla());
                }
            } else {
                loadView(view.getSelected().getSiguientePantalla());
            }

        } else {
            if (view.getPantalla().getSiguientePantallaCLDTO() != null && view.getPantalla().getSiguientePantallaCLDTO().getId() != null) {
                if (!pilaPapelera.isEmpty()) {
                    ViewPantalla vaux = pilaPapelera.pop();
                    if (view.getPantalla().getSiguientePantallaCLDTO().getId().longValue() == vaux.getPantalla().getId().longValue()) {
                        view = vaux;
                    } else {
                        loadView(view.getPantalla().getSiguientePantallaCLDTO());
                    }
                } else {
                    loadView(view.getPantalla().getSiguientePantallaCLDTO());
                }
            } else {
                finalizar = true;
            }
        }
        atras = true;
    }

    public void atras(ActionEvent e) {
        if (!pilaNavegacion.isEmpty()) {
            if (!finalizar) {
                pilaPapelera.push(view);
            } else {
                finalizar = false;
            }
            view = pilaNavegacion.pop();
            atras = !pilaNavegacion.isEmpty();
        }
    }

    public void finalizar() {
        try {
            ParamGSDTO param = null;

            incidenciapaso = new IncidenciasPasosSPDTO();
            incidenciapaso.setIncidencia(new IncidenciasSPDTO());
            incidenciapaso.getIncidencia().setCliente(cliente);
            incidenciapaso.setEstado(new EstadosSPDTO(resultado));
            incidenciapaso.setTrabajo(new TrabajosSPDTO(asistente.getIncTrabajo()));
            incidenciapaso.setPrioridad(new PrioridadesSPDTO(asistente.getIncPrioridad()));
            incidenciapaso.setResultadoFinal(new ResultadoFinalSPDTO(asistente.getIncResultado(), null));
            incidenciapaso.setTipo(new TiposSPDTO(asistente.getIncTipo()));

            if (view.getSelected().getAsignaciones() != null && !view.getSelected().getAsignaciones().isEmpty()) {
                incidenciapaso.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
                for (AccionAsignacionesCLDTO item : view.getSelected().getAsignaciones()) {
                    incidenciapaso.getAsignaciones().add(asignacionesSPBusiness.findById(new AsignacionesSPDTO(item.getCodAsignacion())));
                }
            } else {
                if (asistente.getAsignaciones() != null && !asistente.getAsignaciones().isEmpty()) {
                    incidenciapaso.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
                    for (AsistenteAsignacionesCLDTO item : asistente.getAsignaciones()) {
                        incidenciapaso.getAsignaciones().add(asignacionesSPBusiness.findById(new AsignacionesSPDTO(item.getCodAsignacion())));
                    }
                }
            }

            StringBuilder sbuild = new StringBuilder();
            volcarPila(pilaNavegacion, sbuild, 0);
            incidenciapaso.setTxtDescripcion(StringUtils.substring(sbuild.toString(), 0, 3999));// maximo del campo
            incidenciasPasosSPBusiness.create(incidenciapaso);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASISTENES_PRESUBJECT);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                incidenciasPasosSPBusiness.lanzarNotificaciones(incidenciapaso, param.getValor());
            } else {
                incidenciasPasosSPBusiness.lanzarNotificaciones(incidenciapaso);
            }
            cerrar = true;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private int volcarPila(Stack<ViewPantalla> pila, StringBuilder sout, int contador) {
        if (!pila.isEmpty()) {
            ViewPantalla vista = pila.pop();
            contador = volcarPila(pila, sout, contador);
            sout.append(++contador).append(" ").append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_VIEW_ASISTENTE_PANTALLA))
                    .append(": ").append(vista.getPantalla().getTxtNombre());
            if (!StringUtils.isBlank(vista.getSelected().getTxtNombre())) {
                sout.append("\n").append("   ").append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_VIEW_ASISTENTE_ACCION))
                        .append(": ").append(vista.getSelected().getTxtNombre());
            }
            if (!StringUtils.isBlank(vista.getSelected().getTxtValor())) {
                sout.append("\n").append("   ").append(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_VIEW_ASISTENTE_VALOR))
                        .append(": ").append(vista.getSelected().getTxtValor());
            }
            sout.append("\n");
        }
        return contador;
    }

    public String cancelar() {
        return StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
    }

    /**
     * @return the cerrar
     */
    public final boolean isCerrar() {
        return cerrar;
    }

    /**
     * @param cerrar
     *            the cerrar to set
     */
    public final void setCerrar(boolean cerrar) {
        this.cerrar = cerrar;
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
     * @return the view
     */
    public final ViewPantalla getView() {
        return view;
    }

    /**
     * @param view
     *            the view to set
     */
    public final void setView(ViewPantalla view) {
        this.view = view;
    }

    /**
     * @return the finalizar
     */
    public final boolean isFinalizar() {
        return finalizar;
    }

    /**
     * @param finalizar
     *            the finalizar to set
     */
    public final void setFinalizar(boolean finalizar) {
        this.finalizar = finalizar;
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public final IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public final void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the clienteCCBusiness
     */
    public final IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public final void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the resultado
     */
    public final Long getResultado() {
        return resultado;
    }

    /**
     * @param resultado
     *            the resultado to set
     */
    public final void setResultado(Long resultado) {
        this.resultado = resultado;
    }

    /**
     * @return the estados
     */
    public final List<SelectItem> getEstados() {
        return estados;
    }

    /**
     * @param estados
     *            the estados to set
     */
    public final void setEstados(List<SelectItem> estados) {
        this.estados = estados;
    }

    /**
     * @return the cliente
     */
    public final ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public final void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the atras
     */
    public final boolean isAtras() {
        return atras;
    }

    /**
     * @param atras
     *            the atras to set
     */
    public final void setAtras(boolean atras) {
        this.atras = atras;
    }

    /**
     * @return the incidenciapaso
     */
    public final IncidenciasPasosSPDTO getIncidenciapaso() {
        return incidenciapaso;
    }

    /**
     * @param incidenciapaso
     *            the incidenciapaso to set
     */
    public final void setIncidenciapaso(IncidenciasPasosSPDTO incidenciapaso) {
        this.incidenciapaso = incidenciapaso;
    }

    /**
     * @return the aleaBusiness
     */
    public final IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    /**
     * @param aleaBusiness
     *            the aleaBusiness to set
     */
    public final void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    public final IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    public final void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
