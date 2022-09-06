package es.gossan.gosbilling.abonado.cc.bean;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosDescTarifCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IPenalizacionCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAttributoComparator;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixVoipCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosDescTarifCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOAbonadoCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.EstadosPuertosCTOEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOAbonadoCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksCCDTO;
import es.gossan.gosbilling.clientes.cc.bean.ConfirmarAccionBean;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteFacturasCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IComercialMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.cc.bean.ListenerDireccionCC;
import es.gossan.gosbilling.direccion.cc.bean.ListenerDireccionGolix;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionCCBean;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionGolixBean;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.ge.business.ITecnologiaGEBusiness;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.dto.TiposAtributoCCEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.business.ISistemasProvisionPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.SistemasProvisionPRDTO;
import es.gossan.gosbilling.tarificacion.ra.business.IPTarifDTarifServiciosRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PTarifDTarifServiciosRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class EditarAbonadoBean extends BasicBean {

    private static final int NUM_MAX_DESCUENTOS = 20;

    /**
     * Serial uid
     */
    private static final long serialVersionUID = -2655962779421320499L;

    public static final Logger logger = Logger.getLogger(EditarAbonadoBean.class);

    private AbonadosCCDTO dto;
    private ClienteCCDTO cliente;

    // Acceso a negocio y datos.
    private ManagerDireccionCCBean managerDireccionCC;
    private ManagerDireccionGolixBean managerDireccionGolix;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private ICiclosBIBusiness ciclosBIBusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;
    private IAtributosBusiness atributosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private IPTarifDTarifServiciosRABusiness pTarifDTarifServiciosRABusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IComercialMKBusiness comercialMKBusiness;
    private ISistemasProvisionPRBusiness sistemasProvisionPRBusiness;
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;
    private IIVCTOCCBusiness ivCTOCCBusiness;
    private IPenalizacionCCBusiness penalizacionCCBusiness;

    private AsociarServicioArticulo asociarServicioArticulo;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private CMAbonadoBean cmAbonadoBean;
    private IParamGSBusiness paramGSBusiness;
    private ITecnologiaGEBusiness tecnologiaGEBusiness;
    private AsociarTelefono asociarTelefono;

    // Bean para la gestión de Servicios.
    private AbonadoArticuloCCDTO articuloTelefono = null;
    private SelPaqueteServiciosBean selPaqueteServiciosBean;
    private ManagerArticuloAbonado managerArticuloAbonado;

    // combos
    private List<SelectItem> ciclos;
    private List<SelectItem> facturas;
    private List<SelectItem> planTarifarios;
    private List<SelectItem> tecnologias;
    private List<SelectItem> provision;
    private List<SelectItem> comerciales;
    private List<SelectItem> penalizaciones;
    // private List<SelectItem> descuentosTarifarios;

    // Indica si comparte la dirección con el cliente.
    private boolean direccionCliente;

    // gestiona atributos, visibleAtributos es un flag para la ventana de atributos.
    private boolean visibleAtributos;
    private List<AtributosDTO> listAtrib;
    private AtributosDTO[] selectedAtrib;

    // serivicios contratados para el paquete actual.
    private List<AbonadoServicioCCDTO> serviciosPaquetes;
    // serivicios contratados para el paquete actual, en caso de error intantamos restaurar.
    private List<AbonadoServicioCCDTO> serviciosOriginales;
    // Servicios asociados al paquete actual
    private List<PaqueteServicioMKDTO> serviciosAsociados;
    // todos los servicios asociados al abonado.
    private List<AbonadoServicioCCDTO> historicoServicios;
    // muestra le popup historico de servicios.
    private boolean visibleHistorico;

    private AbonadoServicioCCDTO selected;
    private List<AbonadoServicioCCDTO> serviciosBorrados;

    // listado de articulos asociados con el abonado.
    private List<AbonadoArticuloCCDTO> articulosAb;

    private List<PatDescuLlamMKRADTO> descuentos; // listados de descuentos.
    private List<String> descuentosSelect; // listado de descuentos seleccionados por el usuario.

    // controla si es una operación de alta o edición.
    private boolean alta;

    private List<AtributosDTO> filtersAttrib;

    private boolean modoCompatibilidad = false;

    private boolean bloquearFechaInstall;
    private boolean onlyReadPenalizacion = false;

    private boolean comercialObligatorio;
    private Date fecInstalacionOriginal;
    private boolean mostrarAvisoHistorico;
    private boolean mostrarAvisoFecInstalacion;
    private boolean disableTxtTerminal = false;
    private Boolean terminalValido = null;
    private Boolean showAll = Boolean.FALSE;
    private boolean avisoPaquetePlanTarif = false;
    // controla si se muestra o no el botón de histórico.
    private boolean showHistoryBtn = false;
    private String indexSeccion = "0,1,2,3";
    private boolean instalado = false; // indica si el abonado está instalado.

    private boolean indicarUnidades = false;

    private List<AbonadoAtributoCCDTO> atributosHistoricos;

    private List<Long> articulosProvision = null;

    private String go;

    public static final String GO_ALTA_ABONADO = "0";
    public static final String ATENEA = "ATENEA";

    private boolean visibleCTO = false;
    private List<SelectItem> puertosCTO = null;

    private List<AbonadoAtributoCCDTO> zona0 = null;
    private List<AbonadoAtributoCCDTO> zona1 = null;
    private List<AbonadoAtributoCCDTO> zona2 = null;
    private List<AbonadoAtributoCCDTO> zona3 = null;
    private List<AbonadoAtributoCCDTO> zona4 = null;
    private List<AbonadoAtributoCCDTO> zonaDefault = null;

    private boolean mostrarDescuento = false;

    private boolean readOnly = false;

    private List<AbonadosCCDTO> listFather;
    private AbonadosCCDTO father;

    @Override
    public void init() {
        try {
            showHistoryBtn = false;
            disableTxtTerminal = false;
            terminalValido = null;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DESC_TARIF_COMPATIBLE);
            modoCompatibilidad = param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(param.getValor().trim());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABONADO_SERVICIO_MOSTRAR_DESCUENTOS);
            mostrarDescuento = (param != null && !StringUtils.isBlank(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABONADO_COMERCIAL_OBLIGATORIO);
            comercialObligatorio = (param != null && !StringUtils.isBlank(param.getValor()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EDITAR_ABONADO_MOSTRAR_SECCIONES);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                indexSeccion = StringUtils.trim(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_PROVISION_ARTICULOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                String[] ids = param.getValorMultiple();
                articulosProvision = new ArrayList<>();
                for (String val : ids) {
                    try {
                        articulosProvision.add(Long.parseLong(val));
                    } catch (Exception e) {

                    }
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INDICAR_UNIDADES_ABONADO_SERV_OPC);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                indicarUnidades = "1".equals(param.getValor());
            }

            param = null;
            fecInstalacionOriginal = null;

            dto = processRequest();

            if (dto != null && ((alta && dto.getCliente() != null && dto.getCliente().getId() != null) || (!alta && dto.getId() != null))) {
                // if (dto != null && dto.getId() != null || (alta && dto != null && dto.getCliente() != null && dto.getCliente().getId() != null)) {

                dto.setAtributos(new ArrayList<>());
                zona0 = new ArrayList<>();
                zona1 = new ArrayList<>();
                zona2 = new ArrayList<>();
                zona3 = new ArrayList<>();
                zona4 = new ArrayList<>();
                zonaDefault = new ArrayList<>();

                instalado = false;
                descuentosSelect = new ArrayList<String>();
                Map<Long, AbonadoAtributoCCDTO> abonadoAtributos = new HashMap<>();
                if (!alta) {
                    // MODIFICACION
                    dto = abonadosCCBusiness.findById(dto);
                    if (dto.getCodAbonadoPadre() != null) {
                        father = abonadosCCBusiness.getMinimalById(new AbonadosCCDTO(dto.getCodAbonadoPadre()));
                    }
                    Date hoy = new Date();
                    fecInstalacionOriginal = dto.getFecInstalacion();

                    dto.setFechaOperacion(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()).before(UtilsEnum.instance.limpiarFecha(hoy)) ? hoy
                            : dto.getFecDesde());

                    instalado = dto.getFecInstalacion() != null && ((dto.getPaquete() != null && dto.getPaquete().getId() != null)
                            || (dto.getPlanTarifario() != null && !StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())));

                    cliente = clienteCCBusiness.findById(dto.getCliente());

                    for (DireccionClienteCCDTO ele : cliente.getDirecciones()) {
                        if (dto.getDireccion().getId().equals(ele.getDireccion().getId())) {
                            direccionCliente = true;
                            break;
                        }
                    }

                    if (modoCompatibilidad) {
                        if (dto.getDescuentoTarifario() != null && dto.getDescuentoTarifario().getId() != null) {
                            descuentosSelect.add(String.valueOf(dto.getDescuentoTarifario().getId()));
                        }
                    } else {
                        AbonadosCCDTO filtro = new AbonadosCCDTO();
                        filtro.setCodSec(abonadosCCBusiness.consultaSecEnBIAbonado(dto));
                        if (filtro.getCodSec() == null) {
                            filtro.setCodSec(1l);
                        }
                        filtro.setId(dto.getId());
                        dto.setDescuentosTarif(abonadosDescTarifCCBusiness.find(new AbonadosDescTarifCCDTO(filtro, null)));
                        if (dto.getDescuentosTarif() != null && !dto.getDescuentosTarif().isEmpty()) {
                            for (AbonadosDescTarifCCDTO item : dto.getDescuentosTarif()) {
                                descuentosSelect.add(String.valueOf(item.getDescuento().getId()));
                            }
                        }
                    }
                    inicializarAtributos();

                    inicializarArticulos();
                    inicializarServiciosContratados();

                    cmAbonadoBean.init4Abonado(dto);
                    bloquearFechaInstall = dto.getFecInstalacion() != null;

                    // xdefecto no hay histórico
                    dto.setHistorico(false);
                    // debe estar en bi
                    if (dto.getFecBaja() == null && dto.getFecInstalacion() != null && ((dto.getPaquete() != null && dto.getPaquete().getId() != null)
                            || (dto.getPlanTarifario() != null && !StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())))) {
                        showHistoryBtn = true;
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EDITAR_ABONADO_CON_HISTORICO);
                        dto.setHistorico(param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(StringUtils.trim(param.getValor())));
                        param = null;
                    }

                    for (AbonadoAtributoCCDTO ca : toAttrList()) {
                        abonadoAtributos.put(ca.getAtributo().getId(), ca);
                    }

                } else {
                    // ALTA
                    DireccionCCDTO instalacion = null;
                    bloquearFechaInstall = false;
                    cliente = clienteCCBusiness.findById(dto.getCliente());

                    for (DireccionClienteCCDTO ele : cliente.getDirecciones()) {
                        if (ele.getDireccion() != null && ele.getDireccion().getTipoDireccion() != null
                                && ele.getDireccion().getTipoDireccion().getId() != null) {
                            if (TipoDireccionEnum.INSTALACION.getValor() == ele.getDireccion().getTipoDireccion().getId().longValue()) {
                                instalacion = ele.getDireccion();
                                break;
                            }
                            // Queda anulado, si el cliente no tiene dirección de instalación será obligatorio informar una direccción
                            // if (TipoDireccionEnum.FACTURACION.getValor() == ele.getDireccion().getTipoDireccion().getId().longValue()) {
                            // facturacion = ele.getDireccion();
                            // }
                        }
                    }
                    // indicamos que la dirección asociada es la del cliente.
                    direccionCliente = true;
                    if (instalacion == null) {
                        instalacion = new DireccionCCDTO();
                        instalacion.setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor(), null));
                    }
                    dto.setDireccion(instalacion);

                    dto.setArticulos(new ArrayList<AbonadoArticuloCCDTO>());
                    dto.setAtributos(new ArrayList<AbonadoAtributoCCDTO>());
                    dto.setCiclo(new CiclosBIDTO());
                    dto.getCiclo().setId(cliente.getCiclo().getId());
                    dto.setDescuentoTarifario(new PatDescuLlamMKRADTO());
                    dto.setPaquete(new PaquetesMKDTO());
                    dto.setAgrupaciones(new AgrupacionesMKDTO());
                    dto.setPlanTarifario(new PlanTarifRADTO());

                    this.descuentosSelect = new ArrayList<String>();
                    this.descuentos = new ArrayList<PatDescuLlamMKRADTO>();

                    dto.setFechaOperacion(new Date());

                    dto.setHistorico(false);

                    // inicializamos la seleccion de identificador del abonado vía artículos
                    articuloTelefono = null;
                    List<IVArticulosCCDTO> l = ivArticulosCCBusiness.find(new IVArticulosCCDTO().setIdentificadorAbonadoObject(1));
                    if (l != null && !l.isEmpty())
                        articuloTelefono = new AbonadoArticuloCCDTO();
                    l = null;
                }

                if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.ATENEA.getValue()
                        && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_ATENEA)) {
                    FacesContext fContext = FacesContext.getCurrentInstance();
                    ExternalContext extContext = fContext.getExternalContext();
                    try {
                        StringBuilder url = new StringBuilder(StaticRed.EDITAR_ABONADO_ATENEA).append(StaticRed.HTTP_STATIC_REDIRECT)
                                .append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append("=").append(dto.getId());
                        extContext.redirect(extContext.getRequestContextPath() + url.toString());
                    } catch (IOException e) {
                        dto = null;
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
                    }
                } else {
                    if (dto.getTecnologia() == null) {
                        dto.setTecnologia(new TecnologiaGEDTO());
                    }
                    cliente.setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1);

                    if ((!Boolean.TRUE.equals(cliente.getBloqueado()) || GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO))
                            && (dto.getFecBaja() == null || GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_BAJA_ABONADO))) {
                        List<AtributosDTO> visibles = atributosCCBusiness
                                .find(new AtributosDTO().setIndVisibleObject(1).setTipoObject(TiposAtributoCCEnum.ABONADOS.getValue()));
                        if (visibles != null) {
                            for (AtributosDTO a : visibles) {
                                if (!abonadoAtributos.containsKey(a.getId()))
                                    addAtribute(new AbonadoAtributoCCDTO(dto, a));
                            }
                        }
                        visibles = null;
                    }
                    inicializarCombos();

                    // String modoHist = GosSystemEnum.instance.value(GosSystemEnum.MODO_HISTORICO_ABONADO);
                    // dto.setHistorico(!StringUtils.isBlank(modoHist) && Boolean.parseBoolean(modoHist) && dto.getFecBaja() == null);
                    // modoHist = null;

                    visibleAtributos = false;

                    dto.setCliente(cliente);
                    incializaAcciones();
                    this.selPaqueteServiciosBean.inicializaPaquetes(cliente, dto.getPaquete());

                    if (dto.getPenalizacion() == null) {
                        dto.setPenalizacion(new PenalizacionAbonadoCCDTO());
                        dto.getPenalizacion().setPenalizacion(new PenalizacionCCDTO());
                        penalizaciones = UtilsEnum.instance.parser2SelectItem(penalizacionCCBusiness.findAll(null));
                    } else {
                        onlyReadPenalizacion = true;
                    }
                }

            } else {
                dto = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_FAIL_LOAD)));
            }

            visibleCTO = (ivCTOCCBusiness.equiposDisponibles() > 0);

            if (dto != null) {
                dto.setCto(new IVCTOAbonadoCCDTO());
                dto.getCto().setCto(new IVCTOCCDTO());
                if (visibleCTO && !alta) {
                    List<IVCTOAbonadoCCDTO> items = ivCTOAbonadoCCBusiness.find(new IVCTOAbonadoCCDTO().add(dto));
                    if (items != null && !items.isEmpty()) {
                        dto.setCto(items.get(0));
                        dto.getCto().setCto(ivCTOCCBusiness.findById(dto.getCto().getCto()));
                        loadPortCTO(true);
                    }
                }
            }
            if (zona0 != null)
                Collections.sort(zona0, AbonadoAttributoComparator.instance);
            if (zona1 != null)
                Collections.sort(zona1, AbonadoAttributoComparator.instance);
            if (zona2 != null)
                Collections.sort(zona2, AbonadoAttributoComparator.instance);
            if (zona3 != null)
                Collections.sort(zona3, AbonadoAttributoComparator.instance);
            if (zona4 != null)
                Collections.sort(zona4, AbonadoAttributoComparator.instance);
            if (zonaDefault != null)
                Collections.sort(zonaDefault, AbonadoAttributoComparator.instance);

            loadListAbonadosPadres();

            settingReadOnly();
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void loadListAbonadosPadres() throws BusinessException, RuleException {
        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCliente(new ClienteCCDTO(dto.getCliente().getId()));

        List<AbonadosCCDTO> listAbonados = abonadosCCBusiness.find(abonado);

        listFather = new ArrayList<>();

        for (AbonadosCCDTO abonadoLoop : listAbonados) {
            if (!(Objects.equals(abonadoLoop.getId(), dto.getId()) || abonadoLoop.getFecBaja() != null)) {
                listFather.add(abonadoLoop);
            }
        }

        Collections.sort(listFather, new Comparator<AbonadosCCDTO>() {
            @Override
            public int compare(AbonadosCCDTO abonado1, AbonadosCCDTO abonado2) {
                return abonado1.getTxtTerminal().compareToIgnoreCase(abonado2.getTxtTerminal());
            }
        });
    }

    private void addAtribute(AbonadoAtributoCCDTO item) {
        if (item.getAtributo().getIndZona() != null) {
            if (item.getAtributo().getIndZona().intValue() == 0) {
                zona0.add(item);
            } else {
                if (item.getAtributo().getIndZona().intValue() == 1) {
                    zona1.add(item);
                } else {
                    if (item.getAtributo().getIndZona().intValue() == 2) {
                        zona2.add(item);
                    } else {
                        if (item.getAtributo().getIndZona().intValue() == 3) {
                            zona3.add(item);
                        } else {
                            if (item.getAtributo().getIndZona().intValue() == 4) {
                                zona4.add(item);
                            } else {
                                zonaDefault.add(item);
                            }
                        }
                    }
                }
            }
        } else {
            zonaDefault.add(item);
        }
    }

    private void removeAtribute(AbonadoAtributoCCDTO item) {
        if (item.getAtributo().getIndZona() != null) {
            if (item.getAtributo().getIndZona().intValue() == 0) {
                zona0.remove(item);
            } else {
                if (item.getAtributo().getIndZona().intValue() == 1) {
                    zona1.remove(item);
                } else {
                    if (item.getAtributo().getIndZona().intValue() == 2) {
                        zona2.remove(item);
                    } else {
                        if (item.getAtributo().getIndZona().intValue() == 3) {
                            zona3.remove(item);
                        } else {
                            if (item.getAtributo().getIndZona().intValue() == 4) {
                                zona4.remove(item);
                            } else {
                                zonaDefault.remove(item);
                            }
                        }
                    }
                }
            }
        } else {
            zonaDefault.remove(item);
        }
    }

    /**
     * 
     */
    private void incializaAcciones() {
        managerArticuloAbonado.setAbonado(dto);
        managerArticuloAbonado.setCbAction(new CallBackAction() {
            @Override
            public void action() {
                dto.setArticulos(managerArticuloAbonado.getList());
            }
        });

        this.asociarServicioArticulo.setCbaction(new CallBackAction() {
            @Override
            public void action() {
                String articulos = StringUtils.EMPTY;
                AbonadoArticuloCCDTO[] itemSelec = EditarAbonadoBean.this.asociarServicioArticulo.getSelecteds();
                if (selected != null && itemSelec != null && itemSelec.length > 0) {
                    for (AbonadoArticuloCCDTO item : itemSelec) {
                        if (item != null) {
                            articulos += item.getRefArticulo() + AbonadoServicioCCDTO.TOKEN;
                        }
                    }
                    articulos = articulos.substring(0, articulos.length() - AbonadoServicioCCDTO.TOKEN.length());
                    selected.setArticulos(articulos);
                }

            }
        });
    }

    /**
     * @throws BusinessException
     * @throws RuleException
     */
    private void inicializarArticulos() throws BusinessException, RuleException {
        // inicialización popup de articulos
        AbonadoArticuloCCDTO filtro = new AbonadoArticuloCCDTO(dto.getId(), null, null);
        filtro.setArticuloIdentificaAbonado(Boolean.FALSE);
        articulosAb = abonadoArticuloCCBusiness.find(filtro);
        managerArticuloAbonado.setList(new ArrayList<AbonadoArticuloCCDTO>());
        if (articulosAb != null && !articulosAb.isEmpty()) {
            for (AbonadoArticuloCCDTO item : articulosAb) {
                item.setErasable(item.getFecDesinst() != null);
                item.setDeshabilitado(item.getFecDesinst() != null);
                item.setAbonado(dto);
                if (item.getArticulo() == null || (item.getArticulo().getNumAtributos() != null && item.getArticulo().getNumAtributos() == 0)) {
                    item.setEnstock(item.getCodAlmacen() != null);
                }
                managerArticuloAbonado.getList().add(item);
            }
        }
        dto.setArticulos(articulosAb);

        // comprobar articulo telefono
        filtro.setArticuloIdentificaAbonado(Boolean.TRUE);
        List<AbonadoArticuloCCDTO> aux = abonadoArticuloCCBusiness.find(filtro);
        filtro = null;
        if (aux != null && !aux.isEmpty()) {
            for (AbonadoArticuloCCDTO item : aux) {
                if (item.getFecDesinst() == null) {
                    articuloTelefono = item;
                    IVStocksAtributosCCDTO filtroStock = new IVStocksAtributosCCDTO();
                    filtroStock.setTxtAtributo(item.getRefArticulo());
                    filtroStock.setCodAtributo(1l);
                    filtroStock.setCodAbonado(dto.getId());
                    List<IVStocksAtributosCCDTO> stlist = ivStocksAtributosCCBusiness.find(filtroStock);
                    if (stlist != null && !stlist.isEmpty()) {
                        item.setEquipo(stlist.get(0));
                    }
                    disableTxtTerminal = true;
                    break;
                }
            }
        } else {
            disableTxtTerminal = false;
            List<IVArticulosCCDTO> laux = ivArticulosCCBusiness.find(new IVArticulosCCDTO().setIdentificadorAbonadoObject(1));
            if (laux != null && !laux.isEmpty())
                articuloTelefono = new AbonadoArticuloCCDTO();
            else
                articuloTelefono = null;
        }
        aux = null;

    }

    /**
     * @throws BusinessException
     * @throws RuleException
     */
    private void inicializarAtributos() throws BusinessException, RuleException {
        AbonadoAtributoCCDTO filtro = new AbonadoAtributoCCDTO();
        filtro.setAbonado(dto);
        List<AbonadoAtributoCCDTO> aalist = abonadoAtributoCCBusiness.obtenerAtributosAbonado(filtro);
        for (AbonadoAtributoCCDTO item : aalist) {
            addAtribute(item);
        }

        if (dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            PaqueteServicioMKDTO filtroServ = new PaqueteServicioMKDTO();
            List<PaqueteServicioMKDTO> listado = null;

            filtroServ.setPaquete(dto.getPaquete());
            // filtroServ.setServicio(new ServiciosMKDTO());
            // filtroServ.getServicio().setIndActivo(1);

            serviciosAsociados = paqueteServicioMKBusiness.find(filtroServ);
            if (serviciosAsociados == null)
                serviciosAsociados = new ArrayList<>();

        }

    }

    private void inicializarServiciosContratados() throws RuleException, BusinessException {
        List<AbonadoServicioCCDTO> elist = null;
        AbonadoServicioCCDTO filtro = null;

        serviciosPaquetes = new ArrayList<AbonadoServicioCCDTO>();
        historicoServicios = new ArrayList<AbonadoServicioCCDTO>();
        visibleHistorico = false;

        if (dto.getPaquete() != null && dto.getPaquete().getId() != null) {
            filtro = new AbonadoServicioCCDTO();
            filtro.setAbonado(dto);
            elist = abonadoServicioCCBusiness.obtenerTodosPorAbonado(filtro);
            filtro = null;

            if (elist != null && !elist.isEmpty()) {
                // recorremos todos los servicios si no esta vigente va al histórico o bien si no está en el paquete contratado.

                Comparator<PaqueteServicioMKDTO> filtroBusqueda = new Comparator<PaqueteServicioMKDTO>() {
                    @Override
                    public int compare(PaqueteServicioMKDTO ele, PaqueteServicioMKDTO ebuscado) {
                        if (ele.getServicio().getId().equals(ebuscado.getServicio().getId()) && ele.getIndOpcional() != null
                                && ele.getIndOpcional().intValue() == 1)
                            return 0;
                        return -1;
                    }
                };
                for (AbonadoServicioCCDTO item : elist) {
                    // comprobamos que esté asociado al paquete actual, si no al histórico
                    if (UtilsEnum.instance.contains(serviciosAsociados, new PaqueteServicioMKDTO(item.getServicio()), filtroBusqueda)) {
                        if (UtilsEnum.instance.entre(item.getFecDesde(), item.getFecHasta(), new Date())
                                || UtilsEnum.instance.compararFechas(item.getFecDesde(), new Date()) >= 0) {
                            serviciosPaquetes.add(item);
                        } else {
                            historicoServicios.add(item);
                        }
                    } else {
                        historicoServicios.add(item);
                    }
                }

                dto.setServicios(new ArrayList<AbonadoServicioCCDTO>());
                dto.getServicios().addAll(serviciosPaquetes);

                serviciosOriginales = new ArrayList<AbonadoServicioCCDTO>();
                if (serviciosPaquetes != null && !serviciosPaquetes.isEmpty()) {
                    Map<Long, AbonadoServicioCCDTO> serviciosMaxCodSec = new HashMap<Long, AbonadoServicioCCDTO>();
                    AbonadoServicioCCDTO tmp = null;
                    for (AbonadoServicioCCDTO ele : serviciosPaquetes) {
                        if (serviciosMaxCodSec.containsKey(ele.getServicio().getId())) {
                            tmp = serviciosMaxCodSec.get(ele.getServicio().getId());
                            if (tmp.getId().longValue() < ele.getId().longValue()) {
                                serviciosMaxCodSec.put(ele.getServicio().getId(), ele);
                            }
                        } else {
                            serviciosMaxCodSec.put(ele.getServicio().getId(), ele);
                        }
                    }
                    for (AbonadoServicioCCDTO item : serviciosMaxCodSec.values()) {
                        serviciosOriginales.add(item);
                        if (item.getNumCiclosFact() != null && item.getNumCiclosFact().longValue() > 0) {
                            item.setNumCiclosAplicarDesc(abonadoServicioCCBusiness.obtenerCiclosPendientes(item));
                        }
                    }
                    // serviciosOriginales.addAll(serviciosMaxCodSec.values());
                }
            }
        }
    }

    private void settingReadOnly() {
        readOnly = !isEditable();
    }

    private boolean isEditable() {
        if (!alta) {
            return (GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO)
                    || dto.getFecInstalacion() == null && GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_SIN_INSTALAR))

                    && (dto.getFecBaja() == null || GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_BAJA_ABONADO))

                    && (cliente.getBloqueado() == null || Boolean.FALSE.equals(cliente.getBloqueado())
                            || GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO))
                    && (dto.getLockStatus() == null || dto.getLockStatus().intValue() != AbonadoLockStatus.MIGRATING.value());
        }

        return true;
    }

    public void eliminarCTO() {
        dto.setCto(new IVCTOAbonadoCCDTO());
    }

    public List<String> handleCTO(String query) {
        List<String> result = new ArrayList<>();
        try {
            List<IVCTOCCDTO> l = ivCTOCCBusiness.findAvailable(new IVCTOCCDTO().setTxtReferenciaObj("%" + query + "%"));
            if (l != null && !l.isEmpty()) {
                for (IVCTOCCDTO i : l)
                    result.add(i.getTxtReferencia());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
        return result;
    }

    public void loadPortCTO() {
        loadPortCTO(false);
    }

    public void loadPortCTO(boolean init) {
        puertosCTO = new ArrayList<>();
        try {
            DecimalFormat df = new DecimalFormat("000");
            if (init) {
                if (dto.getCto().getPuerto() != null) {
                    puertosCTO.add(new SelectItem(dto.getCto().getPuerto(),
                            "P" + df.format(dto.getCto().getPuerto()) + " - "
                                    + UtilsMessagesEnum.instance.getMessage(
                                            "es.gossan.gossbilling.cto.listado.puertos.list.estado_" + dto.getCto().getEstado().intValue()),
                            dto.getCto().getDescription()));
                }
            }
            dto.getCto().setPuerto(null);
            if (!StringUtils.isBlank(dto.getCto().getCto().getTxtReferencia())) {
                List<IVCTOCCDTO> l = ivCTOCCBusiness.find(new IVCTOCCDTO(dto.getCto().getCto().getTxtReferencia()));
                if (l != null && l.size() == 1) {
                    List<IVCTOAbonadoCCDTO> lpuertos = ivCTOAbonadoCCBusiness.find(new IVCTOAbonadoCCDTO().add(l.get(0)));
                    if (lpuertos != null && !lpuertos.isEmpty()) {
                        for (IVCTOAbonadoCCDTO p : lpuertos) {
                            if (EstadosPuertosCTOEnum.esLibre(p.getEstado().intValue())) {
                                puertosCTO.add(new SelectItem(p.getPuerto(),
                                        "P" + df.format(p.getPuerto()) + " - "
                                                + UtilsMessagesEnum.instance.getMessage(
                                                        "es.gossan.gossbilling.cto.listado.puertos.list.estado_" + p.getEstado().intValue()),
                                        p.getDescription()));
                                if (!init && dto.getCto().getPuerto() == null) {
                                    dto.getCto().setPuerto(p.getPuerto());
                                    dto.getCto().setDescription(p.getDescription());
                                }
                            }
                        }
                    }
                }
            }
        } catch (BusinessException | RuleException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void onSelectedCTOPort() {
        if (dto.getCto().getPuerto() != null) {
            for (SelectItem s : puertosCTO) {
                if (dto.getCto().getPuerto().intValue() == ((Integer) s.getValue()).intValue()) {
                    dto.getCto().setDescription(s.getDescription());
                    break;
                }
            }
        }
    }

    public void handleTecnologia() {
        if (dto.getTecnologia() != null) {
            try {

                if (dto.getAtributos() == null)
                    dto.setAtributos(new ArrayList<>());
                else {
                    List<AbonadoAtributoCCDTO> toDel = new ArrayList<>();
                    for (AbonadoAtributoCCDTO ab : zona0)
                        if (ab.getAtributo().getTecnologia() != null
                                && ab.getAtributo().getTecnologia().longValue() != dto.getTecnologia().getId().longValue())
                            toDel.add(ab);
                    for (AbonadoAtributoCCDTO ab : zona1)
                        if (ab.getAtributo().getTecnologia() != null
                                && ab.getAtributo().getTecnologia().longValue() != dto.getTecnologia().getId().longValue())
                            toDel.add(ab);
                    for (AbonadoAtributoCCDTO ab : zona2)
                        if (ab.getAtributo().getTecnologia() != null
                                && ab.getAtributo().getTecnologia().longValue() != dto.getTecnologia().getId().longValue())
                            toDel.add(ab);
                    for (AbonadoAtributoCCDTO ab : zona3)
                        if (ab.getAtributo().getTecnologia() != null
                                && ab.getAtributo().getTecnologia().longValue() != dto.getTecnologia().getId().longValue())
                            toDel.add(ab);
                    for (AbonadoAtributoCCDTO ab : zona4)
                        if (ab.getAtributo().getTecnologia() != null
                                && ab.getAtributo().getTecnologia().longValue() != dto.getTecnologia().getId().longValue())
                            toDel.add(ab);
                    for (AbonadoAtributoCCDTO ab : zonaDefault)
                        if (ab.getAtributo().getTecnologia() != null
                                && ab.getAtributo().getTecnologia().longValue() != dto.getTecnologia().getId().longValue())
                            toDel.add(ab);

                    if (!toDel.isEmpty())
                        for (AbonadoAtributoCCDTO ele : toDel)
                            removeAtribute(ele);

                }

                List<AtributosDTO> atribTec = atributosCCBusiness.find(new AtributosDTO().setTecnologiaObject(dto.getTecnologia().getId()));
                if (atribTec != null && !atribTec.isEmpty()) {
                    Set<Long> hash = new HashSet<>();

                    for (AbonadoAtributoCCDTO ab : dto.getAtributos())
                        hash.add(ab.getAtributo().getId());

                    for (AtributosDTO a : atribTec)
                        if (!hash.contains(a.getId())) {
                            a.setTecnologia(dto.getTecnologia().getId());
                            a.setBindObligatorio(true);
                            addAtribute(new AbonadoAtributoCCDTO(dto, a));
                        }

                }
            } catch (BusinessException e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                dto = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private void inicializarCombos() throws BusinessException, RuleException {
        ciclos = UtilsEnum.instance.parser2SelectItem(ciclosBIBusiness.findAll(null));
        descuentos = new ArrayList<>();
        planTarifarios = new ArrayList<>();

        List<PlanTarifRADTO> list = planTarifRABusiness.findAll(null);
        if (list != null && !list.isEmpty()) {
            for (PlanTarifRADTO item : list) {
                if (item.getIndVisible() != null && item.getIndVisible().intValue() == Constantes.ACTIVE
                        || (dto.getPlanTarifario() != null && item.getCodPlantarif().equals(dto.getPlanTarifario().getCodPlantarif()))) {
                    planTarifarios.add(new SelectItem(item.getCodPlantarif(), item.getName()));
                }
            }

            if (!StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())) {
                PatDescuLlamMKRADTO filtro = new PatDescuLlamMKRADTO();
                if (dto.getPlanTarifario() != null && dto.getPlanTarifario().getCodPlantarif() != null) {
                    filtro.setPlanTarifario(dto.getPlanTarifario());
                } else {
                    filtro.setPlanTarifario(list.get(0));
                }

                List<PatDescuLlamMKRADTO> todosDescuentos = patDescuLlamMKRABusiness.find(filtro);

                descuentos = new ArrayList<>();
                for (PatDescuLlamMKRADTO item : todosDescuentos) {
                    if (Boolean.TRUE.equals(item.getbVisible()) || descuentosSelect.contains(item.getId().toString())) {
                        descuentos.add(item);
                    }
                }
            }
        }

        facturas = new ArrayList<>();
        List<Integer> listFacturasContador = new ArrayList<>();
        ClienteFacturasCCDTO filtroFc = new ClienteFacturasCCDTO();
        filtroFc.setCliente(cliente);
        List<ClienteFacturasCCDTO> listFact = clienteFacturasCCBusiness.find(filtroFc);
        if (listFact != null && !listFact.isEmpty()) {
            for (ClienteFacturasCCDTO item : listFact) {
                listFacturasContador.add(item.getContador());
                facturas.add(new SelectItem(item.getContador(), item.getName()));
            }
        }
        /*
         * En Avatel hay clientes que son hijos de otros y los abonados de los hijos tienen asignado una ctaFactura del cliente padre, por tanto para
         * que no se pierda el valor al editar los abonados de los hijos se añade al listado de ctaFacturables el valor asignado al abonado si dicho
         * valor no existe en las ctaFacturables disponibles
         */
        if (dto.getIndCtafacturable() > 1 && !listFacturasContador.contains(dto.getIndCtafacturable()))
            facturas.add(new SelectItem(dto.getIndCtafacturable(), dto.getIndCtafacturable().toString()));

        tecnologias = UtilsEnum.instance.parser2SelectItem(tecnologiaGEBusiness.findAll(null));

        provision = loadSistemasProvision();

        comerciales = UtilsEnum.instance.parser2SelectItem(comercialMKBusiness.findAll(null));
    }

    private List<SelectItem> loadSistemasProvision() throws RuleException, BusinessException {
        List<SelectItem> selectedProvisions = new ArrayList<>();

        List<SistemasProvisionPRDTO> sistemasProvision = sistemasProvisionPRBusiness.find(new SistemasProvisionPRDTO());

        if (sistemasProvision != null) {
            for (SistemasProvisionPRDTO item : sistemasProvision) {
                if (item.getIndVisibleAbonado() != null && item.getIndVisibleAbonado().intValue() > 0
                        || dto.getCodProvision() != null && dto.getCodProvision().equals(item.getId().intValue())) {

                    if (item.getName() != null && item.getName().equals(ATENEA)
                            && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ABONADO_ATENEA)) {
                        continue;
                    }

                    selectedProvisions.add(new SelectItem(item.getId(), item.getName()));

                }
            }
        }

        return selectedProvisions;
    }

    /**
     * 
     */
    private AbonadosCCDTO processRequest() {
        AbonadosCCDTO abo = null;

        if (!StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.ALTA.name().toLowerCase()))) {
            this.alta = true;
            abo = new AbonadosCCDTO();
            String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            if (!StringUtils.isBlank(codCliente)) {
                try {
                    abo.setCliente(new ClienteCCDTO());
                    abo.getCliente().setId(Long.parseLong(codCliente));
                } catch (Exception ex) {
                    logger.warn(ex);
                    abo.setCliente(null);
                }
            } else {
                abo.setCliente(null);
            }
        } else {
            this.alta = false;
            String sId = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
            try {
                abo = new AbonadosCCDTO();
                abo.setId(Long.parseLong(sId));
            } catch (Exception ex) {
                logger.warn(ex);
                abo = null;
            }
        }

        this.go = JSFUtils.instance.getParameter(AttributeEnum.GO.name().toLowerCase());

        return abo;
    }

    public void handlePlanTarif() {
        try {
            if (!StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif())) {
                PatDescuLlamMKRADTO filtro = new PatDescuLlamMKRADTO();
                filtro.setPlanTarifario(dto.getPlanTarifario());
                filtro.setbVisible(true);
                descuentos = patDescuLlamMKRABusiness.find(filtro);
            } else {
                descuentos = new ArrayList<PatDescuLlamMKRADTO>();
            }
            descuentosSelect = new ArrayList<String>();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void editarDireccion(ActionEvent event) {
        if (dto.getCodProvision() != null && dto.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
            managerDireccionGolix.inicializarDireccion(direccionCliente ? UtilsEnum.instance.clone(dto.getDireccion()) : dto.getDireccion(),
                    dto.getAbonadoGolix().getIdHogar(), new ListenerDireccionGolix() {

                        @Override
                        public void guardarDireccion(DireccionCCDTO dir, String idHogar) {
                            if (direccionCliente) {
                                dir.setId(null);
                                dto.setDireccion(dir);
                            }

                            dto.getAbonadoGolix().setIdHogar(idHogar);
                        }

                        @Override
                        public long getIDBean() {
                            return EditarAbonadoBean.serialVersionUID;
                        }
                    });
            managerDireccionGolix.mostrar();
        } else {
            managerDireccionCC.inicializarDireccion(direccionCliente ? UtilsEnum.instance.clone(dto.getDireccion()) : dto.getDireccion(),
                    new ListenerDireccionCC() {

                        @Override
                        public void guardarDireccion(DireccionCCDTO dir) {

                            DireccionCCConverter conv = new DireccionCCConverter();

                            if (direccionCliente && (!StringUtils.equalsIgnoreCase(conv.getAsString(FacesContext.getCurrentInstance(), null, dir),
                                    conv.getAsString(FacesContext.getCurrentInstance(), null, dto.getDireccion()))
                                    || !StringUtils.equalsIgnoreCase(dto.getDireccion().getTxtCoordenadasX(), dir.getTxtCoordenadasX())
                                    || !StringUtils.equalsIgnoreCase(dto.getDireccion().getTxtCoordenadasY(), dir.getTxtCoordenadasY()))) {
                                direccionCliente = false;
                                dir.setId(null);
                                dto.setDireccion(dir);
                            }
                        }

                        @Override
                        public long getIDBean() {
                            return EditarAbonadoBean.serialVersionUID;
                        }
                    });
            managerDireccionCC.mostrar(false);
            managerDireccionCC.setBloqueo(true);
        }
    }

    public void abrirAtributos(ActionEvent evt) {
        try {
            AtributosDTO filtro = new AtributosDTO();
            filtro.setTipo(TiposAtributoCCEnum.ABONADOS.getValue());
            filtro.setExcluir(new ArrayList<>());
            if (this.dto.getAtributos() != null) {
                for (AbonadoAtributoCCDTO at : this.dto.getAtributos()) {
                    filtro.getExcluir().add(at.getAtributo().getId());
                }
            }

            listAtrib = atributosCCBusiness.find(filtro);
            visibleAtributos = true;
            selectedAtrib = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void asignarAtributos(ActionEvent evt) {
        AbonadoAtributoCCDTO abonadoAtributo = null;

        if (selectedAtrib != null) {
            for (AtributosDTO item : selectedAtrib) {
                if (alta || !alta && !buscaYModificaAtributoEliminado(item)) {
                    if (!exists(item)) {
                        abonadoAtributo = new AbonadoAtributoCCDTO();
                        abonadoAtributo.setAbonado(dto);
                        abonadoAtributo.setAtributo(item);
                        addAtribute(abonadoAtributo);
                    }
                }
            }

            Collections.sort(zona0, AbonadoAttributoComparator.instance);
            Collections.sort(zona1, AbonadoAttributoComparator.instance);
            Collections.sort(zona2, AbonadoAttributoComparator.instance);
            Collections.sort(zona3, AbonadoAttributoComparator.instance);
            Collections.sort(zona4, AbonadoAttributoComparator.instance);
            Collections.sort(zonaDefault, AbonadoAttributoComparator.instance);
        }
        visibleAtributos = false;
    }

    /*
     * devuelve true si el atributo ya existe, actualiza el dto pasando el atributo al listado de no eliminados devuelve false si el atributo no exite
     * en el listado de eliminados.
     */
    private boolean buscaYModificaAtributoEliminado(AtributosDTO ele) {
        AbonadoAtributoCCDTO encontrado = null;
        if (dto.getAtributosEliminar() == null || dto.getAtributosEliminar().isEmpty())
            return false;

        for (AbonadoAtributoCCDTO c : dto.getAtributosEliminar()) {
            if (c.getAtributo().getId().equals(ele.getId())) {
                encontrado = c;
                break;
            }
        }

        if (encontrado != null) {
            dto.getAtributosEliminar().remove(encontrado);
            addAtribute(encontrado);
        }

        return encontrado != null;
    }

    private boolean exists(AtributosDTO ele) {
        boolean result = false;

        if (zona0 != null && !zona0.isEmpty()) {
            for (AbonadoAtributoCCDTO item : zona0) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona1 != null && !zona1.isEmpty()) {
            for (AbonadoAtributoCCDTO item : zona1) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona2 != null && !zona2.isEmpty()) {
            for (AbonadoAtributoCCDTO item : zona2) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona3 != null && !zona3.isEmpty()) {
            for (AbonadoAtributoCCDTO item : zona3) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona4 != null && !zona4.isEmpty()) {
            for (AbonadoAtributoCCDTO item : zona4) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zonaDefault != null && !zonaDefault.isEmpty()) {
            for (AbonadoAtributoCCDTO item : zonaDefault) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }
        return result;
    }

    public void editarServiciosSeleccionados(ActionEvent aevent) {
        List<AbonadoServicioCCDTO> serviciosContratados = new ArrayList<AbonadoServicioCCDTO>();
        if (this.serviciosPaquetes != null) {
            serviciosContratados.addAll(this.serviciosPaquetes);
        }

        // if (this.serviciosVigentes != null && !this.serviciosVigentes.isEmpty()) {
        // serviciosContratados.addAll(this.serviciosVigentes);
        // }

        this.selPaqueteServiciosBean.inicilizar(dto.getFechaOperacion(), dto.getPaquete(), dto.getAgrupaciones(), serviciosContratados,
                historicoServicios, dto.isHistorico(), new CallBackAction() {
                    @Override
                    public void action() {
                        obtenerServiciosEditados();
                    }
                });

    }

    private void obtenerServiciosEditados() {
        List<PTarifDTarifServiciosRADTO> listPTarifDTarifServiciosRADTO;
        PTarifDTarifServiciosRADTO pTarifDTarifServiciosRADTO;

        dto.setPaquete(this.selPaqueteServiciosBean.getPkSelect());
        dto.setAgrupaciones(this.selPaqueteServiciosBean.getDescSelect());
        // dto.setServicios(this.selPaqueteServiciosBean.getServiciosAsignados());
        serviciosPaquetes = this.selPaqueteServiciosBean.getServiciosAsignados();

        try {
            if (alta) {
                dto.setPlanTarifario(new PlanTarifRADTO());
                handlePlanTarif();

                if (dto.getPaquete() != null && dto.getPaquete().getId() != null) {

                    pTarifDTarifServiciosRADTO = new PTarifDTarifServiciosRADTO();
                    pTarifDTarifServiciosRADTO.setPaqueteMKDTO(dto.getPaquete());
                    pTarifDTarifServiciosRADTO.setServicioMKDTOFilterNull(true);
                    listPTarifDTarifServiciosRADTO = pTarifDTarifServiciosRABusiness.find(pTarifDTarifServiciosRADTO);

                    if (!serviciosPaquetes.isEmpty()) {
                        for (AbonadoServicioCCDTO abonadoServicioCCDTO : serviciosPaquetes) {
                            pTarifDTarifServiciosRADTO = new PTarifDTarifServiciosRADTO();
                            pTarifDTarifServiciosRADTO.setPaqueteMKDTO(dto.getPaquete());
                            pTarifDTarifServiciosRADTO.setServicioMKDTO(abonadoServicioCCDTO.getServicio());
                            listPTarifDTarifServiciosRADTO.addAll(pTarifDTarifServiciosRABusiness.find(pTarifDTarifServiciosRADTO));
                        }
                    }

                    if (!listPTarifDTarifServiciosRADTO.isEmpty()) {
                        /*
                         * Un paquete sólo puede tener asociado un plan tarifario, por tanto me es válido el primero
                         */
                        dto.setPlanTarifario(listPTarifDTarifServiciosRADTO.get(0).getPlanTarifarioRADTO());
                        handlePlanTarif();

                        for (PTarifDTarifServiciosRADTO loopPTarifDTarifServiciosRADTO : listPTarifDTarifServiciosRADTO) {
                            if (loopPTarifDTarifServiciosRADTO.getPatronDescuentoMKRADTO() != null) {
                                descuentosSelect.add(loopPTarifDTarifServiciosRADTO.getPatronDescuentoMKRADTO().getId().toString());
                            }
                        }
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

    public String redireccionEditarCliente() {
        String view = null;
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
        return view;
    }

    public void deleteItem(ActionEvent ev) {
        if (selected != null) {
            if (serviciosBorrados == null) {
                serviciosBorrados = new ArrayList<AbonadoServicioCCDTO>();
            }

            if (selected.getId() != null) {
                selected.setAbonado(dto);
                selected.setFecBaja(new Date());
                serviciosBorrados.add(selected);
            }
            serviciosPaquetes.remove(selected);
        }
    }

    public void deleteHistorico(ActionEvent e) {
        if (selected != null) {
            if (serviciosBorrados == null) {
                serviciosBorrados = new ArrayList<AbonadoServicioCCDTO>();
            }

            if (selected.getId() != null) {
                selected.setAbonado(dto);
                selected.setFecBaja(new Date());
                serviciosBorrados.add(selected);
            }

            // lo borramos de pantalla
            if (historicoServicios != null && !historicoServicios.isEmpty()) {
                historicoServicios.remove(selected);
            }
        }
    }

    public void preparaEliminarHisto(ActionEvent ev) {
        selected = (AbonadoServicioCCDTO) ev.getComponent().getAttributes().get("ele");
    }

    public String guardar() {
        String outcome = null;
        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
        Long token = null;
        try {
            token = abonadosCCBusiness.obtenerCodPassToken(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            token = -1l;
        }
        if (token == dto.getCodPassToken() || (token != null && token.equals(dto.getCodPassToken()))) {

            if (StringUtils.isBlank(dto.getTxtTerminal())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_TERMINAL)));
            } else {
                boolean existeTerminal = false;
                try {// lo separamos del tratamiento de guardar, no queremos que influya
                    existeTerminal = abonadosCCBusiness.existeTxtTerminal(dto);
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    logger.error(UtilsEnum.instance.toStringObject(dto));
                    existeTerminal = true;
                }
                if (existeTerminal) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_TXT_TERMINAL)));
                } else {
                    if (dto.getDireccion() == null || !dto.getDireccion().isValida()) {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_DIRECCION_INSTALACION)));
                    } else {
                        boolean valid = true;

                        if (alta || (!alta && fecInstalacionOriginal == null)) {

                            ParamGSDTO paramLimitador = null;

                            try {

                                paramLimitador = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LIMITADOR_DIAS_ALTA_ABONADO);

                                if (paramLimitador != null && !StringUtils.isBlank(paramLimitador.getValor())) {

                                    Date fechaLimite = obtenerFechaLimite(Integer.parseInt(paramLimitador.getValor()));

                                    if (dto.getFecInstalacion() != null && dto.getFecInstalacion().before(fechaLimite)) {

                                        valid = false;
                                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                                        FacesContext.getCurrentInstance().addMessage(null,
                                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                        UtilsMessagesEnum.instance.getMessage(
                                                                FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_LIMITADOR_DIAS,
                                                                sdf.format(dto.getFecInstalacion()))));

                                    }

                                }

                            } catch (BusinessException e) {
                                logger.error(e.getMessage(), e);
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getError(e.getMessage())));
                            }

                        }

                        if (!alta && showHistoryBtn) {

                            Date fechaVerificar = dto.isHistorico() ? dto.getFechaOperacion() : dto.getFecDesde();

                            ParamGSDTO paramLimitador = null;

                            try {

                                paramLimitador = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LIMITADOR_DIAS_ALTA_ABONADO);

                                if (paramLimitador != null && !StringUtils.isBlank(paramLimitador.getValor())) {

                                    Date fechaLimite = obtenerFechaLimite(Integer.parseInt(paramLimitador.getValor()));

                                    if (fechaVerificar != null && fechaVerificar.before(fechaLimite)) {

                                        String msg = dto.isHistorico() ? FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_LIMITADOR_DIAS
                                                : FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_LIMITADOR_DIAS_SIN_HIST;

                                        valid = false;
                                        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                                                StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(msg, sdf.format(fechaVerificar))));

                                    }

                                }

                            } catch (BusinessException e) {
                                logger.error(e.getMessage(), e);
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getError(e.getMessage())));
                            }

                        }

                        if (!alta && dto.isHistorico()) {
                            if (dto.getFechaOperacion() == null) {
                                valid = false;
                                // La fecha de operación es obligatoria
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_FEC_OPERACION_OBLIGATORIO)));
                            } else {
                                Date dateDesde = UtilsEnum.instance.limpiarFecha(dto.getFecDesde());
                                if (dto.getFecInstalacion() != null
                                        && UtilsEnum.instance.compararFechas(dto.getFecInstalacion(), dto.getFecDesde()) < 0) {
                                    dateDesde = UtilsEnum.instance.limpiarFecha(dto.getFecInstalacion());
                                }
                                Date dateOperacion = UtilsEnum.instance.limpiarFecha(dto.getFechaOperacion());
                                if (dateDesde.after(dateOperacion)) {
                                    valid = false;
                                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                                    // La fecha Operacion debe ser superios a
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                    .getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_FEC_OPERACION_VALOR, sdf.format(dateDesde))));
                                }

                            }
                        }

                        if (dto.getPenalizacion() != null && dto.getPenalizacion().getPenalizacion() != null
                                && dto.getPenalizacion().getPenalizacion().getId() != null && dto.getPenalizacion().getFecDesde() == null) {
                            valid = false;
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_FEC_OBL)));
                        }

                        if (valid && dto.getFecInstalacion() != null && !avisoPaquetePlanTarif) {
                            if ((dto.getPaquete() == null || dto.getPaquete().getId() == null)
                                    && (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()))) {
                                avisoPaquetePlanTarif = true;
                                valid = false;
                            } else {
                                avisoPaquetePlanTarif = false;
                            }
                        } else {
                            avisoPaquetePlanTarif = false;
                        }

                        if (valid && instalado && (dto.getPaquete() == null || dto.getPaquete().getId() == null)
                                && (dto.getPlanTarifario() == null || StringUtils.isBlank(dto.getPlanTarifario().getCodPlantarif()))) {
                            valid = false;
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ABONADO_VALIDAR_ABONADO_INSTALADO)));
                        }

                        if (valid) {
                            if (modoCompatibilidad) {
                                valid = descuentosSelect == null || descuentosSelect.isEmpty() || descuentosSelect.size() == 1;
                                if (!valid) {
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ABONADO_COMPATIBILIDAD_DESC_TARIF)));
                                }
                            } else {
                                valid = descuentosSelect == null || descuentosSelect.isEmpty() || descuentosSelect.size() <= NUM_MAX_DESCUENTOS;
                                if (!valid) {
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_ABONADO_COMPATIBILIDAD_DESC_TARIF_MAX)));
                                }
                            }
                        }

                        // otras validaciones
                        if (valid) {
                            valid = validarServicios();

                            dto.setAtributos(toAttrList());

                            // validamos atributos
                            if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
                                for (AbonadoAtributoCCDTO ca : dto.getAtributos()) {
                                    if (ca.getAtributo().isBindObligatorio() && StringUtils.isBlank(ca.getName())) {
                                        valid = false;
                                        FacesContext.getCurrentInstance().addMessage(null,
                                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                                        FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_ATRIBUTO, ca.getAtributo().getName())));
                                    }
                                }
                            }
                        }

                        if (valid) {
                            try {
                                boolean error = false;

                                if (!alta && Boolean.TRUE.equals(dto.isHistorico())) {
                                    // igual o anterior
                                    if (!mostrarAvisoHistorico && UtilsEnum.instance.equalsObject(dto.getFecDesde(), dto.getFechaOperacion())) {
                                        error = true;
                                        mostrarAvisoHistorico = true;
                                    } else {
                                        if (!mostrarAvisoFecInstalacion && fecInstalacionOriginal != null) {
                                            GregorianCalendar gc = new GregorianCalendar();
                                            GregorianCalendar gc2 = new GregorianCalendar();
                                            gc.setTime(dto.getFechaOperacion());
                                            gc2.setTime(dto.getFecInstalacion());
                                            if (gc.get(GregorianCalendar.MONTH) == gc2.get(GregorianCalendar.MONTH)
                                                    && gc.get(GregorianCalendar.YEAR) == gc2.get(GregorianCalendar.YEAR)) {
                                                mostrarAvisoFecInstalacion = true;
                                                error = true;
                                            }
                                        }
                                    }
                                }

                                if (!error) {
                                    preparaServiciosGuardar();
                                    preparaArticulosGuardar();
                                    preparaDescuentosTarifarios();
                                    preparaCTO();

                                    dto.setConsumosMinimos(cmAbonadoBean.getList());
                                    dto.setConsumosMinimosBorrar(cmAbonadoBean.getListEliminar());

                                    if (articuloTelefono != null && !StringUtils.isBlank(articuloTelefono.getRefArticulo())) {
                                        if (dto.getArticulos() == null) {
                                            dto.setArticulos(new ArrayList<AbonadoArticuloCCDTO>());
                                        }
                                        dto.getArticulos().add(articuloTelefono);
                                    }

                                    // Ojo: ..... Solo por compatibilidad con la aplicación vieja y el proceso de facturación.
                                    if (modoCompatibilidad) {
                                        if (dto.getDescuentosTarif() != null && !dto.getDescuentosTarif().isEmpty()) {
                                            dto.setDescuentoTarifario(dto.getDescuentosTarif().get(0).getDescuento());
                                        }
                                        dto.setModoCompatibilidad(true);
                                    } else {
                                        dto.setDescuentoTarifario(new PatDescuLlamMKRADTO());
                                        dto.setModoCompatibilidad(false);
                                    }
                                    // Fin compatibilidad, esto se deberá eliminar!!!

                                    if (alta) {
                                        logger.info("id: " + String.valueOf(dto.getId()) + "; codsec: " + String.valueOf(dto.getCodSec()));
                                        abonadosCCBusiness.create(dto);
                                    } else {
                                        dto.setServiciosBorrados(serviciosBorrados);
                                        abonadosCCBusiness.modify(dto);
                                    }

                                    if (dto.getNotificaciones() != null && !dto.getNotificaciones().isEmpty()) {
                                        for (IncidenciasPasosSPDTO n : dto.getNotificaciones())
                                            incidenciasPasosSPBusiness.lanzarNotificaciones(n);
                                    }

                                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                                    if (go.equals(GO_ALTA_ABONADO)) {
                                        outcome = StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase()
                                                + "=" + dto.getCliente().getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "="
                                                + ConfirmarAccionBean.ALTA_ABONADO;
                                    } else {
                                        if (dto.getCodProvision() != null && dto.getCodProvision().intValue() == ProvisionEnum.CALIX.getValue()) {
                                            String sn = "";
                                            if (dto.getArticulos() != null && !dto.getArticulos().isEmpty() && articulosProvision != null
                                                    && !articulosProvision.isEmpty()) {
                                                for (AbonadoArticuloCCDTO art : dto.getArticulos()) {
                                                    if (art.getFecDesinst() == null && articulosProvision.contains(art.getArticulo().getId())) {
                                                        sn = art.getRefArticulo();
                                                        break;
                                                    }
                                                }
                                            }
                                            outcome = StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT
                                                    + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(cliente.getId())
                                                    + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "="
                                                    + String.valueOf(dto.getId());
                                            if (!StringUtils.isBlank(sn))
                                                outcome = outcome + StaticRed.AND + AttributeEnum.SN.name().toLowerCase() + "=" + sn;
                                        } else {

                                            if (dto.getCodProvision() != null && dto.getCodProvision().intValue() == ProvisionEnum.KRILL.getValue()) {
                                                String ele = "";
                                                if (dto.getArticulos() != null && !dto.getArticulos().isEmpty() && articulosProvision != null
                                                        && !articulosProvision.isEmpty()) {
                                                    for (AbonadoArticuloCCDTO art : dto.getArticulos()) {
                                                        if (art.getFecDesinst() == null && articulosProvision.contains(art.getArticulo().getId())) {
                                                            ele = art.getRefArticulo();
                                                            break;
                                                        }
                                                    }
                                                }
                                                // outcome = StaticRed.PROVISION_KRILL + StaticRed.JSF_STATIC_REDIRECT
                                                // + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(cliente.getId())
                                                // + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "="
                                                // + String.valueOf(dto.getId()) + StaticRed.AND + AttributeEnum.ELEMENT.name().toLowerCase()
                                                // + "=" + String.valueOf(ele);
                                                if (!StringUtils.isBlank(ele)) {
                                                    outcome = StaticRed.PROVISION_ONT_KRILL + StaticRed.JSF_STATIC_REDIRECT
                                                            + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(cliente.getId())
                                                            + StaticRed.AND + AttributeEnum.ELEMENT.name().toLowerCase() + "=" + String.valueOf(ele)
                                                            + StaticRed.AND + AttributeEnum.COD_DIRECCION.name().toLowerCase() + "="
                                                            + String.valueOf(dto.getDireccion().getId());

                                                    if (UtilsEnum.instance.esTelefono(dto.getTxtTerminal())) {
                                                        outcome += StaticRed.AND + AttributeEnum.TELEFONO.name().toLowerCase() + "="
                                                                + dto.getTxtTerminal();
                                                    }
                                                    if (dto.getTecnologia().getId() != null) {
                                                        TecnologiaGEDTO t = tecnologiaGEBusiness.findById(dto.getTecnologia());
                                                        if (t != null && !StringUtils.isBlank(t.getDesKrill()))
                                                            outcome += StaticRed.AND + AttributeEnum.TECH.name().toLowerCase() + "="
                                                                    + t.getDesKrill();
                                                    }
                                                } else {
                                                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT
                                                            + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + dto.getCliente().getId();
                                                }
                                            } else {
                                                // JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                                                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT
                                                        + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + dto.getCliente().getId();
                                            }
                                        }
                                    }
                                }
                            } catch (RuleException e) {
                                logger.debug(e.getMessage(), e);
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                                if (alta && dto != null) {
                                    dto.setCodSec(null);
                                    dto.setId(null);
                                }
                                // restauramos los servicios
                                dto.setServicios(new ArrayList<AbonadoServicioCCDTO>());
                                dto.setServicios(serviciosPaquetes);
                            } catch (BusinessException e) {
                                logger.error(e.getMessage(), e);
                                logger.error(UtilsEnum.instance.toStringObject(dto));
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getError(e.getMessage())));
                                if (alta && dto != null) {
                                    dto.setCodSec(null);
                                    dto.setId(null);
                                }
                                // restauramos los servicios
                                dto.setServicios(new ArrayList<AbonadoServicioCCDTO>());
                                dto.setServicios(serviciosPaquetes);
                            }
                        }
                    }
                }
            }
        } else {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.ERROR_RECURSO_DESACTUALIZADO, true);
        }
        return outcome;
    }

    private List<AbonadoAtributoCCDTO> toAttrList() {
        List<AbonadoAtributoCCDTO> list = new ArrayList<>();
        for (List<AbonadoAtributoCCDTO> item : Arrays.asList(zona0, zona1, zona2, zona3, zona4, zonaDefault)) {
            if (item != null && !item.isEmpty()) {
                list.addAll(item);
            }
        }
        return list;
    }

    private boolean validarServicios() {
        boolean valido = true;
        if (serviciosPaquetes != null && !serviciosPaquetes.isEmpty()) {
            for (AbonadoServicioCCDTO item : serviciosPaquetes) {
                if (item.getImpPrecio() == null || item.getImpPrecio().doubleValue() < 0) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_SER_OPC_IMPORTE,
                                            !StringUtils.isBlank(item.getTxtConcepto()) ? item.getTxtConcepto() : item.getServicio().getName())));
                    // El importe del servicio {0} debe ser mayor o igual que 0
                }
                if (item.getFecDesde() == null) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_SER_OPC_FECHA,
                                            !StringUtils.isBlank(item.getTxtConcepto()) ? item.getTxtConcepto() : item.getServicio().getName())));
                    // La fecha desde del servicio {0} es obligatoria
                }
            }
        }

        return valido;
    }

    /**
     * Cierra el popup de aviso por instalar sin plan tarifario ni paquete.
     * 
     * @param evt
     */
    public void cerrarAvisoPaquetePlanTarif(ActionEvent evt) {
        avisoPaquetePlanTarif = false;
    }

    public void cerrarControlHistorico(ActionEvent evt) {
        mostrarAvisoHistorico = false;
    }

    public void cerrarControlInstalacion(ActionEvent evt) {
        mostrarAvisoFecInstalacion = false;
    }

    // TODO: Probar a modificar los servicios con histórico y guardar finalmente sin histórico.
    public String continuarControlHistorico() {
        dto.setHistorico(false);
        return guardar();
    }

    private void preparaCTO() {
        if (dto.getCto() != null && dto.getCto().getCto() != null) {
            try {
                if (!StringUtils.isBlank(dto.getCto().getCto().getTxtReferencia())) {
                    List<IVCTOCCDTO> elist = ivCTOCCBusiness.find(dto.getCto().getCto());
                    if (elist != null && !elist.isEmpty()) {
                        dto.getCto().setCto(elist.get(0));
                    }
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    /**
     * 
     */
    private void preparaDescuentosTarifarios() {
        dto.setDescuentosTarif(new ArrayList<AbonadosDescTarifCCDTO>());
        if (this.descuentosSelect != null && !this.descuentosSelect.isEmpty()) {
            for (String ele : this.descuentosSelect) {

                if (this.descuentos != null && !this.descuentos.isEmpty()) {
                    for (PatDescuLlamMKRADTO item : this.descuentos) {
                        if (item.getId().equals(Long.parseLong(ele))) {
                            dto.getDescuentosTarif().add(new AbonadosDescTarifCCDTO(dto, item));
                        }
                    }
                }
            }
        }
    }

    /**
     * prepara la información para guardar
     */
    private void preparaArticulosGuardar() {
        boolean encontrado = false;
        if (this.articulosAb != null && !this.articulosAb.isEmpty()) {
            for (AbonadoArticuloCCDTO item : this.articulosAb) {
                encontrado = false;
                if (this.dto.getArticulos() != null && !this.dto.getArticulos().isEmpty()) {
                    for (AbonadoArticuloCCDTO ele : this.dto.getArticulos()) {
                        //
                        if (ele.getArticulo().getId() != null && ele.getArticulo().getId().equals(item.getArticulo().getId())
                                && (ele.getId() != null && ele.getId().equals(item.getId()))) {
                            encontrado = true;
                            break;
                        }
                    }
                }
                if (!encontrado) {
                    if (dto.getArticulos() == null) {
                        dto.setArticulos(new ArrayList<AbonadoArticuloCCDTO>());
                    }
                    dto.getArticulos().add(item);
                    item.setBaja(true);
                }
            }
        }
    }

    /**
     * comprueba si el usuario ha desmarcado algún servicio opcional, en ese caso lo marca en baja.
     */
    private void preparaServiciosGuardar() {

        List<AbonadoServicioCCDTO> serviciosDelAboando = new ArrayList<AbonadoServicioCCDTO>();

        // paso 1 nos quedamos con el útlimo codsec de cada servicio.
        Map<Long, AbonadoServicioCCDTO> serviciosMaxCodSec = new HashMap<Long, AbonadoServicioCCDTO>();
        if (serviciosPaquetes != null && !serviciosPaquetes.isEmpty()) {
            AbonadoServicioCCDTO tmp = null;
            for (AbonadoServicioCCDTO ele : serviciosPaquetes) {
                if (serviciosMaxCodSec.containsKey(ele.getServicio().getId())) {

                    if (ele.getId() == null) { // si es nulo es el nuevo, puede ser creado y finalizado antes de esta nueva modificación
                        serviciosMaxCodSec.put(ele.getServicio().getId(), ele);
                    } else {
                        tmp = serviciosMaxCodSec.get(ele.getServicio().getId());
                        if (tmp.getId() != null && tmp.getId().longValue() < ele.getId().longValue()) {
                            serviciosMaxCodSec.put(ele.getServicio().getId(), ele);
                        }
                    }

                } else {
                    serviciosMaxCodSec.put(ele.getServicio().getId(), ele);
                }
            }
        }
        serviciosDelAboando.addAll(serviciosMaxCodSec.values());

        // comprobamos los servicios a liminar y se informa la fec de operacion en caso de histórico.
        if (serviciosOriginales != null && !serviciosOriginales.isEmpty()) {
            boolean encontrado;
            boolean borrado = false;

            for (AbonadoServicioCCDTO ab : serviciosOriginales) {

                // / cuidado con los eliminados
                borrado = false;
                if (ab.getId() != null) {
                    if (serviciosBorrados != null && !serviciosBorrados.isEmpty()) {
                        for (AbonadoServicioCCDTO item : serviciosBorrados) {
                            if (item.getServicio().getId().longValue() == ab.getServicio().getId().longValue() && item.getId().equals(ab.getId())) {
                                borrado = true;
                                break;
                            }
                        }
                    }
                }

                if (!borrado) {
                    encontrado = false;
                    for (AbonadoServicioCCDTO item : serviciosDelAboando) {
                        if (item.getServicio().getId().longValue() == ab.getServicio().getId().longValue()) {
                            encontrado = true;

                            // recuperamos la info
                            if (item.getAbonado() == null) {
                                item.setAbonado(ab.getAbonado());
                            }

                            // copiamos el codseq
                            item.setId(ab.getId());
                            item.setIndProrrateo(ab.getIndProrrateo());
                            item.setArticulos(ab.getArticulos());
                            if (dto.isHistorico()) {
                                item.setFecOperacion(dto.getFechaOperacion());
                            }
                            break;
                        }
                    }

                    if (!encontrado) {
                        // eliminados
                        ab.setFinalizar(true);
                        ab.setFecHasta(this.getDto().getFechaOperacion());
                        serviciosDelAboando.add(ab);
                    }
                }
            }
        }
        dto.setServicios(serviciosDelAboando);
    }

    /**
     * abrir el popup de articulos.
     * 
     * @param event
     */
    public void abrirPopupArticulos(ActionEvent event) {
        List<String> listado = null;

        if (dto.getArticulos() != null && !dto.getArticulos().isEmpty()) {
            boolean encontrado = false;
            for (AbonadoArticuloCCDTO art : dto.getArticulos()) {
                if (!StringUtils.isBlank(art.getRefArticulo())) {
                    encontrado = true;
                    break;
                }

            }

            if (selected != null && encontrado) {
                listado = new ArrayList<String>();

                String[] valores = null;
                String strim = null;

                if (selected.getArticulos() != null && !StringUtils.isBlank(selected.getArticulos().trim())) {
                    valores = selected.getArticulos().split(",");

                    if (valores != null && valores.length > 0) {
                        for (String ele : valores) {
                            strim = ele.trim();

                            if (!StringUtils.isBlank(strim)) {
                                listado.add(strim);
                            }
                        }
                    }
                }

                this.asociarServicioArticulo.abrir(dto.getArticulos(), listado);
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_ARTICULO_NO_SELECT)));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_ARTICULO_NO_SELECT)));
        }

    }

    public void asociarTelefonoTerminal(ActionEvent evt) {
        if (articuloTelefono == null)
            articuloTelefono = new AbonadoArticuloCCDTO();
        this.asociarTelefono.abrir(dto, articuloTelefono, new CallBackAction() {
            @Override
            public void action() {
                EditarAbonadoBean.this.disableTxtTerminal = true;
                EditarAbonadoBean.this.validarTxtTerminal();
            }
        });
    }

    public void devincularTelefonoTerminal(ActionEvent evt) {
        disableTxtTerminal = false;
        Long codArticuloTelefono = articuloTelefono.getArticulo().getId();
        articuloTelefono = new AbonadoArticuloCCDTO();
        articuloTelefono.setBaja(true);
        articuloTelefono.setAbonado(dto);
        articuloTelefono.setArticulo(new IVArticulosCCDTO(codArticuloTelefono, null));
        articuloTelefono.setEquipo(new IVStocksAtributosCCDTO());
        articuloTelefono.getEquipo().setCodAbonado(dto.getId());
        articuloTelefono.getEquipo().setCodAtributo(1l);
        articuloTelefono.getEquipo().setTxtAtributo(dto.getTxtTerminal());
        articuloTelefono.getEquipo().setStock(new IVStocksCCDTO(null, codArticuloTelefono));
        articuloTelefono.setRefArticulo(dto.getTxtTerminal());
        dto.setTxtTerminal(StringUtils.EMPTY);
    }

    public String volver() {
        String outcome = null;

        if (dto != null && dto.getCliente() != null && dto.getCliente().getId() != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + dto.getCliente().getId();
        }
        return outcome;
    }

    public void validarTxtTerminal() {
        if (dto == null || StringUtils.isBlank(dto.getTxtTerminal())) {
            terminalValido = null;
        } else {
            terminalValido = Boolean.FALSE;
            try {
                terminalValido = !abonadosCCBusiness.existeTxtTerminal(dto);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                terminalValido = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void cargarHistoricoAtributo(ActionEvent evt) {
        AbonadoAtributoCCDTO atributo = (AbonadoAtributoCCDTO) evt.getComponent().getAttributes().get("ele");
        atributosHistoricos = new ArrayList<>();
        if (dto.getId() != null && atributo != null) {
            try {
                atributo.setAbonado(dto);
                atributosHistoricos = abonadoAtributoCCBusiness.obtenerHistoricoAtributosAbonado(atributo);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
        }
    }

    public void eliminarAtributo(ActionEvent evt) {
        AbonadoAtributoCCDTO atributo = (AbonadoAtributoCCDTO) evt.getComponent().getAttributes().get("ele");
        if (atributo != null) {
            if (!alta) {
                if (dto.getAtributosEliminar() == null) {
                    dto.setAtributosEliminar(new ArrayList<>());
                }
                dto.getAtributosEliminar().add(atributo);
            }
            removeAtribute(atributo);
        }
    }

    public void mostrarHistorico() {
        visibleHistorico = true;
    }

    public void eliminarPenalizacion() {
        this.dto.getPenalizacion().setEliminar(Boolean.TRUE);
    }

    public void provisionItemSelected() {
        if (dto.getCodProvision() != null) {
            if (dto.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
                dto.setAbonadoGolix(new AbonadoGolixCCDTO());
                dto.getAbonadoGolix().setBprovide(true);
            } else {
                dto.setAbonadoGolix(null);
            }

            if (dto.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {
                dto.setAbonadoGolixVoip(new AbonadoGolixVoipCCDTO());
            } else {
                dto.setAbonadoGolixVoip(null);
            }
        }
    }

    /**
     * @return the dto
     */
    public AbonadosCCDTO getDto() {
        return dto;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    /**
     * @param managerDireccionCC
     *            the managerDireccionCC to set
     */
    public void setManagerDireccionCC(ManagerDireccionCCBean managerDireccionCC) {
        this.managerDireccionCC = managerDireccionCC;
    }

    /**
     * @return the ciclosBIBusiness
     */
    public ICiclosBIBusiness getCiclosBIBusiness() {
        return ciclosBIBusiness;
    }

    /**
     * @param ciclosBIBusiness
     *            the ciclosBIBusiness to set
     */
    public void setCiclosBIBusiness(ICiclosBIBusiness ciclosBIBusiness) {
        this.ciclosBIBusiness = ciclosBIBusiness;
    }

    /**
     * @return the planTarifRABusiness
     */
    public IPlanTarifRABusiness getPlanTarifRABusiness() {
        return planTarifRABusiness;
    }

    /**
     * @param planTarifRABusiness
     *            the planTarifRABusiness to set
     */
    public void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    /**
     * @return the patDescuLlamMKRABusiness
     */
    public IPatDescuLlamMKRABusiness getPatDescuLlamMKRABusiness() {
        return patDescuLlamMKRABusiness;
    }

    /**
     * @param patDescuLlamMKRABusiness
     *            the patDescuLlamMKRABusiness to set
     */
    public void setPatDescuLlamMKRABusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        this.patDescuLlamMKRABusiness = patDescuLlamMKRABusiness;
    }

    /**
     * @return the ciclos
     */
    public List<SelectItem> getCiclos() {
        return ciclos;
    }

    /**
     * @param ciclos
     *            the ciclos to set
     */
    public void setCiclos(List<SelectItem> ciclos) {
        this.ciclos = ciclos;
    }

    /**
     * @return the facturas
     */
    public List<SelectItem> getFacturas() {
        return facturas;
    }

    /**
     * @param facturas
     *            the facturas to set
     */
    public void setFacturas(List<SelectItem> facturas) {
        this.facturas = facturas;
    }

    /**
     * @return the planTarifarios
     */
    public List<SelectItem> getPlanTarifarios() {
        return planTarifarios;
    }

    /**
     * @param planTarifarios
     *            the planTarifarios to set
     */
    public void setPlanTarifarios(List<SelectItem> planTarifarios) {
        this.planTarifarios = planTarifarios;
    }

    /**
     * @return the abonadosCCBusiness
     */
    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @return the managerDireccionCC
     */
    public ManagerDireccionCCBean getManagerDireccionCC() {
        return managerDireccionCC;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(AbonadosCCDTO dto) {
        this.dto = dto;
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
     * @return the clienteFacturasCCBusiness
     */
    public IClienteFacturasCCBusiness getClienteFacturasCCBusiness() {
        return clienteFacturasCCBusiness;
    }

    /**
     * @param clienteFacturasCCBusiness
     *            the clienteFacturasCCBusiness to set
     */
    public void setClienteFacturasCCBusiness(IClienteFacturasCCBusiness clienteFacturasCCBusiness) {
        this.clienteFacturasCCBusiness = clienteFacturasCCBusiness;
    }

    /**
     * @return the visibleAtributos
     */
    public boolean isVisibleAtributos() {
        return visibleAtributos;
    }

    /**
     * @param visibleAtributos
     *            the visibleAtributos to set
     */
    public void setVisibleAtributos(boolean visibleAtributos) {
        this.visibleAtributos = visibleAtributos;
    }

    /**
     * @return the listAtrib
     */
    public List<AtributosDTO> getListAtrib() {
        return listAtrib;
    }

    /**
     * @param listAtrib
     *            the listAtrib to set
     */
    public void setListAtrib(List<AtributosDTO> listAtrib) {
        this.listAtrib = listAtrib;
    }

    /**
     * @return the selectedAtrib
     */
    public AtributosDTO[] getSelectedAtrib() {
        return selectedAtrib;
    }

    /**
     * @param selectedAtrib
     *            the selectedAtrib to set
     */
    public void setSelectedAtrib(AtributosDTO[] selectedAtrib) {
        this.selectedAtrib = selectedAtrib;
    }

    /**
     * @return the atributosCCBusiness
     */
    public IAtributosBusiness getAtributosCCBusiness() {
        return atributosCCBusiness;
    }

    /**
     * @param atributosCCBusiness
     *            the atributosCCBusiness to set
     */
    public void setAtributosCCBusiness(IAtributosBusiness atributosCCBusiness) {
        this.atributosCCBusiness = atributosCCBusiness;
    }

    /**
     * @return the abonadoAtributoCCBusiness
     */
    public IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    /**
     * @param abonadoAtributoCCBusiness
     *            the abonadoAtributoCCBusiness to set
     */
    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    /**
     * @return the selPaqueteServiciosBean
     */
    public SelPaqueteServiciosBean getSelPaqueteServiciosBean() {
        return selPaqueteServiciosBean;
    }

    public List<SelectItem> getPuertosCTO() {
        return puertosCTO;
    }

    public void setPuertosCTO(List<SelectItem> puertosCTO) {
        this.puertosCTO = puertosCTO;
    }

    /**
     * @param selPaqueteServiciosBean
     *            the selPaqueteServiciosBean to set
     */
    public void setSelPaqueteServiciosBean(SelPaqueteServiciosBean selPaqueteServiciosBean) {
        this.selPaqueteServiciosBean = selPaqueteServiciosBean;
    }

    /**
     * @return the abonadoServicioCCBusiness
     */
    public IAbonadoServicioCCBusiness getAbonadoServicioCCBusiness() {
        return abonadoServicioCCBusiness;
    }

    /**
     * @param abonadoServicioCCBusiness
     *            the abonadoServicioCCBusiness to set
     */
    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    /**
     * @return the paqueteServicioMKBusiness
     */
    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    /**
     * @param paqueteServicioMKBusiness
     *            the paqueteServicioMKBusiness to set
     */
    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    /**
     * @return the serviciosPaquetes
     */
    public List<AbonadoServicioCCDTO> getServiciosPaquetes() {
        return serviciosPaquetes;
    }

    /**
     * @param serviciosPaquetes
     *            the serviciosPaquetes to set
     */
    public void setServiciosPaquetes(List<AbonadoServicioCCDTO> serviciosPaquetes) {
        this.serviciosPaquetes = serviciosPaquetes;
    }

    /**
     * @return the historicoServicios
     */
    public List<AbonadoServicioCCDTO> getHistoricoServicios() {
        return historicoServicios;
    }

    /**
     * @param historicoServicios
     *            the historicoServicios to set
     */
    public void setHistoricoServicios(List<AbonadoServicioCCDTO> historicoServicios) {
        this.historicoServicios = historicoServicios;
    }

    /**
     * @return the visibleHistorico
     */
    public boolean isVisibleHistorico() {
        return visibleHistorico;
    }

    /**
     * @param visibleHistorico
     *            the visibleHistorico to set
     */
    public void setVisibleHistorico(boolean visibleHistorico) {
        this.visibleHistorico = visibleHistorico;
    }

    /**
     * @return the selected
     */
    public AbonadoServicioCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(AbonadoServicioCCDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the managerArticuloAbonado
     */
    public ManagerArticuloAbonado getManagerArticuloAbonado() {
        return managerArticuloAbonado;
    }

    /**
     * @param managerArticuloAbonado
     *            the managerArticuloAbonado to set
     */
    public void setManagerArticuloAbonado(ManagerArticuloAbonado managerArticuloAbonado) {
        this.managerArticuloAbonado = managerArticuloAbonado;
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
     * @return the asociarServicioArticulo
     */
    public AsociarServicioArticulo getAsociarServicioArticulo() {
        return asociarServicioArticulo;
    }

    /**
     * @param asociarServicioArticulo
     *            the asociarServicioArticulo to set
     */
    public void setAsociarServicioArticulo(AsociarServicioArticulo asociarServicioArticulo) {
        this.asociarServicioArticulo = asociarServicioArticulo;
    }

    /**
     * @return the descuentos
     */
    public List<PatDescuLlamMKRADTO> getDescuentos() {
        return descuentos;
    }

    /**
     * @param descuentos
     *            the descuentos to set
     */
    public void setDescuentos(List<PatDescuLlamMKRADTO> descuentos) {
        this.descuentos = descuentos;
    }

    /**
     * @return the descuentosSelect
     */
    public List<String> getDescuentosSelect() {
        return descuentosSelect;
    }

    /**
     * @param descuentosSelect
     *            the descuentosSelect to set
     */
    public void setDescuentosSelect(List<String> descuentosSelect) {
        this.descuentosSelect = descuentosSelect;
    }

    /**
     * @return the filtersAttrib
     */
    public List<AtributosDTO> getFiltersAttrib() {
        return filtersAttrib;
    }

    /**
     * @param filtersAttrib
     *            the filtersAttrib to set
     */
    public void setFiltersAttrib(List<AtributosDTO> filtersAttrib) {
        this.filtersAttrib = filtersAttrib;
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
     * @return the cmAbonadoBean
     */
    public CMAbonadoBean getCmAbonadoBean() {
        return cmAbonadoBean;
    }

    /**
     * @param cmAbonadoBean
     *            the cmAbonadoBean to set
     */
    public void setCmAbonadoBean(CMAbonadoBean cmAbonadoBean) {
        this.cmAbonadoBean = cmAbonadoBean;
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
     * @return the bloquearFechaInstall
     */
    public boolean isBloquearFechaInstall() {
        return bloquearFechaInstall;
    }

    /**
     * @param bloquearFechaInstall
     *            the bloquearFechaInstall to set
     */
    public void setBloquearFechaInstall(boolean bloquearFechaInstall) {
        this.bloquearFechaInstall = bloquearFechaInstall;
    }

    /**
     * @return the mostrarAvisoHistorico
     */
    public boolean isMostrarAvisoHistorico() {
        return mostrarAvisoHistorico;
    }

    /**
     * @param mostrarAvisoHistorico
     *            the mostrarAvisoHistorico to set
     */
    public void setMostrarAvisoHistorico(boolean mostrarAvisoHistorico) {
        this.mostrarAvisoHistorico = mostrarAvisoHistorico;
    }

    /**
     * @return the mostrarAvisoFecInstalacion
     */
    public boolean isMostrarAvisoFecInstalacion() {
        return mostrarAvisoFecInstalacion;
    }

    /**
     * @param mostrarAvisoFecInstalacion
     *            the mostrarAvisoFecInstalacion to set
     */
    public void setMostrarAvisoFecInstalacion(boolean mostrarAvisoFecInstalacion) {
        this.mostrarAvisoFecInstalacion = mostrarAvisoFecInstalacion;
    }

    /**
     * @return the asociarTelefono
     */
    public AsociarTelefono getAsociarTelefono() {
        return asociarTelefono;
    }

    /**
     * @param asociarTelefono
     *            the asociarTelefono to set
     */
    public void setAsociarTelefono(AsociarTelefono asociarTelefono) {
        this.asociarTelefono = asociarTelefono;
    }

    /**
     * @return the tecnologiaGEBusiness
     */
    public ITecnologiaGEBusiness getTecnologiaGEBusiness() {
        return tecnologiaGEBusiness;
    }

    /**
     * @param tecnologiaGEBusiness
     *            the tecnologiaGEBusiness to set
     */
    public void setTecnologiaGEBusiness(ITecnologiaGEBusiness tecnologiaGEBusiness) {
        this.tecnologiaGEBusiness = tecnologiaGEBusiness;
    }

    /**
     * @return the tecnologias
     */
    public List<SelectItem> getTecnologias() {
        return tecnologias;
    }

    /**
     * @param tecnologias
     *            the tecnologias to set
     */
    public void setTecnologias(List<SelectItem> tecnologias) {
        this.tecnologias = tecnologias;
    }

    public AbonadosCCDTO getFather() {
        return father;
    }

    /**
     * @return the articutoTelefono
     */
    public AbonadoArticuloCCDTO getArticutoTelefono() {
        return articuloTelefono;
    }

    /**
     * @return the disableTxtTerminal
     */
    public boolean isDisableTxtTerminal() {
        return disableTxtTerminal;
    }

    /**
     * @param disableTxtTerminal
     *            the disableTxtTerminal to set
     */
    public void setDisableTxtTerminal(boolean disableTxtTerminal) {
        this.disableTxtTerminal = disableTxtTerminal;
    }

    /**
     * @return the terminalValido
     */
    public Boolean getTerminalValido() {
        return terminalValido;
    }

    /**
     * @param terminalValido
     *            the terminalValido to set
     */
    public void setTerminalValido(Boolean terminalValido) {
        this.terminalValido = terminalValido;
    }

    /**
     * @return the showAll
     */
    public Boolean getShowAll() {
        return showAll;
    }

    /**
     * @param showAll
     *            the showAll to set
     */
    public void setShowAll(Boolean showAll) {
        this.showAll = showAll;
    }

    /**
     * @return the abonadosDescTarifCCBusiness
     */
    public IAbonadosDescTarifCCBusiness getAbonadosDescTarifCCBusiness() {
        return abonadosDescTarifCCBusiness;
    }

    /**
     * @param abonadosDescTarifCCBusiness
     *            the abonadosDescTarifCCBusiness to set
     */
    public void setAbonadosDescTarifCCBusiness(IAbonadosDescTarifCCBusiness abonadosDescTarifCCBusiness) {
        this.abonadosDescTarifCCBusiness = abonadosDescTarifCCBusiness;
    }

    /**
     * @return the avisoPaquetePlanTarif
     */
    public boolean isAvisoPaquetePlanTarif() {
        return avisoPaquetePlanTarif;
    }

    /**
     * @param avisoPaquetePlanTarif
     *            the avisoPaquetePlanTarif to set
     */
    public void setAvisoPaquetePlanTarif(boolean avisoPaquetePlanTarif) {
        this.avisoPaquetePlanTarif = avisoPaquetePlanTarif;
    }

    /**
     * @return the showHistoryBtn
     */
    public boolean isShowHistoryBtn() {
        return showHistoryBtn;
    }

    /**
     * @param showHistoryBtn
     *            the showHistoryBtn to set
     */
    public void setShowHistoryBtn(boolean showHistoryBtn) {
        this.showHistoryBtn = showHistoryBtn;
    }

    /**
     * @return the indexSeccion
     */
    public final String getIndexSeccion() {
        return indexSeccion;
    }

    /**
     * @param indexSeccion
     *            the indexSeccion to set
     */
    public final void setIndexSeccion(String indexSeccion) {
        this.indexSeccion = indexSeccion;
    }

    public IIVArticulosCCBusiness getIvArticulosCCBusiness() {
        return ivArticulosCCBusiness;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public IIVStocksAtributosCCBusiness getIvStocksAtributosCCBusiness() {
        return ivStocksAtributosCCBusiness;
    }

    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }

    public final List<AbonadoAtributoCCDTO> getAtributosHistoricos() {
        return atributosHistoricos;
    }

    public final void setAtributosHistoricos(List<AbonadoAtributoCCDTO> atributosHistoricos) {
        this.atributosHistoricos = atributosHistoricos;
    }

    public final String getGo() {
        return go;
    }

    public final void setGo(String go) {
        this.go = go;
    }

    public final IPTarifDTarifServiciosRABusiness getpTarifDTarifServiciosRABusiness() {
        return pTarifDTarifServiciosRABusiness;
    }

    public final void setpTarifDTarifServiciosRABusiness(IPTarifDTarifServiciosRABusiness pTarifDTarifServiciosRABusiness) {
        this.pTarifDTarifServiciosRABusiness = pTarifDTarifServiciosRABusiness;
    }

    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public List<SelectItem> getProvision() {
        return provision;
    }

    public void setProvision(List<SelectItem> provision) {
        this.provision = provision;
    }

    public IComercialMKBusiness getComercialMKBusiness() {
        return comercialMKBusiness;
    }

    public void setComercialMKBusiness(IComercialMKBusiness comercialMKBusiness) {
        this.comercialMKBusiness = comercialMKBusiness;
    }

    public List<SelectItem> getComerciales() {
        return comerciales;
    }

    public void setComerciales(List<SelectItem> comerciales) {
        this.comerciales = comerciales;
    }

    public ISistemasProvisionPRBusiness getSistemasProvisionPRBusiness() {
        return sistemasProvisionPRBusiness;
    }

    public void setSistemasProvisionPRBusiness(ISistemasProvisionPRBusiness sistemasProvisionPRBusiness) {
        this.sistemasProvisionPRBusiness = sistemasProvisionPRBusiness;
    }

    public IIVCTOAbonadoCCBusiness getIvCTOAbonadoCCBusiness() {
        return ivCTOAbonadoCCBusiness;
    }

    public void setIvCTOAbonadoCCBusiness(IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness) {
        this.ivCTOAbonadoCCBusiness = ivCTOAbonadoCCBusiness;
    }

    public IIVCTOCCBusiness getIvCTOCCBusiness() {
        return ivCTOCCBusiness;
    }

    public void setIvCTOCCBusiness(IIVCTOCCBusiness ivCTOCCBusiness) {
        this.ivCTOCCBusiness = ivCTOCCBusiness;
    }

    public boolean isVisibleCTO() {
        return visibleCTO;
    }

    public void setVisibleCTO(boolean visibleCTO) {
        this.visibleCTO = visibleCTO;
    }

    public List<AbonadoAtributoCCDTO> getZona0() {
        return zona0;
    }

    public List<AbonadoAtributoCCDTO> getZona1() {
        return zona1;
    }

    public List<AbonadoAtributoCCDTO> getZona2() {
        return zona2;
    }

    public List<AbonadoAtributoCCDTO> getZona3() {
        return zona3;
    }

    public List<AbonadoAtributoCCDTO> getZona4() {
        return zona4;
    }

    public List<AbonadoAtributoCCDTO> getZonaDefault() {
        return zonaDefault;
    }

    public void setZona0(List<AbonadoAtributoCCDTO> zona0) {
        this.zona0 = zona0;
    }

    public void setZona1(List<AbonadoAtributoCCDTO> zona1) {
        this.zona1 = zona1;
    }

    public void setZona2(List<AbonadoAtributoCCDTO> zona2) {
        this.zona2 = zona2;
    }

    public void setZona3(List<AbonadoAtributoCCDTO> zona3) {
        this.zona3 = zona3;
    }

    public void setZona4(List<AbonadoAtributoCCDTO> zona4) {
        this.zona4 = zona4;
    }

    public void setZonaDefault(List<AbonadoAtributoCCDTO> zonaDefault) {
        this.zonaDefault = zonaDefault;
    }

    public IPenalizacionCCBusiness getPenalizacionCCBusiness() {
        return penalizacionCCBusiness;
    }

    public List<SelectItem> getPenalizaciones() {
        return penalizaciones;
    }

    public void setPenalizacionCCBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        this.penalizacionCCBusiness = penalizacionCCBusiness;
    }

    public void setPenalizaciones(List<SelectItem> penalizaciones) {
        this.penalizaciones = penalizaciones;
    }

    public boolean isOnlyReadPenalizacion() {
        return onlyReadPenalizacion;
    }

    public void setOnlyReadPenalizacion(boolean onlyReadPenalizacion) {
        this.onlyReadPenalizacion = onlyReadPenalizacion;
    }

    public boolean isIndicarUnidades() {
        return indicarUnidades;
    }

    public void setIndicarUnidades(boolean indicarUnidades) {
        this.indicarUnidades = indicarUnidades;
    }

    public boolean isMostrarDescuento() {
        return mostrarDescuento;
    }

    public void setMostrarDescuento(boolean mostrarDescuento) {
        this.mostrarDescuento = mostrarDescuento;
    }

    public boolean isComercialObligatorio() {
        return comercialObligatorio;
    }

    public void setComercialObligatorio(boolean comercialObligatorio) {
        this.comercialObligatorio = comercialObligatorio;
    }

    public boolean isReadOnly() {
        return readOnly;
    }

    public ManagerDireccionGolixBean getManagerDireccionGolix() {
        return managerDireccionGolix;
    }

    public void setManagerDireccionGolix(ManagerDireccionGolixBean managerDireccionGolix) {
        this.managerDireccionGolix = managerDireccionGolix;
    }

    public List<AbonadosCCDTO> getListFather() {
        return listFather;
    }

    public void setListFather(List<AbonadosCCDTO> listFather) {
        this.listFather = listFather;
    }

    private Date obtenerFechaLimite(int diaLimitador) {
        Date fechaLimite = null;
        LocalDate fechaActual = LocalDate.now();
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        if (fechaActual.getDayOfMonth() < diaLimitador) {
            c.add(Calendar.MONTH, -1);

        }

        fechaLimite = c.getTime();

        return fechaLimite;
    }

}