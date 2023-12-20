package es.gossan.gosbilling.incidencias.sp.bean;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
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
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.primefaces.util.InputStreamSerializableSupplier;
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
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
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

    private static final long serialVersionUID = 2455564192373735573L;

    private static final Logger logger = Logger.getLogger(ManagerIncidenciasBean.class);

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
    private transient IClienteMailBusiness clienteMailBusiness;

    private Long requestParamId = null;
    private Long requestParamCodSec = null;
    private Long requestParamCodCliente = null;
    private Long requestParamCodAbonado = null;
    private boolean requestParamVolverABuscador = false; // si es true se vuelve al buscador de incidencias.
    private boolean requestParamVolverAHome = false; // si es true se vuelve al buscador de incidencias.

    private List<TiposSPDTO> tipos;
    private List<TrabajosSPDTO> trabajos;
    private List<SelectItem> prioridades;
    private List<SelectItem> estados;
    private List<ResultadoFinalSPDTO> resultados;
    private List<SelectItem> plantillas;
    private List<AbonadoArticuloCCDTO> articulos;
    private List<AbonadosCCDTO> abonados;

    private Date fechaCreacion;
    private Date fechaModificacion;
    private String usuarioCreacion;
    private String usuarioModificacion;
    private IncidenciasPasosSPDTO dtoBD = null; // Almacena el objeto con la información recuperada de la BD para realizar verificaciones posteriores
    private IncidenciasPasosSPDTO dto;
    private DireccionCCDTO direccion;
    private List<AsignacionesSPDTO> asignaciones;
    private AsignacionesSPDTO[] asigSelected;
    private Long[] tecnicosSelected = null;
    private boolean asigModeSelect = true;
    private List<IncidenciasPasosSPDTO> historico;
    private String recomendaciones;
    private BasicAlarmaBean editarAlarmaBean;
    private FacturaBIDTO factura = null;

    private Map<Long, List<AbonadoArticuloCCDTO>> cacheAbonadoArticulo;
    private Map<Long, List<TrabajosSPDTO>> cacheTrabajosPorTipo = null;
    private Map<Long, List<ResultadoFinalSPDTO>> cacheResultadosPorTipo = null;

    private AsignarCita asignarCita;

    private boolean validarAsignaciones;
    private boolean alta = false;
    private boolean recordatorio = false;
    private boolean mostrarAviso = false;
    private boolean validarFecCita = false;

    private boolean integarcionGoogleAPI = false;// GOOGLE_API_SC_KEY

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

    private String accionCorrectivaStyle = "";
    private String comercial = null;

    private boolean mostrarBtnImpago = false;
    private String mailImpago = "";
    private boolean mostrarCartaImpago = false;
    private transient StreamedContent cartaImpagoFile = null;
    private NotificacionesSPDTO notifImpago = null;
    private transient StreamedContent fileDownload;

    @Override
    public void init() {
        try {
            documentosEliminados = new ArrayList<>();

            processRequest();

            initAlta();

            initGsParam();

            if (alta) {
                dto = new IncidenciasPasosSPDTO();
                dto.setIncidencia(new IncidenciasSPDTO());
                dto.getIncidencia().setCliente(new ClienteCCDTO(requestParamCodCliente));
                dto.getIncidencia().setAbonado(new AbonadosCCDTO(requestParamCodAbonado));
            } else {
                dto = new IncidenciasPasosSPDTO(requestParamId);
                dto.setCodSeq(requestParamCodSec);

                dto = incidenciasPasosSPBusiness.findById(dto);

                if (dto == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
                }

                dtoBD = UtilsEnum.instance.clone(dto); // Realizamos una copia del objeto para poder hacer verificaciones posteriormente

                initAtributosEdicion();

                initAsignacionesEdicion();

                initHistoricoEdicion();

                initSubIncidenciasEdicion();

                initFacturaEdicion();

                initDocumentosEdicion();

                initSoloLecturaEdicion();

                initBloquearPlantillaEdicion();
            }

            initUsuarioFechaCreacionModificacion();

            initDto();

            initTrabajos();

            initPrioridades();

            initResultado();

            initAsignaciones();

            initPlantillas();

            initEstados();

            initCliente();

            initAbonados();

            initAbonado(dto.getIncidencia().getAbonado().getId());

            initDireccion();

            initCacheAbonadoArticulos();

            initTipos();

            initAlarma();

            initNotificacionImpago();

            initComercial();

            handleValueChangeRazonIncidencia();

        } catch (RuleException ruleException) {
            dto = null;
            logger.debug(ruleException.getMessage(), ruleException);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ruleException.getMessage()));
        } catch (Exception exception) {
            dto = null;
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
        }
    }

    /**
     * Determina si la pantalla va a trabajar para un alta o una modificación
     * 
     * @throws RuleException
     */
    private void initAlta() throws RuleException {
        if (requestParamId != null) {
            alta = false;
        } else if (requestParamCodCliente != null) {
            alta = true;
        } else {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_NOT_ALLOWED));
        }
    }

    /**
     * Estable si las plantillas estan bloqueadas.
     */
    private void initBloquearPlantillaEdicion() {
        bloquearPlantilla = dto.getIncidencia().getCodPlantilla() != null;
    }

    /**
     * Inicializa abritubos objetos de la incidencia.
     */
    private void initDto() {
        if (dto.getTipo() == null) {
            dto.setTipo(new TiposSPDTO());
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

        if (dto.getIncidencia().getAbonado() == null) {
            dto.getIncidencia().setAbonado(new AbonadosCCDTO());
        }
    }

    /**
     * Inicializa los tipos de trabajo y genera la caché por tipos.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initTrabajos() throws BusinessException, RuleException {
        trabajos = trabajosSPBusiness.find(new TrabajosSPDTO());

        initCacheTrabajosPorTipos(trabajos);
    }

    /**
     * Inicializa las prioridades.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initPrioridades() throws BusinessException, RuleException {
        prioridades = UtilsEnum.instance.parser2SelectItem(prioridadesSPBusiness.findAll(null));
    }

    /**
     * Inicializa los resultado y genera la caché por tipos.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initResultado() throws BusinessException, RuleException {
        resultados = resultadoFinalSPBusiness.find(new ResultadoFinalSPDTO());

        initCacheResultadosPorTipos(resultados);
    }

    /**
     * Inicializa las asignaciones.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initAsignaciones() throws BusinessException, RuleException {
        asignaciones = asignacionesSPBusiness
                .find(new AsignacionesSPDTO().setCodIncidencia(dto.getIncidencia() != null ? dto.getIncidencia().getId() : null));
    }

    /**
     * Inicializa las plantillas.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initPlantillas() throws BusinessException, RuleException {
        plantillas = UtilsEnum.instance.parser2SelectItem(plantillaSPBusiness.findAll(null));
    }

    /**
     * Inicializa los atributos de la incidencia en edición.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initAtributosEdicion() throws BusinessException, RuleException {
        dto.setAtributos(incidenciasAtributosSPBusiness.find(new IncidenciasAtributosSPDTO().setIncidenciaObject(dto.getIncidencia())));
    }

    /**
     * Inicializa la factura asociada a la incidencia en caso de tener alguna asignada.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initFacturaEdicion() throws BusinessException, RuleException {
        if (dto.getIncidencia().getNumFactinterno() != null && dto.getIncidencia().getNumFactinterno() != 0) {
            factura = facturaBIBusiness.findById(new FacturaBIDTO(dto.getIncidencia().getNumFactinterno()));
        }
    }

    /**
     * Inicializa los parámetros configurados en GS PARAM.
     * 
     * @throws BusinessException
     */
    private void initGsParam() throws BusinessException {
        ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOOGLE_API_SC_KEY);
        integarcionGoogleAPI = p != null && !StringUtils.isBlank(p.getValor());

        p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VAL_FEC_CITA);
        validarFecCita = p != null && !StringUtils.isBlank(p.getValor()) && "1".equalsIgnoreCase(p.getValor());

        p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VAL_ASIGNACION_TECNICO);
        validarAsignaciones = p != null && !StringUtils.isBlank(p.getValor());

        p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VAL_OBL_ACCION_CORRECTIVA);
        accionCorrectivaStyle = p != null && !StringUtils.isBlank(p.getValor()) ? "campo-obligatorio" : "";

        p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INC_VER_TECNICO_MODO_SELECT);
        asigModeSelect = p != null && !StringUtils.isBlank(p.getValor()) && "1".equalsIgnoreCase(p.getValor());
    }

    /**
     * Inicializa los documentos asociados a la incidencia en edición.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initDocumentosEdicion() throws BusinessException, RuleException {
        documentos = gestionDocumentalCCBusiness.find(new GestionDocumentalCCDTO().setCodIncidenciaObject(dto.getIncidencia().getId()));
    }

    /**
     * Establece si la incidencia en edición permite ser editada.
     */
    private void initSoloLecturaEdicion() {
        soloLectura = false;

        if (requestParamCodSec != null) {
            soloLectura = true;
        }

        if (!soloLectura) {
            soloLectura = (dto.getEstado().getId() != null && EstadosSPEnum.FINAL.getValue() == dto.getEstado().getId()
                    && !GosPermisosEnum.tienePermiso(GosPermisosEnum.CERRAR_INCIDENCIA));
        }
    }

    /**
     * Inicializa el histórico, fecha de modificación, feccha de creación y usuario de creación de las incidencia en edición.
     * 
     * @throws BusinessException
     */
    private void initHistoricoEdicion() throws BusinessException {
        historico = incidenciasPasosSPBusiness.obtenerHistorico(dto);

    }

    private void initUsuarioFechaCreacionModificacion() {
        if (!alta) {
            fechaModificacion = historico.get(0).getFecIntroduccion();
            fechaCreacion = historico.get(historico.size() - 1).getFecIntroduccion();

            usuarioModificacion = JSFUtils.instance.getUser().getUsername();
            usuarioCreacion = historico.get(historico.size() - 1).getUsuario();
        }

        // En la incidencia establecemos el usuario logado
        dto.setUsuario(JSFUtils.instance.getUser().getUsername());
    }

    /**
     * Inicializa los tipos de incidencia, estableciendo como tipo de incidencia el primero en el caso de no tener ningún tipo asignado.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initTipos() throws BusinessException, RuleException {
        tipos = tiposSPBusiness.findAll(null);

        if (dto.getTipo().getId() == null && tipos != null && !tipos.isEmpty()) {
            dto.getTipo().setId(tipos.get(0).getId());
        }
    }

    /**
     * Inicializa los datos del cliente.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initCliente() throws BusinessException, RuleException {
        dto.getIncidencia().setCliente(clienteCCBusiness.findById(dto.getIncidencia().getCliente()));

        dto.getIncidencia().getCliente()
                .setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(dto.getIncidencia().getCliente().getId())) >= 1);

        CarteraCODTO carteraFilter = new CarteraCODTO();

        carteraFilter.setCodCliente(dto.getIncidencia().getCliente().getId());

        Double deuda = carteraCOBusiness.deudaTotalCliente(carteraFilter);

        if (deuda != null && deuda.doubleValue() > 0) {
            dto.getIncidencia().getCliente().setDeuda(deuda);
        } else {
            if (deuda != null && deuda.doubleValue() < 0) {
                dto.getIncidencia().getCliente().setCantidadAFavor(Math.abs(deuda));
            }
        }
    }

    /**
     * Inicializa los abonados a partir del cliente de la incidencia.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initAbonados() throws BusinessException, RuleException {
        AbonadosCCDTO filtro = new AbonadosCCDTO();

        filtro.setCliente(dto.getIncidencia().getCliente());

        abonados = abonadosCCBusiness.find(filtro);
    }

    /**
     * Inicializa el abonado en el caso de tener alguno asignado.
     * 
     * @param codAbonado
     */
    private void initAbonado(Long codAbonado) {
        if (abonados != null && !abonados.isEmpty() && codAbonado != null) {
            for (AbonadosCCDTO item : abonados) {
                if (item.getId().longValue() == codAbonado) {
                    dto.getIncidencia().setAbonado(item);
                    break;
                }
            }
        } else {
            dto.getIncidencia().setAbonado(new AbonadosCCDTO());
        }
    }

    /**
     * Inicializa la dirección de la incidencia, teniendo en cuenta si tiene o no abonado asignado. <br>
     * La dirección que se muestra es solo a título informátivo, la dirección no se almacena en ningún sitio.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initDireccion() throws BusinessException, RuleException {
        if (dto.getIncidencia().getAbonado().getDireccion() == null) {

            // Obtenemos la dirección de instalación del cliente si no se ha seleccionado ningún abonado

            DireccionClienteCCDTO direccionClienteFilter = new DireccionClienteCCDTO();
            direccionClienteFilter.setCliente(dto.getIncidencia().getCliente());

            List<DireccionClienteCCDTO> listDireccionCliente = direccionClienteCCBusiness.find(direccionClienteFilter);

            if (listDireccionCliente != null && !listDireccionCliente.isEmpty()) {

                for (DireccionClienteCCDTO direccionClienteLoop : listDireccionCliente) {

                    if (direccionClienteLoop.getDireccion() != null && direccionClienteLoop.getDireccion().getTipoDireccion() != null
                            && direccionClienteLoop.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.INSTALACION.getValor())) {

                        direccion = direccionClienteLoop.getDireccion();
                        break;
                    }
                }
            }
        } else {
            direccion = dto.getIncidencia().getAbonado().getDireccion();
        }
    }

    /**
     * Inicializa la caché con los artículos del abonado seleccionado.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initCacheAbonadoArticulos() throws BusinessException, RuleException {
        if (cacheAbonadoArticulo == null) {
            cacheAbonadoArticulo = new HashMap<>();
        }

        if (dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null) {

            if (cacheAbonadoArticulo.containsKey(dto.getIncidencia().getAbonado().getId())) {
                articulos = cacheAbonadoArticulo.get(dto.getIncidencia().getAbonado().getId());
            } else {
                AbonadoArticuloCCDTO abonadoArticuloFilter = new AbonadoArticuloCCDTO();
                abonadoArticuloFilter.setAbonado(dto.getIncidencia().getAbonado());
                articulos = abonadoArticuloCCBusiness.find(abonadoArticuloFilter);
                cacheAbonadoArticulo.put(dto.getIncidencia().getAbonado().getId(), articulos);
            }
        }
    }

    /**
     * Inicializa las asignaciones de la incidencia en edición.
     */
    private void initAsignacionesEdicion() {
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {

            if (asigModeSelect) {
                tecnicosSelected = new Long[dto.getAsignaciones().size()];

                int count = 0;

                for (AsignacionesSPDTO asignacionLoop : dto.getAsignaciones()) {
                    tecnicosSelected[count++] = asignacionLoop.getId();
                }
            } else {
                asigSelected = dto.getAsignaciones().toArray(new AsignacionesSPDTO[0]);
            }
        }
    }

    /**
     * Inicializa las subincidencias de la incidencia en edición.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initSubIncidenciasEdicion() throws BusinessException, RuleException {
        dto.setSubIncidencias(
                incidenciasPasosSPBusiness.find(new IncidenciasPasosSPDTO(dto.getIncidencia().getId()).setFiltroSubIncidencias(Boolean.TRUE)));

        if (dto.getSubIncidencias() != null && !dto.getSubIncidencias().isEmpty()) {

            for (IncidenciasPasosSPDTO incidenciasPasosLoop : dto.getSubIncidencias()) {
                incidenciasPasosLoop.setCheckEstado(incidenciasPasosLoop.getEstado() != null && incidenciasPasosLoop.getEstado().getId() != null
                        && incidenciasPasosLoop.getEstado().getId().longValue() == EstadosSPEnum.FINAL.getValue());
            }
        }
    }

    /**
     * Inicializa el comercial asociado a la incidencia. El nombre del comercial se toma del atributo 8000004.
     * 
     * @throws BusinessException
     */
    private void initComercial() throws BusinessException {
        comercial = null;

        ClienteAtributoCCDTO atributoComercial = null;

        try {
            atributoComercial = clienteAtributoCCBusiness.findById(
                    new ClienteAtributoCCDTO(dto.getIncidencia().getCliente(), new AtributosDTO(Constantes.ATRIBUTO_COMERCIAL_CLIENTE, "")));
        } catch (RuleException e) {
            // Recurso no encontrado
        }

        if (atributoComercial != null && !StringUtils.isBlank(atributoComercial.getValue())
                && new EmailValidator().validarMail(StringUtils.trim(atributoComercial.getValue()))) {
            comercial = StringUtils.trim(atributoComercial.getValue());
        }
    }

    /**
     * Inicializa los atributos disponibles atendiendo al tipo de incidencia si éste está establecida.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initAtributos() throws BusinessException, RuleException {
        List<IncidenciasAtributosMastSPDTO> atributos = null;

        IncidenciasAtributosMastSPDTO filtro = new IncidenciasAtributosMastSPDTO();

        filtro.setBindVisible(true);

        if (dto.getTipo() != null && dto.getTipo().getId() != null)
            filtro.setCodTipoIncidencia(dto.getTipo().getId());

        atributos = incidenciasAtributosMastSPBusiness.find(filtro);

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

    private void initNotificacionImpago() {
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

            mailImpago = dto.getIncidencia().getCliente().getTxtEmail();
        }
    }

    /**
     * Inicializa los estados del aincidencia. Se mostrará el estado FINAL si el usuario tiene el permiso CERRAR_INCIDENCIA.
     * 
     * @throws BusinessException
     * @throws RuleException
     */
    private void initEstados() throws BusinessException, RuleException {
        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.CERRAR_INCIDENCIA)) {
            estados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null), Arrays.asList(EstadosSPEnum.FINAL.getValue()), false);
        } else {
            estados = UtilsEnum.instance.parser2SelectItem(estadosSPBusiness.findAll(null));
        }
    }

    private void initAlarma() {
        editarAlarmaBean = new BasicAlarmaBean();
        editarAlarmaBean.setEditar(false);
        editarAlarmaBean.setEnableVolver(false);
        editarAlarmaBean.setDto(new AlarmasRADTO());
        editarAlarmaBean.getDto().setCliente(dto.getIncidencia().getCliente());
        if (dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null) {
            editarAlarmaBean.getDto().setCodAbonado(dto.getIncidencia().getAbonado().getId());
        }

        editarAlarmaBean.setAbonados(new ArrayList<>());
        if (abonados != null && !abonados.isEmpty()) {
            for (AbonadosCCDTO item : abonados) {
                editarAlarmaBean.getAbonados().add(new SelectItem(item.getId(), item.getTxtTerminal()));
            }
        }

        editarAlarmaBean.setFormasPago(new ArrayList<>());
        editarAlarmaBean.getFormasPago()
                .add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ALARMA_FORMA_PAGO + "1")));
        editarAlarmaBean.getFormasPago()
                .add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ALARMA_FORMA_PAGO + "0")));
    }

    /**
     * Inicializa la caché de trabajos por tipos.
     * 
     * @param trlist
     */
    private void initCacheTrabajosPorTipos(List<TrabajosSPDTO> trlist) {
        if (trlist != null) {
            cacheTrabajosPorTipo = new HashMap<>();
            cacheTrabajosPorTipo.put(TIPOS_NO_FILTRAR, trlist);
            for (TrabajosSPDTO item : trlist) {
                if (item.getTipos() != null) {
                    for (TiposSPDTO itipo : item.getTipos()) {
                        if (!cacheTrabajosPorTipo.containsKey(itipo.getId())) {
                            cacheTrabajosPorTipo.put(itipo.getId(), new ArrayList<>(Arrays.asList(item)));
                        } else {
                            cacheTrabajosPorTipo.get(itipo.getId()).add(item);
                        }
                    }
                }
            }
        }
    }

    /**
     * Inicializa la caché de resultados por tipos.
     * 
     * @param rslist
     */
    private void initCacheResultadosPorTipos(List<ResultadoFinalSPDTO> rslist) {
        if (rslist != null) {
            cacheResultadosPorTipo = new HashMap<>();
            cacheResultadosPorTipo.put(TIPOS_NO_FILTRAR, rslist);
            for (ResultadoFinalSPDTO item : rslist) {
                if (item.getTipos() != null) {
                    for (TiposSPDTO itipo : item.getTipos()) {
                        if (!cacheResultadosPorTipo.containsKey(itipo.getId())) {
                            cacheResultadosPorTipo.put(itipo.getId(), new ArrayList<>(Arrays.asList(item)));
                        } else {
                            cacheResultadosPorTipo.get(itipo.getId()).add(item);
                        }
                    }
                }
            }
        }
    }

    /**
     * Recupera los parámetros de la request.
     */
    private void processRequest() {
        String param = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(param)) {
            requestParamId = Long.parseLong(StringUtils.trim(param));
        }

        param = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (!StringUtils.isBlank(param)) {
            requestParamCodCliente = Long.parseLong(StringUtils.trim(param));
        }

        param = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        if (!StringUtils.isBlank(param)) {
            requestParamCodAbonado = Long.parseLong(StringUtils.trim(param));
        }

        param = JSFUtils.instance.getParameter(AttributeEnum.COD_SEC.name().toLowerCase());
        if (!StringUtils.isBlank(param)) {
            requestParamCodSec = Long.parseLong(StringUtils.trim(param));
        }

        requestParamVolverABuscador = !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.BACK_SEARCH.name().toLowerCase()));

        if (!requestParamVolverABuscador) {
            requestParamVolverAHome = !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.BACK_HOME.name().toLowerCase()));
        }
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
                    dto.setAsignaciones(new ArrayList<>());
                } else {
                    dto.setAsignaciones(Arrays.asList(asigSelected));
                }
            }

            if (!StringUtils.isBlank(accionCorrectivaStyle) && StringUtils.isBlank(dto.getTxtAccion())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_ACCION_CORRECTIVA_OBL));
            }

            if (validarFecCita //
                    && dto.getFecCita() != null
                    && (dtoBD == null || dtoBD.getFecCita() == null || UtilsEnum.instance.compararFechas(dtoBD.getFecCita(), dto.getFecCita()) != 0) //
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

            final List<IncidenciasPasosSPDTO> subincidenciasNotificar = new ArrayList<>();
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
                if (asigComercial != null) {
                    if (dto.getAsignaciones() == null || dto.getAsignaciones().isEmpty())
                        dto.setAsignaciones(new ArrayList<>());
                    else {
                        List<AsignacionesSPDTO> l = new ArrayList<>();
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

                if (requestParamVolverABuscador) {
                    outcome = StaticRed.BUSCAR_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT;
                }
                if (requestParamVolverAHome) {
                    outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
                }
                if (StringUtils.isBlank(outcome)) {
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + dto.getIncidencia().getCliente().getId();
                }

                JSFUtils.instance.addResponseParam(AttributeEnum.ID.name().toLowerCase(), dto.getIncidencia().getId());
            }
        } catch (RuleException ruleException) {
            if (alta) {
                dto.getIncidencia().setId(null);
                dto.setCodSeq(null);
            }
            if (asigComercial != null)
                dto.getAsignaciones().remove(asigComercial);

            logger.debug(ruleException.getMessage(), ruleException);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ruleException.getMessage()));
        } catch (Exception excepcion) {
            if (alta) {
                dto.getIncidencia().setId(null);
                dto.setCodSeq(null);
            }
            if (asigComercial != null)
                dto.getAsignaciones().remove(asigComercial);

            logger.error(excepcion.getMessage(), excepcion);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(excepcion.getMessage())));
        }

        return outcome;
    }

    private void actualizarValoresIntegrarGoogleCalendar() {
        initAbonado(requestParamCodAbonado);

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
                if (dto.getTrabajo().getId().equals(s.getId())) {
                    dto.getTrabajo().setName(s.getName());
                    break;
                }
            }
        }

        if (prioridades != null && !prioridades.isEmpty() && dto.getPrioridad() != null && dto.getPrioridad().getId() != null) {
            for (SelectItem s : prioridades) {
                if (dto.getPrioridad().getId().equals(s.getValue())) {
                    dto.getPrioridad().setName(s.getLabel());
                    break;
                }
            }
        }

        if (estados != null && !estados.isEmpty() && dto.getEstado() != null && dto.getEstado().getId() != null) {
            for (SelectItem s : estados) {
                if (dto.getEstado().getId().equals(s.getValue())) {
                    dto.getEstado().setName(s.getLabel());
                    break;
                }
            }
        }

        if (resultados != null && !resultados.isEmpty() && dto.getResultadoFinal() != null && dto.getResultadoFinal().getId() != null) {
            for (ResultadoFinalSPDTO s : resultados) {
                if (dto.getResultadoFinal().getId().equals(s.getId())) {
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
                        dto.getIncidencia().getAbonado().setDireccion(direccion);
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
                + dto.getIncidencia().getId();
        if (requestParamVolverABuscador) {
            outcome += StaticRed.AND + AttributeEnum.BACK_SEARCH.name().toLowerCase() + "=1";
        }
        return outcome;
    }

    public String volver() {
        String outcome = "";
        if (requestParamVolverABuscador) {
            outcome = StaticRed.BUSCAR_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT;
        }
        if (requestParamVolverAHome) {
            outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
        }
        if (StringUtils.isBlank(outcome)) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + dto.getIncidencia().getCliente().getId();
        }
        return outcome;
    }

    public void handleValueChangeRazonIncidencia() {
        handleValueChangeRazonIncidencia(dto.getTipo().getId());
    }

    private void handleValueChangeRazonIncidencia(Long idTipo) {
        try {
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

            initAtributos();

            if (cacheTrabajosPorTipo.containsKey(idTipo)) {

                trabajos = cacheTrabajosPorTipo.get(idTipo);

                if (dtoBD != null && dtoBD.getTrabajo() != null && dtoBD.getTrabajo().getId() != null) {

                    TrabajosSPDTO encontrado = UtilsEnum.instance.findSecuencial(trabajos, dtoBD.getTrabajo());

                    if (encontrado == null) {
                        List<TrabajosSPDTO> temp = new ArrayList<>(trabajos.size() + 1);
                        temp.addAll(trabajos);
                        temp.add(dtoBD.getTrabajo());
                        trabajos = temp;
                    }
                }
            } else {
                trabajos = cacheTrabajosPorTipo.get(TIPOS_NO_FILTRAR);
            }

            if (cacheResultadosPorTipo.containsKey(idTipo)) {

                resultados = cacheResultadosPorTipo.get(idTipo);

                if (dtoBD != null && dtoBD.getResultadoFinal() != null && dtoBD.getResultadoFinal().getId() != null) {

                    ResultadoFinalSPDTO encontrado = UtilsEnum.instance.findSecuencial(resultados, dtoBD.getResultadoFinal());

                    if (encontrado == null) {
                        List<ResultadoFinalSPDTO> temp = new ArrayList<>(resultados.size() + 1);
                        temp.addAll(resultados);
                        temp.add(dtoBD.getResultadoFinal());
                        resultados = temp;
                    }
                }
            } else {
                resultados = cacheResultadosPorTipo.get(TIPOS_NO_FILTRAR);
            }
        } catch (RuleException ruleException) {
            logger.debug(ruleException.getMessage(), ruleException);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ruleException.getMessage()));
        } catch (Exception exception) {
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
        }
    }

    public void handleValueChangeAbonado(ValueChangeEvent evt) {
        try {
            initAbonado((Long) evt.getNewValue());
            initDireccion();
            initCacheAbonadoArticulos();
        } catch (RuleException ruleException) {
            logger.debug(ruleException.getMessage(), ruleException);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ruleException.getMessage()));
        } catch (Exception exception) {
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
        }
    }

    public void guardarAlarma() {
        try {
            boolean error = false;

            if (editarAlarmaBean.getDto().getCliente() == null || editarAlarmaBean.getDto().getCliente().getId() == null) {
                error = true;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ALARMA_VALIDAR_CLIENTE)));
            }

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
        } catch (Exception exception) {
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
        }
    }

    public String redireccionarAlarma() {
        return null;
    }

    public void abrirRecordatorio() {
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
                    if (item.getId() != null && item.getId().equals(dto.getTrabajo().getId())) {
                        cadena = (StringUtils.isBlank(cadena)) ? item.getName() : cadena + " - " + item.getName();
                        break;
                    }
                }
            }
            editarAlarmaBean.getDto().setTxtSubject(cadena);
        }
    }

    public void abrirCalendarioCitas() {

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
                dto.setFecCita(asignarCita.getDto().getFecCita());
                dto.setHoraCita(sdf.format(asignarCita.getDto().getFecCita()));
            }
        });
    }

    public void asignarAtributos() {
        visibleAtributos = false;
        if (selectedAtrib != null && !selectedAtrib.isEmpty()) {
            if (dto.getAtributos() == null) {
                dto.setAtributos(new ArrayList<>());
            }
            for (IncidenciasAtributosMastSPDTO item : selectedAtrib) {
                dto.getAtributos().add(new IncidenciasAtributosSPDTO().setAtributoObject(item));
            }
        }
    }

    public void abrirAtributos() {
        visibleAtributos = true;
        listAtrib = new ArrayList<>();
        selectedAtrib = new ArrayList<>();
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

    public void handleFileUpload(FileUploadEvent fileUploadEvent) {
        try {
            if (documentos == null) {
                documentos = new ArrayList<>();
            }
            GestionDocumentalCCDTO doc = new GestionDocumentalCCDTO();
            doc.setFecFichero(new Date());
            doc.setName(fileUploadEvent.getFile().getFileName());
            doc.setTipo(fileUploadEvent.getFile().getContentType());
            doc.setBinFichero(fileUploadEvent.getFile().getContent());
            documentos.add(doc);
        } catch (Exception exception) {
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
        }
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
            if (dtoBD != null //
                    && dtoBD.getIncidencia().getCodPlantilla() != null //
                    && dtoBD.getIncidencia().getCodPlantilla().equals(dto.getIncidencia().getCodPlantilla())) {

                dto.setSubIncidencias(dtoBD.getSubIncidencias());
            } else {
                PlantillaSPDTO p = plantillaSPBusiness.findById(new PlantillaSPDTO(dto.getIncidencia().getCodPlantilla()));
                dto.setSubIncidencias(new ArrayList<>());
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
                        i.setAsignaciones(new ArrayList<>());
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

    public void habilitarPlantillas() {
        bloquearPlantilla = false;
    }

    public void abrirAsigSubIncidencias(ActionEvent evt) {
        this.editarAsignacionesSubincidencias = true;
        subIncidenciaSelect = (IncidenciasPasosSPDTO) evt.getComponent().getAttributes().get("ele");
        if (subIncidenciaSelect != null) {
            asignacionesSubIncidencias = subIncidenciaSelect.getAsignaciones();
        }
    }

    public void guardarAsigSubIncidencias() {
        if (subIncidenciaSelect != null) {
            subIncidenciaSelect.setAsignaciones(asignacionesSubIncidencias);
        }
    }

    public void mostrarFormularioImpago() {
        this.mostrarCartaImpago = true;
    }

    public void cerrarFormularioImpago() {
        this.mostrarCartaImpago = false;
    }

    public void imprimirCartaImpago() {
        try {
            NotificacionesSPDTO notif = notificacionesSPBusiness.obtenerNotificacion(notifImpago);
            InputStream is = incidenciasPasosSPBusiness.generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId());
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey()
                    + String.valueOf(notif.getTrabajo().getId()) + obtenerLocale(dto.getIncidencia().getCliente().getId()));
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
        } catch (RuleException exception) {
            logger.debug(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, exception.getMessage()));
        } catch (Exception esception) {
            logger.error(esception.getMessage(), esception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(esception.getMessage())));
        }
    }

    public void envioCartaImpago() {
        try {
            if (!StringUtils.isBlank(mailImpago)) {
                ParamGSDTO param = null;
                DecimalNumberConverter fdc = new DecimalNumberConverter();

                SimpleDateFormat ffecha = new SimpleDateFormat(UtilsEnum.DATE_FORMAT);
                SimpleDateFormat fmesanio = new SimpleDateFormat(UtilsEnum.MYEAR_FORMAT);
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(new Date());
                gc.add(Calendar.DAY_OF_YEAR, 15);
                MailDTO mdto = new MailDTO();

                NotificacionesSPDTO notif = notificacionesSPBusiness.obtenerNotificacion(notifImpago);
                String locale = obtenerLocale(dto.getIncidencia().getCliente().getId());

                Map<String, String> map = new HashMap<>();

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
                co.setCodCliente(dto.getIncidencia().getCliente().getId());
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
            } else {
                // No se indica destinatario
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_IMPAGO_ENV_ERR)));
            }
        } catch (MailBusinessException mailBusinessException) {
            logger.error(mailBusinessException.getMessage(), mailBusinessException);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_SEND_MAIL)));
        } catch (RuleException ruleExcepcion) {
            logger.debug(ruleExcepcion.getMessage(), ruleExcepcion);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ruleExcepcion.getMessage()));
        } catch (Exception exception) {
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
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
                return "_" + StringUtils.trim(list.get(0).getValue());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return "";
    }

    public void handleFileDownload(ActionEvent actionEvent) {
        try {
            StreamDTO stream = gestionDocumentalCCBusiness.getFile((GestionDocumentalCCDTO) actionEvent.getComponent().getAttributes().get("dto"));

            fileDownload = DefaultStreamedContent.builder().name(stream.getName()).contentType(stream.getContentType())
                    .stream(new InputStreamSerializableSupplier(stream.getStream())).build();
        } catch (Exception exception) {
            logger.error(exception.getMessage(), exception);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(exception.getMessage())));
        }
    }

    public boolean renderedEditComponents() {
        if (soloLectura) {
            return false;
        }

        if (alta) {
            return GosPermisosEnum.areAnyGranted(GosPermisosEnum.ALTA_INCIDENCIAS);
        } else {
            if (GosPermisosEnum.areAnyGranted(GosPermisosEnum.EDITAR_INCIDENCIAS)) {
                if (dto.getIncidencia().getCliente().getBloqueado().booleanValue()) {
                    return GosPermisosEnum.areAllGranted(GosPermisosEnum.EDITAR_EN_BLOQUEO);
                } else {
                    return true;
                }
            } else {
                return false;
            }
        }
    }

    public boolean renderedAlertCliente() {
        return dto.getIncidencia().getCliente().getDeuda() != null;
    }

    public boolean renderedAlertAbonado() {
        if (dto.getIncidencia().getAbonado().getId() == null) {
            return false;
        } else {
            if (dto.getIncidencia().getAbonado().getFecInstalacion() == null) {
                return true;
            }

            return dto.getIncidencia().getAbonado().getFecBaja() != null;
        }
    }

    public StreamedContent getFileDownload() {
        return fileDownload;
    }

    public void setFileDownload(StreamedContent fileDownload) {
        this.fileDownload = fileDownload;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    public void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    public List<TiposSPDTO> getTipos() {
        return tipos;
    }

    public void setTipos(List<TiposSPDTO> tipos) {
        this.tipos = tipos;
    }

    public String getRecomendaciones() {
        return recomendaciones;
    }

    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = recomendaciones;
    }

    public List<SelectItem> getPrioridades() {
        return prioridades;
    }

    public void setPrioridades(List<SelectItem> prioridades) {
        this.prioridades = prioridades;
    }

    public List<SelectItem> getEstados() {
        return estados;
    }

    public void setEstados(List<SelectItem> estados) {
        this.estados = estados;
    }

    public IncidenciasPasosSPDTO getDto() {
        return dto;
    }

    public void setDto(IncidenciasPasosSPDTO dto) {
        this.dto = dto;
    }

    public List<IncidenciasPasosSPDTO> getHistorico() {
        return historico;
    }

    public void setHistorico(List<IncidenciasPasosSPDTO> historico) {
        this.historico = historico;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public List<AbonadosCCDTO> getAbonados() {
        return abonados;
    }

    public void setAbonados(List<AbonadosCCDTO> abonados) {
        this.abonados = abonados;
    }

    public List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    public void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    public AsignacionesSPDTO[] getAsigSelected() {
        return asigSelected;
    }

    public void setAsigSelected(AsignacionesSPDTO[] asigSelected) {
        this.asigSelected = asigSelected;
    }

    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public AsignarCita getAsignarCita() {
        return asignarCita;
    }

    public void setAsignarCita(AsignarCita asignarCita) {
        this.asignarCita = asignarCita;
    }

    public void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    public List<AbonadoArticuloCCDTO> getArticulos() {
        return articulos;
    }

    public void setArticulos(List<AbonadoArticuloCCDTO> articulos) {
        this.articulos = articulos;
    }

    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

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

    public boolean isAlta() {
        return alta;
    }

    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    public BasicAlarmaBean getEditarAlarmaBean() {
        return editarAlarmaBean;
    }

    public void setEditarAlarmaBean(BasicAlarmaBean editarAlarmaBean) {
        this.editarAlarmaBean = editarAlarmaBean;
    }

    public boolean isRecordatorio() {
        return recordatorio;
    }

    public void setRecordatorio(boolean recordatorio) {
        this.recordatorio = recordatorio;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public boolean isMostrarAviso() {
        return mostrarAviso;
    }

    public void setMostrarAviso(boolean mostrarAviso) {
        this.mostrarAviso = mostrarAviso;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IGoogleCalendarFacade getGoogleCalendarFacade() {
        return googleCalendarFacade;
    }

    public void setGoogleCalendarFacade(IGoogleCalendarFacade googleCalendarFacade) {
        this.googleCalendarFacade = googleCalendarFacade;
    }

    public final String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public final void setIncidenciasAtributosSPBusiness(IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness) {
        this.incidenciasAtributosSPBusiness = incidenciasAtributosSPBusiness;
    }

    public final List<IncidenciasAtributosMastSPDTO> getFiltersAttrib() {
        return filtersAttrib;
    }

    public final void setFiltersAttrib(List<IncidenciasAtributosMastSPDTO> filtersAttrib) {
        this.filtersAttrib = filtersAttrib;
    }

    public final List<IncidenciasAtributosMastSPDTO> getSelectedAtrib() {
        return selectedAtrib;
    }

    public final void setSelectedAtrib(List<IncidenciasAtributosMastSPDTO> selectedAtrib) {
        this.selectedAtrib = selectedAtrib;
    }

    public final List<IncidenciasAtributosMastSPDTO> getListAtrib() {
        return listAtrib;
    }

    public final void setListAtrib(List<IncidenciasAtributosMastSPDTO> listAtrib) {
        this.listAtrib = listAtrib;
    }

    public final boolean isVisibleAtributos() {
        return visibleAtributos;
    }

    public final void setVisibleAtributos(boolean visibleAtributos) {
        this.visibleAtributos = visibleAtributos;
    }

    public final void setIncidenciasAtributosMastSPBusiness(IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness) {
        this.incidenciasAtributosMastSPBusiness = incidenciasAtributosMastSPBusiness;
    }

    public final boolean isSoloLectura() {
        return soloLectura;
    }

    public final void setSoloLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;
    }

    public final List<GestionDocumentalCCDTO> getDocumentos() {
        return documentos;
    }

    public final void setDocumentos(List<GestionDocumentalCCDTO> documentos) {
        this.documentos = documentos;
    }

    public final void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public final boolean isBloquearPlantilla() {
        return bloquearPlantilla;
    }

    public final void setBloquearPlantilla(boolean bloquearPlantilla) {
        this.bloquearPlantilla = bloquearPlantilla;
    }

    public final void setPlantillaSPBusiness(IPlantillaSPBusiness plantillaSPBusiness) {
        this.plantillaSPBusiness = plantillaSPBusiness;
    }

    public final List<SelectItem> getPlantillas() {
        return plantillas;
    }

    public final void setPlantillas(List<SelectItem> plantillas) {
        this.plantillas = plantillas;
    }

    public final boolean isEditarAsignacionesSubincidencias() {
        return editarAsignacionesSubincidencias;
    }

    public final void setEditarAsignacionesSubincidencias(boolean editarAsignacionesSubincidencias) {
        this.editarAsignacionesSubincidencias = editarAsignacionesSubincidencias;
    }

    public final List<AsignacionesSPDTO> getAsignacionesSubIncidencias() {
        return asignacionesSubIncidencias;
    }

    public final void setAsignacionesSubIncidencias(List<AsignacionesSPDTO> asignacionesSubIncidencias) {
        this.asignacionesSubIncidencias = asignacionesSubIncidencias;
    }

    public String getAccionCorrectivaStyle() {
        return accionCorrectivaStyle;
    }

    public void setAccionCorrectivaStyle(String accionCorrectivaStyle) {
        this.accionCorrectivaStyle = accionCorrectivaStyle;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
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

    public void setNotificacionesSPBusiness(INotificacionesSPBusiness notificacionesSPBusiness) {
        this.notificacionesSPBusiness = notificacionesSPBusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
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

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

}
