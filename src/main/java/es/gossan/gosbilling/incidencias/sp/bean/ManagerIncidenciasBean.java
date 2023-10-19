package es.gossan.gosbilling.incidencias.sp.bean;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.alarmas.ra.bean.BasicAlarmaBean;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IDireccionClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.cobros.co.bean.GestionCobrosBean;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.google.api.IGoogleCalendarFacade;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasAtributosMastSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasAtributosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IPlantillaSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IResultadoFinalSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosMastSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlanIncAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PlantillaSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.ResultadoFinalSPDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.business.INotificacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class ManagerIncidenciasBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2455564192373735573L;

    private static final Logger logger = Logger.getLogger(GestionCobrosBean.class);

    private static final long TIPOS_NO_FILTRAR = -1l;

    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private IEstadosSPBusiness estadosSPBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IResultadoFinalSPBusiness resultadoFinalSPBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IGoogleCalendarFacade googleCalendarFacade;
    private IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness;
    private IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private IPlantillaSPBusiness plantillaSPBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private INotificacionesSPBusiness notificacionesSPBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IClienteMailBusiness clienteMailBusiness;

    private List<TiposSPDTO> tipos;
    private List<TrabajosSPDTO> trabajos;
    private List<SelectItem> prioridades;
    private List<SelectItem> estados;
    private List<ResultadoFinalSPDTO> resultados;
    private List<SelectItem> plantillas;

    private Date update;
    private Date lastdate;
    private Date fecCita;
    private IncidenciasPasosSPDTO dto;
    private ClienteCCDTO cliente;
    private AbonadosCCDTO abonado;
    private List<AbonadosCCDTO> abonados;
    private List<AsignacionesSPDTO> asignaciones;
    private AsignacionesSPDTO[] asigSelected;
    private Long[] tecnicosSelected = null;
    private boolean asigModeSelect = true;
    private List<IncidenciasPasosSPDTO> historico;
    private String recomendaciones;
    private BasicAlarmaBean editarAlarmaBean;
    private FacturaBIDTO factura = null;

    // cache para evitar consulta a la tabla de abonados articulos.
    private Map<Long, List<AbonadoArticuloCCDTO>> cacheAbonadoArticulo;
    private List<AbonadoArticuloCCDTO> articulos;

    // cache para evitar filtros y consultas reiterativas sobre resultado y trbajo.
    private Map<Long, List<TrabajosSPDTO>> trabajosPorTipo = null;
    private Map<Long, List<ResultadoFinalSPDTO>> resultadosPorTipo = null;
    private ResultadoFinalSPDTO resultadoOriginal = null;
    private TrabajosSPDTO trabajoOriginal = null;

    private boolean volverABuscador = false; // si es true se vuelve al buscador de incidencias.
    private boolean volverAHome = false; // si es true se vuelve al buscador de incidencias.
    private AsignarCita asignarCita;

    private boolean validarAsignaciones;

    private boolean alta = false;
    private boolean recordatorio = false;
    private boolean mostrarAviso = false;
    private boolean bloqueado = true;
    private boolean validarFecCita = false;

    private boolean integarcionGoogleAPI = false;// GOOGLE_API_SC_KEY

    private String usuario;

    private List<GestionDocumentalCCDTO> documentos = null;
    private List<GestionDocumentalCCDTO> documentosEliminados = null;

    // Atributos de las incidencias
    private List<IncidenciasAtributosMastSPDTO> filtersAttrib;
    private List<IncidenciasAtributosMastSPDTO> selectedAtrib;
    private List<IncidenciasAtributosMastSPDTO> listAtrib;
    private boolean visibleAtributos = false;
    private boolean soloLectura = false;
    private boolean bloquearPlantilla = false;

    // subincidencias
    private boolean editarAsignacionesSubincidencias = false;
    private List<AsignacionesSPDTO> asignacionesSubIncidencias;
    private IncidenciasPasosSPDTO subIncidenciaSelect;
    private List<IncidenciasPasosSPDTO> subIncidenciasOrig;
    private Long codPlanOrig = null;

    private String accionCorrectivaStyle = "";
    private String comercial = null;

    private boolean mostrarBtnImpago = false;
    private String mailImpago = "";
    private boolean mostrarCartaImpago = false;
    private StreamedContent cartaImpagoFile = null;
    private NotificacionesSPDTO notifImpago = null;

    private StreamedContent fileDownload;

    @Override
    public void init() {
        fecCita = null; // fecha de la cita del registro en bbdd.
        soloLectura = false;

        try {
            dto = processRequest();

            alta = true;
            // anotamos si esta habilitado la integracion con google,
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOOGLE_API_SC_KEY);
            integarcionGoogleAPI = p != null && !StringUtils.isBlank(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VAL_FEC_CITA);
            validarFecCita = p != null && !StringUtils.isBlank(p.getValor()) && "1".equalsIgnoreCase(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VAL_ASIGNACION_TECNICO);
            validarAsignaciones = p != null && !StringUtils.isBlank(p.getValor());

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VAL_OBL_ACCION_CORRECTIVA);
            accionCorrectivaStyle = p != null && !StringUtils.isBlank(p.getValor()) ? "campo_obligatorio" : "";

            p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VER_TECNICO_MODO_SELECT);
            asigModeSelect = p != null && !StringUtils.isBlank(p.getValor()) && "1".equalsIgnoreCase(p.getValor());
            p = null;

            volverABuscador = !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.BACK_SEARCH.name().toLowerCase()));
            if (!volverABuscador)
                volverAHome = !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.BACK_HOME.name().toLowerCase()));

            if (dto != null && dto.getIncidencia() != null
                    && (dto.getIncidencia().getCliente() != null && dto.getIncidencia().getCliente().getId() != null
                            || dto.getIncidencia().getId() != null)) {

                if (dto.getIncidencia().getId() != null) {

                    if (dto.getCodSeq() != null) {
                        soloLectura = true;
                    }
                    dto = incidenciasPasosSPBusiness.findById(dto);
                    dto.setAtributos(incidenciasAtributosSPBusiness.find(new IncidenciasAtributosSPDTO().setIncidenciaObject(dto.getIncidencia())));

                    if (dto != null && dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                        if (asigModeSelect) {
                            tecnicosSelected = new Long[dto.getAsignaciones().size()];
                            int count = 0;
                            for (AsignacionesSPDTO a : dto.getAsignaciones()) {
                                tecnicosSelected[count++] = a.getId();
                            }
                        } else {
                            asigSelected = dto.getAsignaciones().toArray(new AsignacionesSPDTO[0]);
                        }
                    }
                    historico = incidenciasPasosSPBusiness.obtenerHistorico(dto);
                    fecCita = dto.getFecCita();

                    // recuperamos las subincidencias.
                    dto.setSubIncidencias(incidenciasPasosSPBusiness
                            .find(new IncidenciasPasosSPDTO(dto.getIncidencia().getId()).setFiltroSubIncidencias(Boolean.TRUE)));

                    if (dto.getSubIncidencias() != null && !dto.getSubIncidencias().isEmpty()) {
                        for (IncidenciasPasosSPDTO ele : dto.getSubIncidencias()) {
                            ele.setCheckEstado(ele.getEstado() != null && ele.getEstado().getId() != null
                                    && ele.getEstado().getId().longValue() == EstadosSPEnum.FINAL.getValue());
                        }
                    }
                    bloquearPlantilla = dto.getIncidencia().getCodPlantilla() != null;
                    codPlanOrig = dto.getIncidencia().getCodPlantilla();
                    subIncidenciasOrig = dto.getSubIncidencias();

                    if (dto.getTrabajo() != null && dto.getTrabajo().getId() != null) {
                        trabajoOriginal = new TrabajosSPDTO(dto.getTrabajo().getId(), dto.getTrabajo().getName(), 1, null);
                    }

                    if (dto.getResultadoFinal() != null && dto.getResultadoFinal().getId() != null) {
                        resultadoOriginal = new ResultadoFinalSPDTO(dto.getResultadoFinal().getId(), dto.getResultadoFinal().getName());
                    }
                } else {
                    historico = null;
                }

                if (dto.getIncidencia().getNumFactinterno() != null && dto.getIncidencia().getNumFactinterno() != 0) {
                    try {
                        factura = facturaBIBusiness.findById(new FacturaBIDTO(dto.getIncidencia().getNumFactinterno()));
                    } catch (RuleException rex) {
                        factura = null;
                    }
                }

                cliente = clienteCCBusiness.findById(dto.getIncidencia().getCliente());
                dto.getIncidencia().setCliente(cliente);
                bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1;
                cliente.setBloqueado(bloqueado);

                AbonadosCCDTO filtro = new AbonadosCCDTO();
                filtro.setCliente(cliente);
                abonados = abonadosCCBusiness.find(filtro);
                if (abonados != null && !abonados.isEmpty() && dto.getIncidencia().getAbonado() != null
                        && dto.getIncidencia().getAbonado().getId() != null) {
                    for (AbonadosCCDTO item : abonados) {
                        if (item.getId().longValue() == dto.getIncidencia().getAbonado().getId()) {
                            abonado = item;
                            break;
                        }
                    }
                }

                if (abonado == null || abonado.getDireccion() == null) {
                    DireccionClienteCCDTO fl = new DireccionClienteCCDTO();
                    fl.setCliente(cliente);
                    List<DireccionClienteCCDTO> direcciones = direccionClienteCCBusiness.find(fl);
                    if (direcciones != null && !direcciones.isEmpty()) {
                        for (DireccionClienteCCDTO ele : direcciones) {
                            if (ele.getDireccion() != null && ele.getDireccion().getTipoDireccion() != null
                                    && ele.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.FACTURACION.getValor())) {
                                if (abonado == null) {
                                    abonado = new AbonadosCCDTO();
                                    dto.getIncidencia().setAbonado(abonado);
                                }
                                abonado.setDireccion(ele.getDireccion());
                                break;
                            }
                        }
                    }
                }

                cacheAbonadoArticulo = new HashMap<Long, List<AbonadoArticuloCCDTO>>();
                if (abonado != null && abonado.getId() != null) {
                    AbonadoArticuloCCDTO fart = new AbonadoArticuloCCDTO();
                    fart.setAbonado(abonado);
                    articulos = abonadoArticuloCCBusiness.find(fart);
                    cacheAbonadoArticulo.put(abonado.getId(), articulos);
                }

                if (historico != null && !historico.isEmpty()) {
                    lastdate = historico.get(0).getFecIntroduccion();
                    IncidenciasPasosSPDTO iorig = historico.get(historico.size() - 1);
                    update = iorig.getFecIntroduccion();
                    usuario = iorig.getUsuario();
                    iorig = null;
                } else {
                    update = lastdate = new Date();
                }

                dto.setUsuario(JSFUtils.instance.getUser().getUsername());

                tipos = tiposSPBusiness.findAll(null);
                trabajos = trabajosSPBusiness.find(new TrabajosSPDTO());
                inicializarTrabajosPorTipos(trabajos);
                prioridades = UtilsEnum.instance.parser2SelectItem(prioridadesSPBusiness.findAll(null));
                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.CERRAR_INCIDENCIA)) {
                    estados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null),
                            Arrays.asList(new Long[] { EstadosSPEnum.FINAL.getValue() }), false);
                } else {
                    estados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null));
                }
                resultados = resultadoFinalSPBusiness.find(new ResultadoFinalSPDTO());
                inicializarResultadosPorTipos(resultados);

                asignaciones = asignacionesSPBusiness
                        .find(new AsignacionesSPDTO().setCodIncidencia(dto.getIncidencia() != null ? dto.getIncidencia().getId() : null));
                plantillas = UtilsEnum.instance.parser2SelectItem(plantillaSPBusiness.findAll(null));

                if (dto.getTipo() == null) {
                    dto.setTipo(new TiposSPDTO());
                    if (tipos != null && !tipos.isEmpty())
                        dto.getTipo().setId(tipos.get(0).getId());
                }

                if (dto.getTrabajo() == null) {
                    dto.setTrabajo(new TrabajosSPDTO());
                }

                if (dto.getPrioridad() == null) {
                    dto.setPrioridad(new PrioridadesSPDTO());
                }

                if (dto.getEstado() == null) {
                    dto.setEstado(new EstadosSPDTO());
                }

                if (dto.getResultadoFinal() == null) {
                    dto.setResultadoFinal(new ResultadoFinalSPDTO());
                }

                inicialiarAlarma();

                if (dto.getEstado() != null && dto.getEstado().getId() != null && dto.getEstado().getId() == EstadosSPEnum.INICIAL.getValue()
                        && dto.getTipo() != null && dto.getTipo().getId() != null
                        && (dto.getTipo().getId() == Constantes.TiposImpagos.IMPAGO.getId()
                                || dto.getTipo().getId() == Constantes.TiposImpagos.IMPAGO_RECUERRENTE.getId())
                        && dto.getTrabajo() != null && dto.getTrabajo().getId() != null
                        && (dto.getTrabajo().getId() == Constantes.TrabajosImpagos.AVISO_SUSPENSION.getId()
                                || dto.getTrabajo().getId() == Constantes.TrabajosImpagos.AVISO_CORTE.getId())) {
                    notifImpago = new NotificacionesSPDTO();
                    notifImpago.setTipo(new TiposSPDTO(dto.getTipo().getId()));
                    notifImpago.setTrabajo(new TrabajosSPDTO(dto.getTrabajo().getId()));
                    notifImpago.setEstado(new EstadosSPDTO(dto.getEstado().getId()));
                    mostrarBtnImpago = true;

                    mailImpago = cliente.getTxtEmail();
                }

                handleRazonIncidencia();

                // recuperamos el comercial del cliente
                comercial = null;
                ClienteAtributoCCDTO atributoComercial = null;

                try {
                    atributoComercial = clienteAtributoCCBusiness
                            .findById(new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.ATRIBUTO_COMERCIAL_CLIENTE, "")));
                } catch (RuleException e) {
                    // Recurso no encontrado
                }

                if (atributoComercial != null && !StringUtils.isBlank(atributoComercial.getName())
                        && new EmailValidator().validarMail(StringUtils.trim(atributoComercial.getName()))) {
                    comercial = StringUtils.trim(atributoComercial.getName());
                }
            }

            alta = dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null;

            if (!alta) {
                documentos = gestionDocumentalCCBusiness.find(new GestionDocumentalCCDTO().setCodIncidenciaObject(dto.getIncidencia().getId()));
                if (!soloLectura) {
                    soloLectura = (dto.getEstado().getId() != null && EstadosSPEnum.FINAL.getValue() == dto.getEstado().getId()
                            && !GosPermisosEnum.tienePermiso(GosPermisosEnum.CERRAR_INCIDENCIA));
                }
            }
            documentosEliminados = new ArrayList<GestionDocumentalCCDTO>();

        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void inicializarAtributos() {
        List<IncidenciasAtributosMastSPDTO> atributos = null;
        try {
            IncidenciasAtributosMastSPDTO filtro = new IncidenciasAtributosMastSPDTO();
            filtro.setBindVisible(true);
            if (dto.getTipo() != null && dto.getTipo().getId() != null)
                filtro.setCodTipoIncidencia(dto.getTipo().getId());

            atributos = incidenciasAtributosMastSPBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        if (atributos != null && !atributos.isEmpty()) {
            if (dto.getAtributos() == null)
                dto.setAtributos(new ArrayList<>());
            boolean encontrado = false;
            for (IncidenciasAtributosMastSPDTO item : atributos) {
                encontrado = false;
                for (IncidenciasAtributosSPDTO ele : dto.getAtributos()) {
                    if (item.getId().equals(ele.getAtributo().getId())) {
                        encontrado = true;
                        break;
                    }
                }
                if (!encontrado) {
                    dto.getAtributos().add(new IncidenciasAtributosSPDTO().setAtributoObject(item));
                }
            }
        }
    }

    private void inicialiarAlarma() {
        editarAlarmaBean = new BasicAlarmaBean();
        editarAlarmaBean.setEditar(false);
        editarAlarmaBean.setEnableVolver(false);
        editarAlarmaBean.setDto(new AlarmasRADTO());
        editarAlarmaBean.getDto().setCliente(cliente);
        if (dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null) {
            editarAlarmaBean.getDto().setCodAbonado(dto.getIncidencia().getAbonado().getId());
        }

        editarAlarmaBean.setAbonados(new ArrayList<SelectItem>());
        if (abonados != null && !abonados.isEmpty()) {
            for (AbonadosCCDTO item : abonados) {
                editarAlarmaBean.getAbonados().add(new SelectItem(item.getId(), item.getTxtTerminal()));
            }
        }

        editarAlarmaBean.setFormasPago(new ArrayList<SelectItem>());
        editarAlarmaBean.getFormasPago()
                .add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ALARMA_FORMA_PAGO + "1")));
        editarAlarmaBean.getFormasPago()
                .add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ALARMA_FORMA_PAGO + "0")));
    }

    private void inicializarTrabajosPorTipos(List<TrabajosSPDTO> trlist) {
        if (trlist != null) {
            trabajosPorTipo = new HashMap<>();
            trabajosPorTipo.put(TIPOS_NO_FILTRAR, trlist);
            for (TrabajosSPDTO item : trlist) {
                if (item.getTipos() != null) {
                    for (TiposSPDTO itipo : item.getTipos()) {
                        if (!trabajosPorTipo.containsKey(itipo.getId())) {
                            trabajosPorTipo.put(itipo.getId(), new ArrayList<>(Arrays.asList(item)));
                        } else {
                            trabajosPorTipo.get(itipo.getId()).add(item);
                        }
                    }
                }
            }
        }
    }

    private void inicializarResultadosPorTipos(List<ResultadoFinalSPDTO> rslist) {
        if (rslist != null) {
            resultadosPorTipo = new HashMap<>();
            resultadosPorTipo.put(TIPOS_NO_FILTRAR, rslist);
            for (ResultadoFinalSPDTO item : rslist) {
                if (item.getTipos() != null) {
                    for (TiposSPDTO itipo : item.getTipos()) {
                        if (!resultadosPorTipo.containsKey(itipo.getId())) {
                            resultadosPorTipo.put(itipo.getId(), new ArrayList<>(Arrays.asList(item)));
                        } else {
                            resultadosPorTipo.get(itipo.getId()).add(item);
                        }
                    }
                }
            }
        }
    }

    private IncidenciasPasosSPDTO processRequest() throws BusinessException, RuleException {
        IncidenciasPasosSPDTO incidencia = null;
        String sid = null;
        String codCliente = null;
        String codAbonado = null;

        try {
            sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
            if (!StringUtils.isBlank(sid)) {
                incidencia = new IncidenciasPasosSPDTO(Long.parseLong(StringUtils.trim(sid)));
                String codSec = JSFUtils.instance.getParameter(AttributeEnum.COD_SEC.name().toLowerCase());
                if (!StringUtils.isBlank(codSec)) {
                    incidencia.setCodSeq(Long.parseLong(StringUtils.trim(codSec)));
                }
            } else {
                codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
                codAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());

                if (!StringUtils.isBlank(codCliente)) {
                    incidencia = new IncidenciasPasosSPDTO();
                    incidencia.setIncidencia(new IncidenciasSPDTO());
                    incidencia.getIncidencia().setCliente(clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(codCliente))));
                    if (!StringUtils.isBlank(codAbonado)) {
                        incidencia.getIncidencia().setAbonado(new AbonadosCCDTO(Long.parseLong(codAbonado)));
                    }
                }
            }
        } catch (NumberFormatException nfe) {
            incidencia = null;
        }

        return incidencia;
    }

    public String guardar() {
        String outcome = null;
        mostrarAviso = false;

        AsignacionesSPDTO asigComercial = null;
        if (!StringUtils.isBlank(comercial)) {
            asigComercial = new AsignacionesSPDTO(null, comercial, comercial);
        }

        try {

            if (tecnicosSelected != null && tecnicosSelected.length > 0) {
                asigSelected = new AsignacionesSPDTO[tecnicosSelected.length];
                int contador = 0;
                for (long idtec : tecnicosSelected) {
                    for (AsignacionesSPDTO a : asignaciones) {
                        if (a.getId().longValue() == idtec) {
                            asigSelected[contador++] = a;
                            break;
                        }
                    }
                }
            }

            if (validarAsignaciones) {
                if (this.asigSelected != null && this.asigSelected.length > 0) {
                    dto.setAsignaciones(Arrays.asList(asigSelected));
                } else {
                    dto.setAsignaciones(null);
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_ASIGNACIONES));
                }
            } else {
                if (asigSelected == null) {
                    dto.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
                } else {
                    dto.setAsignaciones(Arrays.asList(asigSelected));
                }
            }

            if (!StringUtils.isBlank(accionCorrectivaStyle) && StringUtils.isBlank(dto.getTxtAccion())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_ACCION_CORRECTIVA_OBL));
            }

            if (validarFecCita && (fecCita == null || UtilsEnum.instance.compararFechas(fecCita, dto.getFecCita()) != 0) && dto.getFecCita() != null
                    && UtilsEnum.instance.compararFechas(dto.getFecCita(), new Date()) < 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_FECHA_CITA));
            }

            if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
                for (IncidenciasAtributosSPDTO item : dto.getAtributos()) {
                    if (StringUtils.isBlank(item.getTxtValor()) && item.getAtributo().isBindObligatorio())
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_ATRIBUTO,
                                item.getAtributo().getName()));

                }
            }

            if (!StringUtils.isBlank(dto.getHoraCita())) {
                dto.setHoraCita(dto.getHoraCita().replace(":", ""));
            }

            // Si la alarma es valida la asociamos a la incidencia para crearla.
            if (editarAlarmaBean.isValido()) {
                dto.setAlarma(editarAlarmaBean.getDto());
            }

            logger.debug("-------------------------[INCIDENCIA STR]---------------------------------");
            logger.debug(UtilsEnum.instance.toStringObject(dto));
            logger.debug("-------------------------[INCIDENCIA END]---------------------------------");

            if (dto.getIncidencia().getId() == null && dto.getCodSeq() != null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        new Exception("INCIDENCIAS - Datos incoherentes: " + UtilsEnum.instance.toStringObject(dto)));
            }

            dto.setDocumentos(documentos);
            dto.setDocumentosEliminados(documentosEliminados);

            final List<IncidenciasPasosSPDTO> subincidenciasNotificar = new ArrayList<IncidenciasPasosSPDTO>();
            if (dto.getSubIncidencias() != null) {
                IncidenciasPasosSPDTO subIncOrig = null;
                for (IncidenciasPasosSPDTO sp : dto.getSubIncidencias()) {
                    if (sp.getIncidencia() == null || sp.getIncidencia().getId() == null) {
                        subincidenciasNotificar.add(sp);
                    } else {
                        subIncOrig = incidenciasPasosSPBusiness.findById(sp);
                        if (!sp.getEstado().getId().equals(subIncOrig.getEstado().getId())) {
                            subincidenciasNotificar.add(sp);
                        } else {
                            if ((subIncOrig.getAsignaciones() == null && sp.getAsignaciones() != null)
                                    || (subIncOrig.getAsignaciones() != null && sp.getAsignaciones() == null)) {
                                subincidenciasNotificar.add(sp);
                            } else {
                                if (subIncOrig.getAsignaciones() != null && sp.getAsignaciones() != null) {
                                    if (subIncOrig.getAsignaciones().size() != sp.getAsignaciones().size()) {
                                        subincidenciasNotificar.add(sp);
                                    } else {
                                        for (AsignacionesSPDTO a : sp.getAsignaciones()) {
                                            if (!subIncOrig.getAsignaciones().contains(a)) {
                                                subincidenciasNotificar.add(sp);
                                                break;
                                            }
                                        }
                                    }
                                }

                            }
                        }
                    }
                }
            }

            if (dto.getIncidencia().getId() != null) {
                Long cod = incidenciasPasosSPBusiness.obtenerCodSecMax(dto);
                if (dto.getCodSeq().equals(cod)) {
                    // update
                    incidenciasPasosSPBusiness.modify(dto);
                    actualizarValoresIntegrarGoogleCalendar();
                } else {
                    mostrarAviso = true;
                }
            } else {
                // persist
                incidenciasPasosSPBusiness.create(dto);
                actualizarValoresIntegrarGoogleCalendar();
            }

            if (!mostrarAviso) {
                dto.getIncidencia().setAbonado(abonado);
                if (asigComercial != null) {
                    if (dto.getAsignaciones() == null || dto.getAsignaciones().isEmpty())
                        dto.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
                    else {
                        List<AsignacionesSPDTO> l = new ArrayList<AsignacionesSPDTO>();
                        l.addAll(dto.getAsignaciones());
                        dto.setAsignaciones(l);
                    }
                    dto.getAsignaciones().add(asigComercial);
                }

                if (factura != null && !StringUtils.isBlank(factura.getNumFactura())) {
                    dto.getIncidencia().setNumFactinterno(factura.getId());
                    dto.getIncidencia().setNumFactura(factura.getNumFactura());
                }

                new Thread(new Runnable() {

                    @Override
                    public void run() {
                        try {
                            incidenciasPasosSPBusiness.lanzarNotificaciones(dto);

                            if (subincidenciasNotificar != null && !subincidenciasNotificar.isEmpty()) {
                                for (IncidenciasPasosSPDTO sip : subincidenciasNotificar) {
                                    incidenciasPasosSPBusiness.lanzarNotificaciones(sip);
                                }
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }

                    }
                }).start();

                if (volverABuscador) {
                    outcome = StaticRed.BUSCAR_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT;
                }
                if (volverAHome) {
                    outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
                }
                if (StringUtils.isBlank(outcome)) {
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + dto.getIncidencia().getCliente().getId();
                }

                JSFUtils.instance.addResponseParam(AttributeEnum.ID.name().toLowerCase(), dto.getIncidencia().getId());
            }
        } catch (BusinessException e) {
            if (alta) {
                dto.getIncidencia().setId(null);
                dto.setCodSeq(null);
            }
            if (asigComercial != null)
                dto.getAsignaciones().remove(asigComercial);

            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            if (alta) {
                dto.getIncidencia().setId(null);
                dto.setCodSeq(null);
            }
            if (asigComercial != null)
                dto.getAsignaciones().remove(asigComercial);

            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        return outcome;
    }

    private void actualizarValoresIntegrarGoogleCalendar() {

        if (abonados != null && !abonados.isEmpty() && dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null
                && dto.getIncidencia().getAbonado().getId() != null) {
            for (AbonadosCCDTO item : abonados) {
                if (dto.getIncidencia().getAbonado().getId().equals(item.getId())) {
                    dto.getIncidencia().setAbonado(item);
                    break;
                }
            }
        }

        // recuperamos los datos de los combos...
        if (tipos != null && !tipos.isEmpty() && dto.getTipo() != null && dto.getTipo().getId() != null) {
            for (TiposSPDTO t : tipos) {
                if (t.getId().equals(dto.getTipo().getId())) {
                    dto.getTipo().setName(t.getName());
                    break;
                }
            }
        }

        if (trabajos != null && !trabajos.isEmpty() && dto.getTrabajo() != null && dto.getTrabajo().getId() != null) {
            for (TrabajosSPDTO s : trabajos) {
                if (dto.getTrabajo().getId().equals((Long) s.getId())) {
                    dto.getTrabajo().setName(s.getName());
                    break;
                }
            }
        }

        if (prioridades != null && !prioridades.isEmpty() && dto.getPrioridad() != null && dto.getPrioridad().getId() != null) {
            for (SelectItem s : prioridades) {
                if (dto.getPrioridad().getId().equals((Long) s.getValue())) {
                    dto.getPrioridad().setName(s.getLabel());
                    break;
                }
            }
        }

        if (estados != null && !estados.isEmpty() && dto.getEstado() != null && dto.getEstado().getId() != null) {
            for (SelectItem s : estados) {
                if (dto.getEstado().getId().equals((Long) s.getValue())) {
                    dto.getEstado().setName(s.getLabel());
                    break;
                }
            }
        }

        if (resultados != null && !resultados.isEmpty() && dto.getResultadoFinal() != null && dto.getResultadoFinal().getId() != null) {
            for (ResultadoFinalSPDTO s : resultados) {
                if (dto.getResultadoFinal().getId().equals((Long) s.getId())) {
                    dto.getResultadoFinal().setName(s.getName());
                    break;
                }
            }
        }

        if (integarcionGoogleAPI) {
            if (dto.getFecCita() != null) {
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    // actualizamos o creamos
                    if (dto.getIncidencia().getAbonado() == null) {
                        dto.getIncidencia().setAbonado(new AbonadosCCDTO());
                        dto.getIncidencia().getAbonado().setDireccion(abonado.getDireccion());
                    }
                    googleCalendarFacade.addEvent(dto);
                }
            } else {
                // miramos si existe y si es así borramos
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    googleCalendarFacade.removeEvent(dto);
                }
            }
        }
    }

    public String actionReload() {
        String outcome = StaticRed.ALTA_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                + String.valueOf(dto.getIncidencia().getId());
        if (volverABuscador) {
            outcome += StaticRed.AND + AttributeEnum.BACK_SEARCH.name().toLowerCase() + "=1";
        }
        return outcome;
    }

    public String volver() {
        String outcome = "";
        if (volverABuscador) {
            outcome = StaticRed.BUSCAR_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT;
        }
        if (volverAHome) {
            outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
        }
        if (StringUtils.isBlank(outcome)) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + dto.getIncidencia().getCliente().getId();
        }
        return outcome;
    }

    public void handleRazonIncidencia(ValueChangeEvent evt) {
        handleRazonIncidencia((Long) evt.getNewValue());

    }

    public void handleRazonIncidencia() {
        handleRazonIncidencia(dto.getTipo().getId());
    }

    public void handleRazonIncidencia(Long idTipo) {

        recomendaciones = "";
        if (idTipo != null && tipos != null && !tipos.isEmpty()) {
            for (TiposSPDTO item : tipos) {
                if (item.getId().equals(idTipo)) {
                    recomendaciones = item.getDescriptionHTML();
                    break;
                }
            }
        }

        if (dto.getAtributos() == null) {
            dto.setAtributos(new ArrayList<>());
        }

        if (!dto.getAtributos().isEmpty()) {
            List<IncidenciasAtributosSPDTO> toDel = new ArrayList<>();
            for (IncidenciasAtributosSPDTO item : dto.getAtributos()) {
                if (StringUtils.isBlank(item.getTxtValor()) && item.getAtributo().getCodTipoIncidencia() != null
                        && !item.getAtributo().getCodTipoIncidencia().equals(idTipo)) {
                    toDel.add(item);
                }
            }

            for (IncidenciasAtributosSPDTO item : toDel) {
                dto.getAtributos().remove(item);
            }

        }
        inicializarAtributos();

        if (trabajosPorTipo.containsKey(idTipo)) {
            trabajos = trabajosPorTipo.get(idTipo);
            if (trabajoOriginal != null && trabajoOriginal.getId() != null) {
                TrabajosSPDTO encontrado = UtilsEnum.instance.findSecuencial(trabajos, trabajoOriginal);
                if (encontrado == null) {
                    List<TrabajosSPDTO> temp = new ArrayList<TrabajosSPDTO>(trabajos.size() + 1);
                    temp.addAll(trabajos);
                    temp.add(trabajoOriginal);
                    trabajos = temp;
                }
            }
        } else {
            trabajos = trabajosPorTipo.get(TIPOS_NO_FILTRAR);
        }

        if (resultadosPorTipo.containsKey(idTipo)) {
            resultados = resultadosPorTipo.get(idTipo);
            if (resultadoOriginal != null && resultadoOriginal.getId() != null) {
                ResultadoFinalSPDTO encontrado = UtilsEnum.instance.findSecuencial(resultados, resultadoOriginal);
                if (encontrado == null) {
                    List<ResultadoFinalSPDTO> temp = new ArrayList<>(resultados.size() + 1);
                    temp.addAll(resultados);
                    temp.add(resultadoOriginal);
                    resultados = temp;
                }
            }
        } else {
            resultados = resultadosPorTipo.get(TIPOS_NO_FILTRAR);
        }
    }

    public void actualizarAbonado(ValueChangeEvent evt) {
        Long nid = (Long) evt.getNewValue();

        abonado = null;
        if (nid != null && abonados != null && !abonados.isEmpty()) {
            for (AbonadosCCDTO item : abonados) {
                if (item.getId().equals(nid)) {
                    abonado = item;
                    break;
                }
            }
        }

        if (abonado != null) {
            if (cacheAbonadoArticulo.containsKey(abonado.getId())) {
                articulos = cacheAbonadoArticulo.get(abonado.getId());
            } else {
                try {
                    AbonadoArticuloCCDTO fart = new AbonadoArticuloCCDTO();
                    fart.setAbonado(abonado);
                    articulos = abonadoArticuloCCBusiness.find(fart);
                    cacheAbonadoArticulo.put(abonado.getId(), articulos);
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
            }
        }
    }

    public void guardarAlarma(ActionEvent event) {

        boolean error = false;

        if (editarAlarmaBean.getDto().getCliente() == null || editarAlarmaBean.getDto().getCliente().getId() == null) {
            error = true;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_CLIENTE)));
        }

        // if (editarAlarmaBean.getDto().getImpAlarma() == null) {
        // error = true;
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_IMPORTE)));
        // }

        if (StringUtils.isBlank(editarAlarmaBean.getDto().getTxtDirmail())) {
            error = true;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_DIRMAIL)));
        }

        if (StringUtils.isBlank(editarAlarmaBean.getDto().getTxtSubject())) {
            error = true;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_SUBJECT)));
        }

        if (!error) {
            recordatorio = false;
        }
        editarAlarmaBean.setValido(!error);
    }

    public String redireccionarAlarma() {
        return null;
    }

    public void abrirRecordatorio(ActionEvent event) {
        recordatorio = true;

        if (StringUtils.isBlank(editarAlarmaBean.getDto().getTxtSubject()) || !editarAlarmaBean.isValido()) {
            String cadena = "";
            if (tipos != null && !tipos.isEmpty()) {
                for (TiposSPDTO item : tipos) {
                    if (item.getId().longValue() == dto.getTipo().getId().longValue()) {
                        cadena = item.getName();
                        break;
                    }
                }
            }

            if (trabajos != null && !trabajos.isEmpty()) {
                for (TrabajosSPDTO item : trabajos) {
                    if (item.getId() != null && ((Long) item.getId()).longValue() == dto.getTrabajo().getId()) {
                        cadena = (StringUtils.isBlank(cadena)) ? item.getName() : cadena + " - " + item.getName();
                        break;
                    }
                }
            }
            editarAlarmaBean.getDto().setTxtSubject(cadena);
        }
    }

    public void abrirCalendarioCitas(ActionEvent evt) {

        AsignacionesSPDTO[] selected = null;
        if (asigSelected == null && tecnicosSelected != null && tecnicosSelected.length > 0) {
            selected = new AsignacionesSPDTO[tecnicosSelected.length];
            for (int i = 0; i < tecnicosSelected.length; i++) {
                selected[i] = new AsignacionesSPDTO(tecnicosSelected[i]);
            }
        } else {
            selected = asigSelected;
        }
        asignarCita.init(dto, selected, new CallBackAction() {
            @Override
            public void action() {
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:SS");
                // if (TimeZone.getDefault().useDaylightTime() && TimeZone.getDefault().inDaylightTime(asignarCita.getDto().getFecCita())) {
                // GregorianCalendar gc = new GregorianCalendar();
                // gc.setTime(dto.getFecCita());
                // gc.add(GregorianCalendar.HOUR_OF_DAY, -1);
                // gc.setTimeZone(TimeZone.getDefault());
                // dto.setFecCita(gc.getTime());
                // } else {
                dto.setFecCita(asignarCita.getDto().getFecCita());
                // }
                dto.setHoraCita(sdf.format(asignarCita.getDto().getFecCita()));
            }
        });
    }

    public void asignarAtributos(ActionEvent evt) {
        visibleAtributos = false;
        if (selectedAtrib != null && !selectedAtrib.isEmpty()) {
            if (dto.getAtributos() == null) {
                dto.setAtributos(new ArrayList<IncidenciasAtributosSPDTO>());
            }
            for (IncidenciasAtributosMastSPDTO item : selectedAtrib) {
                dto.getAtributos().add(new IncidenciasAtributosSPDTO().setAtributoObject(item));
            }
        }
    }

    public void abrirAtributos(ActionEvent evt) {
        visibleAtributos = true;
        listAtrib = new ArrayList<IncidenciasAtributosMastSPDTO>();
        selectedAtrib = new ArrayList<IncidenciasAtributosMastSPDTO>();
        try {
            List<IncidenciasAtributosMastSPDTO> aux = incidenciasAtributosMastSPBusiness
                    .find(new IncidenciasAtributosMastSPDTO().setTipoIncidenciaObject(dto.getTipo() != null ? dto.getTipo().getId() : null));

            if (aux != null && !aux.isEmpty()) {
                boolean encontrado = false;
                for (IncidenciasAtributosMastSPDTO i : aux) {
                    encontrado = false;
                    if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
                        for (IncidenciasAtributosSPDTO ele : dto.getAtributos()) {
                            if (i.getId().equals(ele.getAtributo().getId())) {
                                encontrado = true;
                                break;
                            }
                        }
                    }
                    if (!encontrado) {
                        if (i.getCodTipoIncidencia() != null && tipos != null && !tipos.isEmpty()) {
                            for (TiposSPDTO t : tipos) {
                                if (t.getId().equals(i.getCodTipoIncidencia())) {
                                    i.setDescription(t.getName());
                                }
                            }
                        }
                        listAtrib.add(i);
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        if (documentos == null) {
            documentos = new ArrayList<GestionDocumentalCCDTO>();
        }
        GestionDocumentalCCDTO doc = new GestionDocumentalCCDTO();
        doc.setFecFichero(new Date());
        doc.setName(event.getFile().getFileName());
        doc.setTipo(event.getFile().getContentType());
        doc.setBinFichero(event.getFile().getContent());
        documentos.add(doc);
    }

    public void deleteDocument(ActionEvent e) {
        GestionDocumentalCCDTO d = (GestionDocumentalCCDTO) e.getComponent().getAttributes().get("ele");
        if (d != null) {
            documentos.remove(d);
            if (d.getId() != null) {
                documentosEliminados.add(d);
            }
        }
    }

    public void manejadorPlantilla() {
        try {
            if (codPlanOrig != null && codPlanOrig.equals(dto.getIncidencia().getCodPlantilla())) {
                dto.setSubIncidencias(subIncidenciasOrig);
            } else {
                PlantillaSPDTO p = plantillaSPBusiness.findById(new PlantillaSPDTO(dto.getIncidencia().getCodPlantilla()));
                dto.setSubIncidencias(new ArrayList<IncidenciasPasosSPDTO>());
                if (p.getIncidencias() != null && !p.getIncidencias().isEmpty()) {
                    IncidenciasPasosSPDTO i = null;
                    for (PlantillaIncidenciaSPDTO item : p.getIncidencias()) {
                        i = new IncidenciasPasosSPDTO();
                        i.setIncidencia(new IncidenciasSPDTO());
                        i.getIncidencia().setAbonado(dto.getIncidencia().getAbonado());
                        i.getIncidencia().setCliente(dto.getIncidencia().getCliente());
                        i.setEstado(item.getEstado());
                        i.setPrioridad(item.getPrioridad());
                        i.setResultadoFinal(item.getResultado());
                        i.setTipo(item.getTipo());
                        i.setTrabajo(item.getTrabajo());
                        i.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
                        if (item.getAsignaciones() != null && !item.getAsignaciones().isEmpty()) {
                            for (PlanIncAsignacionesSPDTO a : item.getAsignaciones()) {
                                i.getAsignaciones().add(a.getAsignacion());
                            }
                        }
                        dto.getSubIncidencias().add(i);
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void habilitarPlantillas(ActionEvent evt) {
        bloquearPlantilla = false;
    }

    public void abrirAsigSubIncidencias(ActionEvent evt) {
        this.editarAsignacionesSubincidencias = true;
        subIncidenciaSelect = (IncidenciasPasosSPDTO) evt.getComponent().getAttributes().get("ele");
        if (subIncidenciaSelect != null) {
            asignacionesSubIncidencias = subIncidenciaSelect.getAsignaciones();
        }
    }

    public void guardarAsigSubIncidencias(ActionEvent evt) {
        if (subIncidenciaSelect != null) {
            subIncidenciaSelect.setAsignaciones(asignacionesSubIncidencias);
        }
    }

    public void mostrarFormularioImpago(ActionEvent evt) {
        this.mostrarCartaImpago = true;
    }

    public void cerrarFormularioImpago(ActionEvent evt) {
        this.mostrarCartaImpago = false;
    }

    public void imprimirCartaImpago(ActionEvent evt) {
        try {
            NotificacionesSPDTO notif = notificacionesSPBusiness.obtenerNotificacion(notifImpago);
            InputStream is = incidenciasPasosSPBusiness.generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId());
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey()
                    + String.valueOf(notif.getTrabajo().getId()) + obtenerLocale(cliente.getId()));
            String name = (param != null && !StringUtils.isBlank(param.getValor())) ? param.getValor() : null;

            cartaImpagoFile = new StreamedContent() {
                @Override
                public InputStream getStream() {
                    return is;
                }

                @Override
                public String getName() {
                    return (name != null ? name : "CartaImpago" + TipoReportingEnum.PDF.getExtension());
                }

                @Override
                public String getContentType() {
                    return TipoReportingEnum.PDF.getContentType();
                }

                @Override
                public String getContentEncoding() {
                    return null;
                }

                @Override
                public Integer getContentLength() {
                    return null;
                }
            };
            mostrarCartaImpago = false;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void envioCartaImpago(ActionEvent evt) {
        try {
            if (!StringUtils.isBlank(mailImpago)) {
                ParamGSDTO param = null;
                DecimalNumberConverter fdc = new DecimalNumberConverter();

                SimpleDateFormat ffecha = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
                SimpleDateFormat fmesanio = new SimpleDateFormat(UtilsEnum.instance.MYEAR_FORMAT);
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(new Date());
                gc.add(GregorianCalendar.DAY_OF_YEAR, 15);
                MailDTO mdto = new MailDTO();

                NotificacionesSPDTO notif = notificacionesSPBusiness.obtenerNotificacion(notifImpago);
                String locale = obtenerLocale(cliente.getId());

                Map<String, String> map = new HashMap<String, String>();

                if (notif != null && !StringUtils.isBlank(notif.getAsunto())) {
                    mdto.setSubject(notif.getAsunto());
                } else {
                    param = paramGSBusiness.obtenerParametro(
                            FinalParamGSEnum.IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO.getKey() + String.valueOf(notifImpago.getTrabajo().getId()) + locale);
                    if (param != null && !StringUtils.isBlank(param.getValor()))
                        mdto.setSubject(param.getValor());
                    else
                        mdto.setSubject("Impago");

                }

                param = paramGSBusiness
                        .obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_TRABAJO.getKey() + String.valueOf(notifImpago.getTrabajo().getId()));
                mdto.setTemplate(StringUtils.replace(param.getValor(), ".vm", locale + ".vm"));

                mdto.setMails(new ArrayList<>());
                mdto.getMails().add(mailImpago);
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_ECERTIFICADO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mdto.setBccmails(Arrays.asList(StringUtils.trim(param.getValor())));
                }

                map.put(Constantes.Mail.Body.Incidencias.CartaImpago.SUBJECT, mdto.getSubject());
                map.put(Constantes.Mail.Body.Incidencias.CartaImpago.MES_ANIO, fmesanio.format(factura.getFecEmision())); // fec emision
                map.put(Constantes.Mail.Body.Incidencias.CartaImpago.FECHA_PAGO, ffecha.format(gc.getTime())); // fec vencimiento

                CarteraCODTO co = new CarteraCODTO();
                co.setCodCliente(cliente.getId());
                map.put(Constantes.Mail.Body.Incidencias.CartaImpago.DEUDA_ACUMULADA,
                        fdc.getAsString(null, null, carteraCOBusiness.obtenerImporteClienteCartera(co)));

                IntroCarteraCODTO intro = new IntroCarteraCODTO();
                intro.setCodIncidencia(dto.getIncidencia().getId());
                List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
                if (valorDeuda != null && !valorDeuda.isEmpty()) {
                    map.put(Constantes.Mail.Body.Incidencias.CartaImpago.DEUDA_DEVUELTA, fdc.getAsString(null, null, valorDeuda.get(0)));
                }

                map.put(Constantes.Mail.Body.Incidencias.CartaImpago.NOMBRE_CLIENTE, dto.getIncidencia().getCliente().getName());

                AttachementDTO attach = null;
                attach = new AttachementDTO();

                param = paramGSBusiness.obtenerParametro(
                        FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey() + String.valueOf(notifImpago.getTrabajo().getId()) + locale);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    attach.setName(param.getValor());
                } else {
                    attach.setName("Notificacion.pdf");
                }

                attach.setStream(incidenciasPasosSPBusiness.generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId()));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FROM);
                try {
                    if (param != null && !StringUtils.isBlank(param.getValor()) && EmailValidator.getInstance().validarMail(param.getValor())) {
                        clienteMailBusiness.sendMail(mdto, map, "", param.getValor(),
                                attach != null ? new AttachementDTO[] { attach } : new AttachementDTO[] {});
                    } else {
                        clienteMailBusiness.sendMail(mdto, map, attach != null ? new AttachementDTO[] { attach } : new AttachementDTO[] {});
                    }
                    // Carta enviada
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_IMPAGO_ENV)));
                    mostrarCartaImpago = false;
                } catch (MailBusinessException mbe) {
                    logger.error(mbe.getMessage(), mbe);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_SEND_MAIL)));
                }
            } else {
                // No se indica destinatario
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_IMPAGO_ENV_ERR)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private String obtenerLocale(Long codCliente) {
        if (codCliente == null)
            return "";
        ClienteAtributoCCDTO filtro = new ClienteAtributoCCDTO();
        filtro.setCliente(new ClienteCCDTO(codCliente));
        filtro.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE));
        try {
            List<ClienteAtributoCCDTO> list = clienteAtributoCCBusiness.find(filtro);
            if (list != null && !list.isEmpty()) {
                return "_" + StringUtils.trim(list.get(0).getName());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return "";
    }

    public void handleDownload(ActionEvent e) {
        fileDownload = gestionDocumentalCCBusiness.getFile((GestionDocumentalCCDTO) e.getComponent().getAttributes().get("dto"));
    }

    public boolean renderedEditComponents() {
        if (soloLectura) {
            return false;
        }

        if (alta) {
            return GosPermisosEnum.areAnyGranted(GosPermisosEnum.ALTA_INCIDENCIAS);
        } else {
            if (GosPermisosEnum.areAnyGranted(GosPermisosEnum.EDITAR_INCIDENCIAS)) {
                if (bloqueado) {
                    return GosPermisosEnum.areAllGranted(GosPermisosEnum.EDITAR_EN_BLOQUEO);
                } else {
                    return true;
                }
            } else {
                return false;
            }
        }
    }

    public StreamedContent getFileDownload() {
        return fileDownload;
    }

    public void setFileDownload(StreamedContent fileDownload) {
        this.fileDownload = fileDownload;
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the tiposSPBusiness
     */
    public ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    /**
     * @param tiposSPBusiness
     *            the tiposSPBusiness to set
     */
    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    /**
     * @return the trabajosSPBusiness
     */
    public ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    /**
     * @param trabajosSPBusiness
     *            the trabajosSPBusiness to set
     */
    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    /**
     * @return the prioridadesSPBusiness
     */
    public IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    /**
     * @param prioridadesSPBusiness
     *            the prioridadesSPBusiness to set
     */
    public void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    /**
     * @return the estadosSPBusiness
     */
    public IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    /**
     * @param estadosSPBusiness
     *            the estadosSPBusiness to set
     */
    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    /**
     * @return the tipos
     */
    public List<TiposSPDTO> getTipos() {
        return tipos;
    }

    /**
     * @param tipos
     *            the tipos to set
     */
    public void setTipos(List<TiposSPDTO> tipos) {
        this.tipos = tipos;
    }

    /**
     * @return the recomendaciones
     */
    public String getRecomendaciones() {
        return recomendaciones;
    }

    /**
     * @param recomendaciones
     *            the recomendaciones to set
     */
    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = recomendaciones;
    }

    /**
     * @return the prioridades
     */
    public List<SelectItem> getPrioridades() {
        return prioridades;
    }

    /**
     * @param prioridades
     *            the prioridades to set
     */
    public void setPrioridades(List<SelectItem> prioridades) {
        this.prioridades = prioridades;
    }

    /**
     * @return the estados
     */
    public List<SelectItem> getEstados() {
        return estados;
    }

    /**
     * @param estados
     *            the estados to set
     */
    public void setEstados(List<SelectItem> estados) {
        this.estados = estados;
    }

    /**
     * @return the dto
     */
    public IncidenciasPasosSPDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(IncidenciasPasosSPDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the historico
     */
    public List<IncidenciasPasosSPDTO> getHistorico() {
        return historico;
    }

    /**
     * @param historico
     *            the historico to set
     */
    public void setHistorico(List<IncidenciasPasosSPDTO> historico) {
        this.historico = historico;
    }

    /**
     * @return the update
     */
    public Date getUpdate() {
        return update;
    }

    /**
     * @param update
     *            the update to set
     */
    public void setUpdate(Date update) {
        this.update = update;
    }

    /**
     * @return the lastdate
     */
    public Date getLastdate() {
        return lastdate;
    }

    /**
     * @param lastdate
     *            the lastdate to set
     */
    public void setLastdate(Date lastdate) {
        this.lastdate = lastdate;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the abonadosCCBusiness
     */
    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the abonado
     */
    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the abonados
     */
    public List<AbonadosCCDTO> getAbonados() {
        return abonados;
    }

    /**
     * @param abonados
     *            the abonados to set
     */
    public void setAbonados(List<AbonadosCCDTO> abonados) {
        this.abonados = abonados;
    }

    /**
     * @return the asignaciones
     */
    public List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    /**
     * @return the asigSelected
     */
    public AsignacionesSPDTO[] getAsigSelected() {
        return asigSelected;
    }

    /**
     * @param asigSelected
     *            the asigSelected to set
     */
    public void setAsigSelected(AsignacionesSPDTO[] asigSelected) {
        this.asigSelected = asigSelected;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    /**
     * @return the asignarCita
     */
    public AsignarCita getAsignarCita() {
        return asignarCita;
    }

    /**
     * @param asignarCita
     *            the asignarCita to set
     */
    public void setAsignarCita(AsignarCita asignarCita) {
        this.asignarCita = asignarCita;
    }

    /**
     * @return the abonadoArticuloCCBusiness
     */
    public IAbonadoArticuloCCBusiness getAbonadoArticuloCCBusiness() {
        return abonadoArticuloCCBusiness;
    }

    /**
     * @param abonadoArticuloCCBusiness
     *            the abonadoArticuloCCBusiness to set
     */
    public void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    /**
     * @return the articulos
     */
    public List<AbonadoArticuloCCDTO> getArticulos() {
        return articulos;
    }

    /**
     * @param articulos
     *            the articulos to set
     */
    public void setArticulos(List<AbonadoArticuloCCDTO> articulos) {
        this.articulos = articulos;
    }

    /**
     * @return the direccionClienteCCBusiness
     */
    public IDireccionClienteCCBusiness getDireccionClienteCCBusiness() {
        return direccionClienteCCBusiness;
    }

    /**
     * @param direccionClienteCCBusiness
     *            the direccionClienteCCBusiness to set
     */
    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    /**
     * @return the resultadoFinalSPBusiness
     */
    public IResultadoFinalSPBusiness getResultadoFinalSPBusiness() {
        return resultadoFinalSPBusiness;
    }

    /**
     * @param resultadoFinalSPBusiness
     *            the resultadoFinalSPBusiness to set
     */
    public void setResultadoFinalSPBusiness(IResultadoFinalSPBusiness resultadoFinalSPBusiness) {
        this.resultadoFinalSPBusiness = resultadoFinalSPBusiness;
    }

    public List<TrabajosSPDTO> getTrabajos() {
        return trabajos;
    }

    public void setTrabajos(List<TrabajosSPDTO> trabajos) {
        this.trabajos = trabajos;
    }

    public List<ResultadoFinalSPDTO> getResultados() {
        return resultados;
    }

    public void setResultados(List<ResultadoFinalSPDTO> resultados) {
        this.resultados = resultados;
    }

    /**
     * @return the alta
     */
    public boolean isAlta() {
        return alta;
    }

    /**
     * @param alta
     *            the alta to set
     */
    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    /**
     * @return the editarAlarmaBean
     */
    public BasicAlarmaBean getEditarAlarmaBean() {
        return editarAlarmaBean;
    }

    /**
     * @param editarAlarmaBean
     *            the editarAlarmaBean to set
     */
    public void setEditarAlarmaBean(BasicAlarmaBean editarAlarmaBean) {
        this.editarAlarmaBean = editarAlarmaBean;
    }

    /**
     * @return the recordatorio
     */
    public boolean isRecordatorio() {
        return recordatorio;
    }

    /**
     * @param recordatorio
     *            the recordatorio to set
     */
    public void setRecordatorio(boolean recordatorio) {
        this.recordatorio = recordatorio;
    }

    /**
     * @return the clienteBloqueoCCBusiness
     */
    public IClienteBloqueoCCBusiness getClienteBloqueoCCBusiness() {
        return clienteBloqueoCCBusiness;
    }

    /**
     * @param clienteBloqueoCCBusiness
     *            the clienteBloqueoCCBusiness to set
     */
    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    /**
     * @return the mostrarAviso
     */
    public boolean isMostrarAviso() {
        return mostrarAviso;
    }

    /**
     * @param mostrarAviso
     *            the mostrarAviso to set
     */
    public void setMostrarAviso(boolean mostrarAviso) {
        this.mostrarAviso = mostrarAviso;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the bloqueado
     */
    public boolean isBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    /**
     * @return the googleCalendarFacade
     */
    public IGoogleCalendarFacade getGoogleCalendarFacade() {
        return googleCalendarFacade;
    }

    /**
     * @param googleCalendarFacade
     *            the googleCalendarFacade to set
     */
    public void setGoogleCalendarFacade(IGoogleCalendarFacade googleCalendarFacade) {
        this.googleCalendarFacade = googleCalendarFacade;
    }

    /**
     * @return the usuario
     */
    public final String getUsuario() {
        return usuario;
    }

    /**
     * @param usuario
     *            the usuario to set
     */
    public final void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /**
     * @return the incidenciasAtributosSPBusiness
     */
    public final IIncidenciasAtributosSPBusiness getIncidenciasAtributosSPBusiness() {
        return incidenciasAtributosSPBusiness;
    }

    /**
     * @param incidenciasAtributosSPBusiness
     *            the incidenciasAtributosSPBusiness to set
     */
    public final void setIncidenciasAtributosSPBusiness(IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness) {
        this.incidenciasAtributosSPBusiness = incidenciasAtributosSPBusiness;
    }

    /**
     * @return the filtersAttrib
     */
    public final List<IncidenciasAtributosMastSPDTO> getFiltersAttrib() {
        return filtersAttrib;
    }

    /**
     * @param filtersAttrib
     *            the filtersAttrib to set
     */
    public final void setFiltersAttrib(List<IncidenciasAtributosMastSPDTO> filtersAttrib) {
        this.filtersAttrib = filtersAttrib;
    }

    /**
     * @return the selectedAtrib
     */
    public final List<IncidenciasAtributosMastSPDTO> getSelectedAtrib() {
        return selectedAtrib;
    }

    /**
     * @param selectedAtrib
     *            the selectedAtrib to set
     */
    public final void setSelectedAtrib(List<IncidenciasAtributosMastSPDTO> selectedAtrib) {
        this.selectedAtrib = selectedAtrib;
    }

    /**
     * @return the listAtrib
     */
    public final List<IncidenciasAtributosMastSPDTO> getListAtrib() {
        return listAtrib;
    }

    /**
     * @param listAtrib
     *            the listAtrib to set
     */
    public final void setListAtrib(List<IncidenciasAtributosMastSPDTO> listAtrib) {
        this.listAtrib = listAtrib;
    }

    /**
     * @return the visibleAtributos
     */
    public final boolean isVisibleAtributos() {
        return visibleAtributos;
    }

    /**
     * @param visibleAtributos
     *            the visibleAtributos to set
     */
    public final void setVisibleAtributos(boolean visibleAtributos) {
        this.visibleAtributos = visibleAtributos;
    }

    /**
     * @return the incidenciasAtributosMastSPBusiness
     */
    public final IIncidenciasAtributosMastSPBusiness getIncidenciasAtributosMastSPBusiness() {
        return incidenciasAtributosMastSPBusiness;
    }

    /**
     * @param incidenciasAtributosMastSPBusiness
     *            the incidenciasAtributosMastSPBusiness to set
     */
    public final void setIncidenciasAtributosMastSPBusiness(IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness) {
        this.incidenciasAtributosMastSPBusiness = incidenciasAtributosMastSPBusiness;
    }

    /**
     * @return the soloLectura
     */
    public final boolean isSoloLectura() {
        return soloLectura;
    }

    /**
     * @param soloLectura
     *            the soloLectura to set
     */
    public final void setSoloLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;
    }

    /**
     * @return the documentos
     */
    public final List<GestionDocumentalCCDTO> getDocumentos() {
        return documentos;
    }

    /**
     * @param documentos
     *            the documentos to set
     */
    public final void setDocumentos(List<GestionDocumentalCCDTO> documentos) {
        this.documentos = documentos;
    }

    /**
     * @return the gestionDocumentalCCBusiness
     */
    public final IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    /**
     * @param gestionDocumentalCCBusiness
     *            the gestionDocumentalCCBusiness to set
     */
    public final void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    /**
     * @return the bloquearPlantilla
     */
    public final boolean isBloquearPlantilla() {
        return bloquearPlantilla;
    }

    /**
     * @param bloquearPlantilla
     *            the bloquearPlantilla to set
     */
    public final void setBloquearPlantilla(boolean bloquearPlantilla) {
        this.bloquearPlantilla = bloquearPlantilla;
    }

    /**
     * @return the plantillaSPBusiness
     */
    public final IPlantillaSPBusiness getPlantillaSPBusiness() {
        return plantillaSPBusiness;
    }

    /**
     * @param plantillaSPBusiness
     *            the plantillaSPBusiness to set
     */
    public final void setPlantillaSPBusiness(IPlantillaSPBusiness plantillaSPBusiness) {
        this.plantillaSPBusiness = plantillaSPBusiness;
    }

    /**
     * @return the plantillas
     */
    public final List<SelectItem> getPlantillas() {
        return plantillas;
    }

    /**
     * @param plantillas
     *            the plantillas to set
     */
    public final void setPlantillas(List<SelectItem> plantillas) {
        this.plantillas = plantillas;
    }

    /**
     * @return the subIncidenciasOrig
     */
    public final List<IncidenciasPasosSPDTO> getSubIncidenciasOrig() {
        return subIncidenciasOrig;
    }

    /**
     * @param subIncidenciasOrig
     *            the subIncidenciasOrig to set
     */
    public final void setSubIncidenciasOrig(List<IncidenciasPasosSPDTO> subIncidenciasOrig) {
        this.subIncidenciasOrig = subIncidenciasOrig;
    }

    /**
     * @return the codPlanOrig
     */
    public final Long getCodPlanOrig() {
        return codPlanOrig;
    }

    /**
     * @param codPlanOrig
     *            the codPlanOrig to set
     */
    public final void setCodPlanOrig(Long codPlanOrig) {
        this.codPlanOrig = codPlanOrig;
    }

    /**
     * @return the editarAsignacionesSubincidencias
     */
    public final boolean isEditarAsignacionesSubincidencias() {
        return editarAsignacionesSubincidencias;
    }

    /**
     * @param editarAsignacionesSubincidencias
     *            the editarAsignacionesSubincidencias to set
     */
    public final void setEditarAsignacionesSubincidencias(boolean editarAsignacionesSubincidencias) {
        this.editarAsignacionesSubincidencias = editarAsignacionesSubincidencias;
    }

    /**
     * @return the asignacionesSubIncidencias
     */
    public final List<AsignacionesSPDTO> getAsignacionesSubIncidencias() {
        return asignacionesSubIncidencias;
    }

    /**
     * @param asignacionesSubIncidencias
     *            the asignacionesSubIncidencias to set
     */
    public final void setAsignacionesSubIncidencias(List<AsignacionesSPDTO> asignacionesSubIncidencias) {
        this.asignacionesSubIncidencias = asignacionesSubIncidencias;
    }

    public String getAccionCorrectivaStyle() {
        return accionCorrectivaStyle;
    }

    public void setAccionCorrectivaStyle(String accionCorrectivaStyle) {
        this.accionCorrectivaStyle = accionCorrectivaStyle;
    }

    public IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public final IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    public final FacturaBIDTO getFactura() {
        return factura;
    }

    public final void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public final void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
    }

    public INotificacionesSPBusiness getNotificacionesSPBusiness() {
        return notificacionesSPBusiness;
    }

    public void setNotificacionesSPBusiness(INotificacionesSPBusiness notificacionesSPBusiness) {
        this.notificacionesSPBusiness = notificacionesSPBusiness;
    }

    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public boolean isMostrarBtnImpago() {
        return mostrarBtnImpago;
    }

    public void setMostrarBtnImpago(boolean mostrarBtnImpago) {
        this.mostrarBtnImpago = mostrarBtnImpago;
    }

    public boolean isMostrarCartaImpago() {
        return mostrarCartaImpago;
    }

    public void setMostrarCartaImpago(boolean mostrarCartaImpago) {
        this.mostrarCartaImpago = mostrarCartaImpago;
    }

    public StreamedContent getCartaImpagoFile() {
        return cartaImpagoFile;
    }

    public void setCartaImpagoFile(StreamedContent cartaImpagoFile) {
        this.cartaImpagoFile = cartaImpagoFile;
    }

    public String getMailImpago() {
        return mailImpago;
    }

    public void setMailImpago(String mailImpago) {
        this.mailImpago = mailImpago;
    }

    public Long[] getTecnicosSelected() {
        return tecnicosSelected;
    }

    public void setTecnicosSelected(Long[] tecnicosSelected) {
        this.tecnicosSelected = tecnicosSelected;
    }

    public boolean isAsigModeSelect() {
        return asigModeSelect;
    }

    public void setAsigModeSelect(boolean asigModeSelect) {
        this.asigModeSelect = asigModeSelect;
    }

}
