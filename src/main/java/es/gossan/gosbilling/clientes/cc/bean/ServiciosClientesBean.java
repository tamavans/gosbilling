package es.gossan.gosbilling.clientes.cc.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.HttpConnectionParams;
import org.apache.log4j.Logger;
import org.primefaces.model.menu.DefaultMenuItem;
import org.primefaces.model.menu.DefaultMenuModel;
import org.primefaces.model.menu.MenuModel;
import org.springframework.web.context.ContextLoader;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.clear.pass.integration.dto.ClearPassDTO;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.core.utils.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.bean.CambiarAbonadoClienteBean;
import es.gossan.gosbilling.abonado.cc.bean.ValidarArticuloAbonado;
import es.gossan.gosbilling.abonado.cc.business.CosteTotalPaqueteContratadoConsultaEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoGolixCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoGolixVoipCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoObsCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IPenalizacionAbonadoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.atenea.DeleteAteneaSubscriberBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoGolixVoipCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoObsOperacionEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosSClientesDTO;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.bean.FacturaInmediata;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IViewFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ViewFacturaBIDTO;
import es.gossan.gosbilling.ge.business.IMotivosOperGEBusiness;
import es.gossan.gosbilling.ge.dto.MotivosOperEnum;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.integracion.calix.business.IRESTCalixBusiness;
import es.gossan.gosbilling.integracion.krill.business.IKrillBusiness;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilCommunityBusiness;
import es.gossan.gosbilling.integracion.telefonia.IAireBusiness;
import es.gossan.gosbilling.integracion.tvplus.business.ITVPlusBusiness;
import es.gossan.gosbilling.integracion.tvplus.dto.UserTVPlusReadDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.gosbilling.integration.iptv.business.IIPTVIntegrationBusiness;
import es.gossan.gosbilling.integration.iptv.dto.IPTVIntegrationDTO;
import es.gossan.gosbilling.integration.ptv.movil.business.PTVMovilBusiness;
import es.gossan.gosbilling.integration.radius.business.IRadiusBusiness;
import es.gossan.gosbilling.integration.radius.dto.RadiusDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.bean.IProvisionStatus;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.business.ICalixPRBusiness;
import es.gossan.gosbilling.provision.pr.business.IIPTVPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.IPTVPRDTO;
import es.gossan.gosbilling.seafile.business.ISeafileBusiness;
import es.gossan.gosbilling.seafile.dto.RequestSeafileDTO;
import es.gossan.gosbilling.seafile.dto.SeafileDTO;
import es.gossan.gosbilling.services.mail.bean.RecPassInternoBean;
import es.gossan.it.masmovil.client.model.AccountRow;
import es.gossan.it.masmovil.client.model.AssetListRows;
import es.gossan.it.telecom.ptv.rest.movil.client.model.Linea;
import es.gossan.pr.dto.CalixPRDTO;
import es.gossan.sage.GSContext;
import es.gossan.sage.GSContextImpl;
import es.gossan.sage.GSException;
import es.gossan.sage.dto.SClienteDTO;
import es.gossan.services.dto.calix.cms.GPONONTDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;
import es.gossan.services.dto.krillws.KrillCustomerDTO;
import es.gossan.services.dto.krillws.PotsDTO;
import es.gossan.services.dto.telefonia.movil.BonoDTO;
import es.gossan.services.dto.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;

public class ServiciosClientesBean extends BasicBean {

    private static final long DEFAULT_MAX_SUBSCRIBER = IAbonadosCCBusiness.LIMIT_SEARCH_BY_CUSTOMER;

    /**
     * 
     */
    private static final long serialVersionUID = 2234304217605173574L;

    public static final Logger logger = Logger.getLogger(ServiciosClientesBean.class);

    /**
     * acceso a negocio
     */
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoGolixCCBusiness abonadoGolixCCBusiness;
    private IAbonadoGolixVoipCCBusiness abonadoGolixVoipCCBusiness;
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private IIncidenciasSPBusiness incidenciasSPBusiness;
    private IViewFacturaBIBusiness viewFacturaBIBusiness;
    private IMotivosOperGEBusiness motivosOperGEBusiness;
    private IAbonadoObsCCBusiness abonadoObsCCBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private CambiarAbonadoClienteBean cambiarAbonadoClienteBean;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAleaBusiness aleaBusiness;
    private IRadiusBusiness radiusBusiness;
    private IGolixBusiness golixBusiness;
    private PTVMovilBusiness pTVMovilBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IIPTVIntegrationBusiness iptvIntegrationBusiness;
    private IIPTVPRBusiness iptvPRBusiness;
    // private IBancosGEBusiness bancosGEBusiness;
    // private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    // private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ISeafileBusiness seafileBusiness;
    private ServiciosClienteSageBean serviciosClienteSage;
    private IAireBusiness aireBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IRESTCalixBusiness restCalixBusiness;
    private IKrillBusiness krillBusiness;
    private ICalixPRBusiness calixPRBusiness;
    private IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness;
    private ITVPlusBusiness tvPlusBusiness;
    private ITVPlusBusiness tvPlusExtraBusiness;
    private IMasMovilBusiness masMovilBusiness;
    private IMasMovilCommunityBusiness masMovilCommunityBusiness;
    private DeleteAteneaSubscriberBusiness deleteAteneaSubscriberBusiness;
    private IProvisionStatus provisionStatus;
    private IClientesBIBusiness clientesBIBusiness;
    private RecPassInternoBean recPassInternoBean;

    private Boolean mostrarConfirmacionEliminarAbonado = null;
    private Boolean ateneaEliminarAbonado = null;
    private Boolean mostrarAvisoEliminarRefSepa = false;
    private Boolean mostrarFormularioCentinela = null;
    private Boolean validarFechaBajaMes = null;

    // Centinela ...
    private String centinelaMAC;
    private List<SelectItem> clienteMacs;
    private String urlCentinela;

    // redireccion
    private String outcome;

    /**
     * Cliente seleccionado
     */
    private ClienteCCDTO clienteDTO;
    // clientes que dependen del padre
    private List<ClienteCCDTO> clientesHijos;

    // Listado de todos los abonados
    private List<AbonadosSClientesDTO> list;
    // Listado de abonados filtrados
    private List<AbonadosSClientesDTO> servicios;
    private String filtro; // filtro: cadena utilizada para filtrar
    // abonado seleccionado
    private AbonadosSClientesDTO abonado;

    private DireccionCCConverter dirConverter = null;

    private String activeIndex = "";

    // validar eliminar usuario
    private boolean mostrarConfirmacionEliminar = false;
    private String passwdConfirmacion = "";// pass para confirmar el borrado fisico del usuario.

    // baja/ cancelar baja/ rehabilitar abonado
    private boolean mostrarBajaAbonado = false;
    private boolean mostrarAvisoBajaAbonado = false;
    private String message = "";
    private String avisoBaja = "";
    private Date fecBaja = null;
    private List<SelectItem> motivos;
    private Long codMotivo;
    private String observaciones;
    private Boolean facturarAlta;
    private boolean mostrarRehabilitar;

    // MOSTRAR ARTICULOS
    private boolean mostrarArticulos;
    private List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> listArticulos;

    // Mostrar observaciones abonados
    private List<AbonadoObsCCDTO> observacionesAbonado = null;
    private boolean mostrarObservacionesAboandos;

    // GESTION DEL BLOQUEO
    private List<SelectItem> tiposBloqueos = null;
    private boolean mostrarBloqueo = false;
    private ClienteBloqueoCCDTO clienteBloqueado = null;

    // NAVEGACION
    private Long nextCliente = null;
    private Long prevCliente = null;

    // Provision
    private boolean clearpass = false; // indica que la integración con clearpass está activa
    private Long codPaqueteEndPoint = null;
    private ClearPassBean clearPassBean;
    private String urlXemaAlta = "";
    private String urlXemaBaja = "";
    private String fieldNameCalsificacion = null;
    private boolean showObs = false;

    private MenuModel menucliente;

    private boolean showAll = false;
    private boolean showActives = false;
    private int timeOut = 30000;
    private boolean radiusActivo = false;
    private String xemaActivo;
    private boolean clienteVinculadoEnFelix = false;
    private String idFelix;

    private String ajaxMessage = "";
    private String urlConnSafeView = null;
    private String dataConnSafeView = null;
    private boolean mostrarSFW = false;
    private boolean llamarServiciosSegundoPlano = false;

    // conectar con gosresources
    private String urlServiciosExternos;

    private String imgCliente;

    // nombre del campo anular baja del abonado --> petición de polaris
    private String txtAnularBaja = "";

    // indica a la vista los estilos con los que tiene que mostrar las observaciones del cliente.
    private String showStyleObsCliente = "";

    private Date fecDesInstalarArticulo;
    private AbonadoArticuloCCDTO articuloADesinstalar = null;
    private boolean genCargoExtra = false;

    // integraciones

    // iptv integracion
    private boolean iptvActivo;

    private GSContext sageContext = null;
    private boolean sageActivo = false;
    // private boolean estaEnSage = false;
    // private boolean clienteActivoSage = false;
    private SClienteDTO sageClient = null;
    private boolean confirmarBajaSage = false;
    private String idSAGE = "";
    private String nContratoSAGE = "";

    // integraciones con aire
    private boolean aireActive = false;
    private boolean existAire = false;

    // integracion con mm
    private boolean mmActive = false;
    private boolean mmExists = false;
    private String mmRefCliente = null;
    private String mmLineasNoAsignadas = null;

    private Double costeTotalCliente = null;
    private CosteTotalPaqueteContratadoConsultaEnum costeTotalPaqueteContratadoConsulta = CosteTotalPaqueteContratadoConsultaEnum.ACTUAL;
    private boolean customerWithTooManySubscriber = false;

    private boolean montillaMikrotik = false;
    private boolean calixActivo = false;
    private String idCalix = null;

    private boolean krillActivo = false;
    private String externalKrillURL = null;

    private boolean mostrarAvisoPenalizacion = false;
    private int llamarAccionPenalizacionDe = 0;
    private String avisoPenalizacion = "";
    private String avisoAfuturo = "";

    private boolean activarSincronizacionManual = false;

    private String tvplusActivo = null;

    private String txtFelixConnection = null;

    private IntegrationCustomerInfo integrationInfo;

    private List<Long> listCodServiciosIptv = null;

    @Override
    public void init() {
        IncidenciasSPDTO fincidencias = null;
        boolean kwsOn = false;

        imgCliente = null;
        dirConverter = new DireccionCCConverter();

        mostrarConfirmacionEliminar = false;
        clienteDTO = processRequest();

        if (clienteDTO != null) {
            try {
                inicializarCosteTotalPaqueteContratadoConsulta();

                clienteDTO = clienteCCBusiness.findById(clienteDTO);
                if (clienteDTO.getDirecciones() != null && !clienteDTO.getDirecciones().isEmpty()) {
                    for (DireccionClienteCCDTO d : clienteDTO.getDirecciones()) {
                        if (d.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.FACTURACION.getValor())) {
                            clienteDTO.setDireccion(d.getDireccion());
                            break;
                        }
                    }
                }

                clienteDTO.setTieneJerarquia(clienteCCBusiness.perteneceAUnaJerarquia(clienteDTO));

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.RADIUS_QUERY_STRING);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    radiusActivo = true;
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GEN_CARGO_EXTRA_AB_ARTICULO);
                genCargoExtra = param != null && "1".equalsIgnoreCase(param.getValor());

                if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), "montilla")) {
                    montillaMikrotik = true;
                } else {
                    montillaMikrotik = false;
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_SINC_MANUAL);
                activarSincronizacionManual = param != null && !StringUtils.isBlank(param.getValor());

                // XEMA
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_XEMA_NOMBRE_SERV);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    xemaActivo = StringUtils.trim(param.getValor());
                } else {
                    xemaActivo = "";
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_XEMA_ASOCIAR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlXemaAlta = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_XEMA_ELIMINAR);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlXemaBaja = param.getValor();
                }

                // Primero verificamos si está activo Comunity y si no es asi verificamos si está activo la versión legacy
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_URL);
                mmActive = param != null && !StringUtils.isBlank(param.getValor());
                if (!mmActive) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_MM_RESELLER_ID);
                    mmActive = param != null && !StringUtils.isBlank(param.getValor());
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLEAR_PASS_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    clearpass = true;
                    clearPassBean = (ClearPassBean) ContextLoader.getCurrentWebApplicationContext()
                            .getBean(Constantes.ContextObjectName.CLEAR_PASS_BEAN);
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLEAR_PASS_ELIMINAR_ENDPOINT);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        try {
                            codPaqueteEndPoint = Long.parseLong(param.getValor());
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_MOVIL_WSDL);
                aireActive = param != null && !StringUtils.isBlank(param.getValor());

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_EXTERNAL_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    externalKrillURL = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null) {
                    urlServiciosExternos = param.getValor();
                    if (StringUtils.isBlank(urlServiciosExternos)) {
                        urlServiciosExternos = "/gossresources/FacadeServlet?GetConn=jdbc.1";
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TVPLUS_PKGS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    tvplusActivo = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTRAR_ATRIBUTOS_CLIENTES);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    String[] values = StringUtils.split(StringUtils.trim(param.getValor()), ",");
                    if (values != null && values.length > 0) {
                        Map<Long, ClienteAtributoCCDTO> mapCliAttr = new HashMap<>();
                        clienteDTO.setAtributos(new ArrayList<ClienteAtributoCCDTO>());
                        for (ClienteAtributoCCDTO a : clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO(clienteDTO))) {
                            mapCliAttr.put(a.getAtributo().getId(), a);
                        }

                        String[] v = null;
                        for (String sid : values) {
                            try {
                                v = StringUtils.split(sid, "#");
                                if (v.length > 0 && mapCliAttr.containsKey(Long.valueOf(v[0]))) {
                                    ClienteAtributoCCDTO a = mapCliAttr.get(Long.valueOf(v[0]));
                                    a.setStyleTitle("");
                                    a.setStyleValue("");
                                    clienteDTO.getAtributos().add(a);

                                    String[] colores = null;
                                    if (v.length > 1) {
                                        colores = StringUtils.split(v[1], ";");
                                    } else {
                                        colores = new String[0];
                                    }

                                    if (colores != null) {
                                        switch (colores.length) {
                                            case 1:
                                                a.setStyleValue("color: #" + colores[0]);
                                                break;
                                            case 2:
                                                a.setStyleTitle("color: #" + colores[0]);
                                                a.setStyleValue("color: #" + colores[1]);
                                                break;
                                        }
                                    }

                                }
                            } catch (Exception ex) {
                            }
                        }
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTAR_OBSERVACIONES_CLIENTES);
                showObs = (param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(StringUtils.trim(param.getValor())));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HTTP_CLIENT_TIMEOUT);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    try {
                        timeOut = Integer.parseInt(param.getValor());
                    } catch (Exception ex) {
                        timeOut = 30000;
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTAR_CAMPO_CLASIFICACION_CLIENTES);
                if (param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(StringUtils.trim(param.getValor()))) {
                    fieldNameCalsificacion = UtilsMessagesEnum.instance
                            .getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_CLASIFICACION));
                }
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_CLIENTES_ABRIR_SECCIONES);
                showAll = param != null && "1".equals(StringUtils.trim(param.getValor()));
                showActives = param != null && "2".equals(StringUtils.trim(param.getValor()));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX);
                if (param != null && !StringUtils.isBlank(param.getValor()) && StringUtils.equalsIgnoreCase("1", param.getValor().trim())) {
                    clienteDTO.setActiveFelix(Boolean.TRUE);
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CONN_SFVIEW);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlConnSafeView = param.getValor();
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_OPERACION_ANULAR_BAJA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    txtAnularBaja = param.getValor();
                } else {
                    txtAnularBaja = UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.clientes.servicios.abonados.op.anular_baja");
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EDITAR_ABONADO_CCS_OBSERVACIONES_CLIENTE);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    showStyleObsCliente = StringUtils.trim(param.getValor());
                } else {
                    showStyleObsCliente = "styleObservacionesCliente";
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPTV_CONN);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    iptvActivo = GosPermisosEnum.tienePermiso(GosPermisosEnum.IPTV_ALTA)
                            || GosPermisosEnum.tienePermiso(GosPermisosEnum.IPTV_ACTUALIZAR)
                            || GosPermisosEnum.tienePermiso(GosPermisosEnum.IPTV_ELIMINAR);
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE);
                sageActivo = param != null && !StringUtils.isBlank(param.getValor());

                idCalix = null;
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_CALIX);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    Long codLocalidad = null;
                    if (clienteDTO.getDirecciones() != null) {
                        for (DireccionClienteCCDTO dir : clienteDTO.getDirecciones()) {
                            if (dir.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor()) {
                                codLocalidad = dir.getDireccion().getLocalidad().getId();
                                break;
                            }
                        }
                    }
                    List<CalixPRDTO> calist = calixPRBusiness.findByLocalidad(codLocalidad);
                    if (calist != null && !calist.isEmpty()) {
                        idCalix = String.valueOf(calist.get(0).getId());
                    }

                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_KWS_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    kwsOn = true;
                } else {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        kwsOn = true;
                    }
                }

                if (iptvActivo) {
                    List<IPTVPRDTO> listIptv = iptvPRBusiness.find(new IPTVPRDTO(null));
                    if (listIptv != null) {
                        listCodServiciosIptv = new ArrayList<>();
                        for (IPTVPRDTO i : listIptv) {
                            listCodServiciosIptv.add(i.getCodServicio());
                        }
                    }
                }

                CarteraCODTO cfiltro = new CarteraCODTO();
                cfiltro.setCodCliente(clienteDTO.getCodCliente());
                Double deuda = carteraCOBusiness.deudaTotalCliente(cfiltro);

                cfiltro = null;
                if (deuda != null && deuda.doubleValue() > 0) {
                    clienteDTO.setDeuda(deuda);
                } else {
                    if (deuda != null && deuda.doubleValue() < 0) {
                        clienteDTO.setCantidadAFavor(Math.abs(deuda));
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_CLIENTES_NO_CARGAR_HIJOS);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    ClienteCCDTO padre = new ClienteCCDTO();
                    padre.setCodClienteP(clienteDTO.getId());
                    clientesHijos = clienteCCBusiness.obtenerClientesHijos(padre);
                    padre = null;
                }

                List<AbonadosCCDTO> entityList = getSubscriberByCustomer(clienteDTO);

                if (entityList != null && !entityList.isEmpty()) {
                    list = loadExtraDataSubscriber(entityList);
                } else {
                    list = new ArrayList<>();
                }

                initAbonados();

                fincidencias = new IncidenciasSPDTO();
                fincidencias.setCliente(clienteDTO);

                Long result = incidenciasSPBusiness.tieneIncidencias(fincidencias);
                if (result != null && result.longValue() > 0) {
                    clienteDTO.setTieneIncidencias(Boolean.TRUE);
                    result = incidenciasSPBusiness.tieneIncidenciasPendientes(fincidencias);
                    clienteDTO.setTieneIncidenciasPendientes(result != null && result.longValue() > 0);
                } else {
                    clienteDTO.setTieneIncidencias(Boolean.FALSE);
                    clienteDTO.setTieneIncidenciasPendientes(Boolean.FALSE);
                }
                fincidencias = null;

                // obtener facturas
                ViewFacturaBIDTO filtroDTO = new ViewFacturaBIDTO();
                filtroDTO.setCodCliente(clienteDTO.getId());
                filtroDTO.setMax(3);
                clienteDTO.setFacturas(viewFacturaBIBusiness.findFacturasByCliente(filtroDTO));
                filtroDTO = null;

                clienteDTO.setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(clienteDTO.getId())) >= 1);
                mostrarBloqueo = false;
                clienteBloqueado = new ClienteBloqueoCCDTO();
                clienteBloqueado.setCodTipoBloqueo(2l);
                tiposBloqueos = new ArrayList<SelectItem>();
                tiposBloqueos.add(
                        new SelectItem(1l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEO_TIPO_BLQ + "1")));
                tiposBloqueos.add(
                        new SelectItem(2l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEO_TIPO_BLQ + "2")));
                // tiposBloqueos.add(new SelectItem(2l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEO_TIPO_BLQ+
                // "3")));

                nextCliente = clienteCCBusiness.siguienteCliente(clienteDTO);
                prevCliente = clienteCCBusiness.anteriorCliente(clienteDTO);

                crearMenuCliente();

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.URL_CENTINELA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlCentinela = StringUtils.trim(param.getValor());
                } else {
                    urlCentinela = null;
                }
                mostrarObservacionesAboandos = false;
                param = null;

                // obtener imagen
                List<GestionDocumentalCCDTO> listDoc = gestionDocumentalCCBusiness
                        .find((new GestionDocumentalCCDTO()).setCodClienteObject(clienteDTO.getId()).setNameDoc("cliente.png"));
                if (listDoc != null && !listDoc.isEmpty()) {
                    imgCliente = "/user/clientes/descarga-img.xhtml?idFile=" + String.valueOf(listDoc.get(0).getId());
                } else {
                    imgCliente = "/img/usuario.png";
                }

                if (activarSincronizacionManual) {
                    llamarServiciosSegundoPlano = false;
                } else {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_URL);
                    boolean seaFileActivo = (param != null && !StringUtils.isBlank(param.getValor()));
                    llamarServiciosSegundoPlano =
                            // Servicios que dependen de los abonados para sinc
                            (list != null //
                                    && !list.isEmpty() //
                                    && (radiusActivo //
                                            || !StringUtils.isBlank(xemaActivo) //
                                            || seaFileActivo //
                                            || !StringUtils.isBlank(tvplusActivo) //
                                            || provisionStatus.isActive(ProvisionEnum.GOLIX)//
                                            || provisionStatus.isActive(ProvisionEnum.PTV_MOVIL))) //
                                    // sincronizar siempre
                                    || sageActivo //
                                    || Boolean.TRUE.equals(clienteDTO.getActiveFelix()) //
                                    || aireActive //
                                    || !StringUtils.isBlank(idCalix) //
                                    || kwsOn //
                                    || mmActive;
                }

                if (Boolean.TRUE.equals(clienteDTO.getActiveFelix())) {

                    try {
                        aleaBusiness.configure(clienteDTO);
                        txtFelixConnection = aleaBusiness.connectionID();
                    } catch (RuleException | BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                clienteDTO = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                clienteDTO = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }

        } else {
            // TODO: Pendiente descomentar al resolver el problema con navegación de elementos dentros del paneltab de abonados
            // FacesContext.getCurrentInstance().addMessage(
            // null,
            // new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
            // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_FAIL_LOAD)));
        }

        ajaxMessage = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGA_INTEGRACION_SERVICIOS_AJAX_STATUS);

    }

    private List<AbonadosSClientesDTO> loadExtraDataSubscriber(List<AbonadosCCDTO> listAbonados) throws BusinessException, RuleException {
        List<AbonadosSClientesDTO> listAbonadosSClientes = new ArrayList<>();

        costeTotalCliente = 0d;

        for (AbonadosCCDTO abonadoLoop : listAbonados) {
            AbonadosSClientesDTO abonadosSClientes = AbonadosSClientesDTO.of(abonadoLoop);

            abonadosSClientes.setEnvioSMS(UtilsEnum.instance.esTelefono(abonadosSClientes.getTxtTerminal()));
            abonadosSClientes.setMenu(crearMenuAbonado(abonadosSClientes));
            abonadosSClientes.setCliente(clienteDTO);

            // Servicios vigentes del abonado
            abonadosSClientes.setServicios(abonadoServicioCCBusiness.obtenerServiciosVigentesAbonados(new AbonadoServicioCCDTO(abonadosSClientes)));

            // Suspensiones
            List<AbonadoServicioCCDTO> listSupensiones = abonadoServicioCCBusiness
                    .buscarSuspension(new AbonadoServicioCCDTO(abonadosSClientes).setFecDesdeObject(new Date()));

            if (listSupensiones != null && !listSupensiones.isEmpty()) {
                abonadosSClientes.setSuspendido(true);
                Date hoy = new Date();
                for (AbonadoServicioCCDTO suspensionLoop : listSupensiones) {
                    if (UtilsEnum.instance.compararFechas(hoy, suspensionLoop.getFecDesde()) >= 0
                            && (suspensionLoop.getFecHasta() == null || UtilsEnum.instance.compararFechas(hoy, suspensionLoop.getFecHasta()) <= 0)) {
                        suspensionLoop.setFecDesde(null);
                        break;
                    } else {
                        if (abonadosSClientes.getFechaSuspension() == null) {
                            abonadosSClientes.setFechaSuspension(suspensionLoop.getFecDesde());
                        } else {
                            if (UtilsEnum.instance.compararFechas(suspensionLoop.getFecDesde(), abonadosSClientes.getFechaSuspension()) <= 0) {
                                abonadosSClientes.setFechaSuspension(suspensionLoop.getFecDesde());
                            }
                        }
                    }
                }
            }

            calcularCosteTotalAbonado(abonadosSClientes);

            actualizarCosteTotalCliente(abonadosSClientes);

            generarDescripcionAbonado(abonadosSClientes);

            // Xema url vincular
            if (!StringUtils.isBlank(urlXemaAlta)) {
                abonadosSClientes.setXemaVincular(urlXemaAlta + clienteDTO.getId() + "&codSec=" + abonadosSClientes.getCodSec() + "&codAbonado="
                        + abonadosSClientes.getId() + "&codContrato=new");
            }

            // Xema url baja
            if (!StringUtils.isBlank(urlXemaBaja)) {
                abonadosSClientes.setXemaDesvincular(urlXemaBaja + clienteDTO.getId() + "&codContrato=new");
            }

            // IPTV indicador activo
            if (listCodServiciosIptv != null && !listCodServiciosIptv.isEmpty()) {
                abonadosSClientes.setIptvExiste(iptvIntegrationBusiness.existsUser(new IPTVIntegrationDTO(abonadosSClientes.getTxtTerminal())));
                abonadosSClientes.setIptvActivo(false);
                if (abonadosSClientes.getServicios() != null) {
                    for (AbonadoServicioCCDTO as : abonadosSClientes.getServicios()) {
                        if (listCodServiciosIptv.contains(as.getServicio().getId())) {
                            abonadosSClientes.setIptvActivo(true);
                            break;
                        }
                    }
                }
            }

            // Atributos
            ParamGSDTO mostrarAtributosAbonados = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTRAR_ATRIBUTOS_ABONADOS);
            if (mostrarAtributosAbonados != null && !StringUtils.isBlank(mostrarAtributosAbonados.getValor())) {
                String[] values = StringUtils.split(StringUtils.trim(mostrarAtributosAbonados.getValor()), ",");
                if (values != null && values.length > 0) {
                    Map<Long, AbonadoAtributoCCDTO> mapAboAttr = new HashMap<>();
                    abonadosSClientes.setAtributos(new ArrayList<>());

                    for (AbonadoAtributoCCDTO a : abonadoAtributoCCBusiness.obtenerAtributosAbonado(new AbonadoAtributoCCDTO(abonadosSClientes))) {
                        mapAboAttr.put(a.getAtributo().getId(), a);
                    }

                    String[] v = null;
                    for (String sid : values) {
                        try {
                            v = StringUtils.split(sid, "#");
                            if (v.length > 0 && mapAboAttr.containsKey(Long.valueOf(v[0]))) {
                                AbonadoAtributoCCDTO a = mapAboAttr.get(Long.valueOf(v[0]));
                                a.setStyleTitle("");
                                a.setStyleValue("");
                                abonadosSClientes.getAtributos().add(a);

                                String[] colores = null;
                                if (v.length > 1) {
                                    colores = StringUtils.split(v[1], ";");
                                } else {
                                    colores = new String[0];
                                }

                                if (colores != null) {
                                    switch (colores.length) {
                                        case 1:
                                            a.setStyleValue("color: #" + colores[0]);
                                            break;
                                        case 2:
                                            a.setStyleTitle("color: #" + colores[0]);
                                            a.setStyleValue("color: #" + colores[1]);
                                            break;
                                    }
                                }
                            }
                        } catch (Exception ex) {
                        }
                    }
                }
            }

            // Descuentos tarifarios
            ParamGSDTO mostrarDescuentosTarifariosAbonado = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTAR_DESCUENTOS_TARIFARIOS_ABONADO);
            if (mostrarDescuentosTarifariosAbonado != null && !StringUtils.isBlank(mostrarDescuentosTarifariosAbonado.getValor())
                    && "1".equalsIgnoreCase(StringUtils.trim(mostrarDescuentosTarifariosAbonado.getValor()))) {
                abonadosSClientes.setDescuentosTarifarios(abonadosCCBusiness.descuentosAbonado(abonadosSClientes));
            }

            // Penalizaciones
            List<PenalizacionAbonadoCCDTO> penalizaciones = penalizacionAbonadoCCBusiness
                    .find(new PenalizacionAbonadoCCDTO(abonadosSClientes.getId()));
            if (penalizaciones != null && !penalizaciones.isEmpty()) {
                PenalizacionAbonadoCCDTO p = penalizaciones.get(0);
                if (UtilsEnum.instance.compararFechas(new Date(), penalizacionAbonadoCCBusiness.calcularFechaFinPenalizacion(p)) <= 0) {
                    abonadosSClientes.setPenalizacion(p);
                    abonadosSClientes.getPenalizacion().setCodCliente(clienteDTO.getId());
                    abonadosSClientes.getPenalizacion().getPenalizacion().setNumImporte(
                            penalizacionAbonadoCCBusiness.calcularImportePenalizacion(abonadosSClientes.getPenalizacion(), new Date()));
                }
            }

            // Motivo de baja
            if (abonadosSClientes.getFecBaja() != null) {
                AbonadoObsCCDTO abFiltro = new AbonadoObsCCDTO();
                abFiltro.setAbonado(new AbonadosCCDTO(abonadosSClientes.getId()));
                abFiltro.setCodSec(0l);

                List<AbonadoObsCCDTO> listObs = abonadoObsCCBusiness.find(abFiltro);
                if (!listObs.isEmpty()) {
                    abonadosSClientes.setAbonadoObs(listObs.get(0));
                }
            }

            // Provisiones
            if (abonadosSClientes.getCodProvision() != null) {
                if (abonadosSClientes.getCodProvision() == ProvisionEnum.GOLIX.getValue()) {
                    AbonadoGolixCCDTO abonadoGolix = new AbonadoGolixCCDTO();
                    abonadoGolix.setAbonado(abonadosSClientes);
                    abonadosSClientes.setAbonadoGolix(abonadoGolixCCBusiness.findById(abonadoGolix));
                }

                if (abonadosSClientes.getCodProvision() == ProvisionEnum.GOLIX_VOIP.getValue()) {
                    AbonadoGolixVoipCCDTO abonadoGolixVoip = new AbonadoGolixVoipCCDTO();
                    abonadoGolixVoip.setAbonado(abonadosSClientes);
                    abonadosSClientes.setAbonadoGolixVoip(abonadoGolixVoipCCBusiness.findById(abonadoGolixVoip));
                }
            }

            listAbonadosSClientes.add(abonadosSClientes);
        }

        return listAbonadosSClientes;
    }

    private void calcularCosteTotalAbonado(AbonadosSClientesDTO abonadosSClientes) throws BusinessException {
        abonadosSClientes.setImpPrecio(abonadosCCBusiness.costeTotalPaqueteContratado(abonadosSClientes, costeTotalPaqueteContratadoConsulta));
    }

    private void actualizarCosteTotalCliente(AbonadosSClientesDTO abonadosSClientes) {
        if (costeTotalCliente != null && abonadosSClientes.getFecBaja() == null && abonadosSClientes.getImpPrecio() != null
                && (!abonadosSClientes.isSuspendido() || abonadosSClientes.isSuspendido() && abonadosSClientes.getFechaSuspension() != null)) {
            costeTotalCliente = costeTotalCliente + abonadosSClientes.getImpPrecio();
        }
    }

    private List<AbonadosCCDTO> getSubscriberByCustomer(ClienteCCDTO customer) throws RuleException, BusinessException {
        long maxValue = DEFAULT_MAX_SUBSCRIBER;
        final AbonadosCCDTO filterByCustomer = new AbonadosCCDTO().setClienteObject(new ClienteCCDTO(customer.getId()));

        ParamGSDTO maxSubscriberForCustomer = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MAX_SUBSCRIBER_4_CUSTOMER);

        if (maxSubscriberForCustomer != null && !StringUtils.isBlank(maxSubscriberForCustomer.getValor())) {
            try {
                maxValue = Long.valueOf(maxSubscriberForCustomer.getValor().trim());
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }

        Long countSubscriber = abonadosCCBusiness.countSubscriberByCustomer(filterByCustomer);
        if (countSubscriber.longValue() > maxValue) {
            customerWithTooManySubscriber = true;
            costeTotalCliente = null;
            return Collections.emptyList();
        }

        return abonadosCCBusiness.find(filterByCustomer);
    }

    private void generarDescripcionAbonado(AbonadosSClientesDTO item) {
        DecimalNumberConverter dnc = new DecimalNumberConverter();

        item.setDescription(item.getTxtTerminal());
        if (item.getPaquete() != null && item.getPaquete().getId() != null && !StringUtils.isBlank(item.getPaquete().getName())) {
            item.setDescription(
                    item.getDescription() + " - " + item.getPaquete().getName() + " (" + dnc.getAsString(null, null, item.getImpPrecio()) + "€)");
        }

        if (item.getFecInstalacion() == null) {
            item.setDescription(item.getDescription() + " - "
                    + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ABONADO_NO_INSTALADO));
        }

        item.setDescription(StringUtils.replace(StringUtils.replace(StringUtils.replace(item.getDescription(), "<", ""), ">", ""), "&", ""));
    }

    /**
     * @return the imgCliente
     */
    public final String getImgCliente() throws IOException {
        return imgCliente;
    }

    /**
     * @param xemaActivo
     * @param abonadoXemaServiceName
     * @throws Exception
     * @throws IOException
     * @throws ClientProtocolException
     * @throws SAXException
     * @throws ParserConfigurationException
     */
    private Map<Long, String> obtenerDatosRefAleaXema() throws Exception {
        // abonadoXemaServiceName
        String url = xemaActivo + String.valueOf(clienteDTO.getId());
        HttpClient httpclient = null;
        HttpEntity entity = null;

        Map<Long, String> map = new HashMap<Long, String>();

        if (StringUtils.startsWithIgnoreCase(url, "https")) {
            httpclient = UtilsEnum.instance.createHTTPSSLClient();
        } else {
            httpclient = new DefaultHttpClient();
        }
        HttpConnectionParams.setSoTimeout(httpclient.getParams(), timeOut);
        HttpConnectionParams.setConnectionTimeout(httpclient.getParams(), timeOut);
        // Get hold of the response entity
        entity = httpclient.execute(new HttpGet(url)).getEntity();

        if (entity != null) {
            BufferedReader rd = new BufferedReader(new InputStreamReader(entity.getContent()));
            StringBuilder contenido = new StringBuilder();
            String linea = null;
            while ((linea = rd.readLine()) != null) {
                contenido.append(linea);
            }
            linea = null;

            logger.info("Contenido Xema (" + String.valueOf(clienteDTO.getId()) + "):" + contenido.toString());

            if (!StringUtils.isBlank(contenido)) {
                Document doc = null;
                Node node = null;
                doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(contenido.toString().getBytes()));
                NodeList list = doc.getDocumentElement().getElementsByTagName("elemento");
                NodeList auxList = null;
                if (list != null && list.getLength() > 0) {
                    for (int i = 0, max = list.getLength(); i < max; i++) {
                        node = list.item(i);
                        auxList = node.getChildNodes();
                        if (auxList != null && auxList.getLength() > 0) {
                            String auxCodAbonado = "";
                            String auxServName = "";
                            for (int j = 0, maxj = auxList.getLength(); j < maxj; j++) {
                                node = auxList.item(j);
                                if (StringUtils.equalsIgnoreCase(StringUtils.trim(node.getNodeName()), "nombre")) {
                                    auxServName = node.getTextContent();
                                } else {
                                    auxCodAbonado = node.getTextContent();
                                }
                            }
                            try {
                                map.put(Long.parseLong(auxCodAbonado), auxServName);
                            } catch (Exception ex) {
                                logger.error("Faltan codigo de abonado en la respuesta de gosresources");
                                logger.error(ex.getMessage(), ex);
                            }
                        }
                    }
                }
            }
        }
        return map;
    }

    /**
     * @throws BusinessException
     */
    private void crearMenuCliente() throws BusinessException {

        DefaultMenuItem mitem = null;
        ParamGSDTO param = null;

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.CONSULTA_CLIENTE)) {
            StringBuilder sbuild = null;
            Boolean habilitadaFirmaContrato = (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO) != null);
            String pagina;

            if (habilitadaFirmaContrato) {
                pagina = "/user/clientes/contrato.xhtml?";
            } else {
                pagina = "/user/clientes/descarga-cliente.xhtml?";
            }

            for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_OPERACION_KEY.getKey() + String.valueOf(x));
                if (param != null) {
                    mitem = new DefaultMenuItem(
                            StringUtils.replace(StringUtils.trim(param.getValor()), "%COD_CLIENTE%", String.valueOf(clienteDTO.getId())));

                    if (!habilitadaFirmaContrato && param.getItipo() != null && param.getItipo().intValue() == 2) {
                        String name = StringUtils.replace(StringUtils.trim(param.getValor()), "%COD_CLIENTE%", String.valueOf(clienteDTO.getId()));
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_OPERACION_VALUE.getKey() + String.valueOf(x));
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            sbuild = new StringBuilder();
                            sbuild.append(StaticRed.INFORMES_DESCARGA).append(StaticRed.HTTP_STATIC_REDIRECT);
                            sbuild.append(param.getValor()).append("&COD_CLIENTE=").append(String.valueOf(clienteDTO.getId()));
                            if (!StringUtils.contains(param.getValor(), "name=")) {
                                try {
                                    sbuild.append("&name=").append(URLEncoder.encode(name, "UTF-8")).append(".pdf");
                                } catch (UnsupportedEncodingException e) {
                                    logger.error(e.getMessage(), e);
                                }
                            }
                            mitem.setUrl(sbuild.toString());
                        } else {
                            mitem = null;
                        }
                    } else {
                        sbuild = new StringBuilder(pagina);
                        sbuild.append(AttributeEnum.ID.name().toLowerCase()).append("=").append(String.valueOf(clienteDTO.getId()))

                                .append("&").append(AttributeEnum.COD_SEC.name().toLowerCase()).append("=")
                                .append(String.valueOf(clienteDTO.getCodSec()))

                                .append("&").append(AttributeEnum.KEY.name().toLowerCase()).append("=")
                                .append(FinalParamGSEnum.CLI_OPERACION_VALUE.getKey()).append(String.valueOf(x))

                                .append("&").append(AttributeEnum.NAME.name().toLowerCase()).append("=")
                                .append(StringUtils.replace(
                                        StringUtils.replace(StringUtils.trim(param.getValor()), "%COD_CLIENTE%", String.valueOf(clienteDTO.getId())),
                                        " ", "_"))
                                .append(".pdf");

                        mitem.setUrl(sbuild.toString());
                    }

                    if (mitem != null) {
                        mitem.setTarget("_blank");
                        if (menucliente == null) {
                            menucliente = new DefaultMenuModel();
                        }
                        menucliente.addElement(mitem);
                    }
                    /*
                     * <p:menuitem value="#{item.label}" url="/user/clientes/descarga-cliente.xhtml?id=#{cc.attrs.bean.id}&amp;key=#{item.value}"
                     * rendered="#{sec:areAllGranted('CONSULTA_CLIENTE')  and cc.attrs.mostrarContrato }" target="_blank"> </p:menuitem>
                     */
                } else {
                    break;
                }
            }
        }
    }

    /**
     * @throws BusinessException
     */
    private MenuModel crearMenuAbonado(AbonadosCCDTO ab) throws BusinessException {

        MenuModel menuAbonado = null;
        DefaultMenuItem mitem = null;

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.CONSULTA_CLIENTE)) {
            ParamGSDTO param = null;
            String pagina;

            if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO) != null) {
                pagina = "/user/clientes/contrato.xhtml?";
            } else {
                pagina = "/user/clientes/descarga-cliente.xhtml?";
            }

            for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABN_OPERACION_KEY.getKey() + String.valueOf(x));
                if (param != null) {
                    mitem = new DefaultMenuItem(StringUtils.trim(param.getValor()));

                    mitem.setUrl(pagina + AttributeEnum.ID.name().toLowerCase() + "=" + String.valueOf(clienteDTO.getId()) + "&"
                            + AttributeEnum.COD_SEC.name().toLowerCase() + "=" + String.valueOf(clienteDTO.getCodSec()) + "&abId="
                            + String.valueOf(ab.getId()) + "&abSeq=" + String.valueOf(ab.getCodSec()) + "&key="
                            + FinalParamGSEnum.ABN_OPERACION_VALUE.getKey() + String.valueOf(x) + "&" + AttributeEnum.NAME.name().toLowerCase() + "="
                            + StringUtils.replace(StringUtils.trim(param.getValor()), " ", "_") + ".pdf");
                    mitem.setTarget("_blank");

                    if (menuAbonado == null) {
                        menuAbonado = new DefaultMenuModel();
                    }
                    menuAbonado.addElement(mitem);
                    /*
                     * <p:menuitem value="#{item.label}" url="/user/clientes/descarga-cliente.xhtml?id=#{cc.attrs.bean.id}&amp;key=#{item.value}"
                     * rendered="#{sec:areAllGranted('CONSULTA_CLIENTE')  and cc.attrs.mostrarContrato }" target="_blank"> </p:menuitem>
                     */
                } else {
                    break;
                }
            }
        }
        return menuAbonado;
    }

    public ClienteCCDTO processRequest() {
        ClienteCCDTO ele = null;
        String successMsg = JSFUtils.instance.getParameter(AttributeEnum.SUCCESS.name().toLowerCase());
        if (StringUtils.isNotBlank(successMsg)) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        }

        String sId = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

        if (!StringUtils.isBlank(sId)) {
            try {
                ele = new ClienteCCDTO();
                ele.setId(Long.parseLong(sId));
            } catch (Exception ex) {
                logger.warn(ex);
                ele = null;
            }
        }
        return ele;
    }

    private void initAbonados() {
        String sId = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        /*
         * if (!StringUtils.isBlank(sId)) { filtro = sId; filtrarAbonados(); } else { servicios = list; }
         */
        servicios = list;
        if (!showAll && !showActives) {
            int x = 0;
            if (servicios != null && !servicios.isEmpty()) {
                for (AbonadosCCDTO item : servicios) {
                    if (StringUtils.containsIgnoreCase(item.getTxtTerminal(), sId)) {
                        break;
                    } else {
                        x++;
                    }
                }
            }
            activeIndex = String.valueOf(x);
        } else {
            if (servicios != null && !servicios.isEmpty()) {
                activeIndex = "0";
                StringBuilder sbuild = new StringBuilder("0");
                for (int i = 1, max = servicios.size(); i < max; i++) {
                    if (!showActives || servicios.get(i).getFecBaja() == null)
                        sbuild.append(",").append(String.valueOf(i));
                }
                activeIndex = sbuild.toString();
            }
        }
    }

    public void filtrarAbonados() {

        if (customerWithTooManySubscriber && StringUtils.isNotBlank(filtro)) {
            try {
                String token = UtilsEnum.instance.comodinUnico(UtilsEnum.instance.settingFilter(filtro, 1));
                AbonadosCCDTO subscriberFilter = new AbonadosCCDTO().setClienteObject(new ClienteCCDTO(clienteDTO.getId()));
                subscriberFilter.setTxtTerminal(token);
                subscriberFilter.setTxtAlias(token);
                subscriberFilter.setTxtObservaciones(token);

                List<AbonadosCCDTO> entityList = abonadosCCBusiness.searchByCustomerAndTxtTerminal(subscriberFilter);
                if (entityList != null && !entityList.isEmpty()) {
                    servicios = loadExtraDataSubscriber(entityList);

                    if (entityList.size() >= IAbonadosCCBusiness.LIMIT_SEARCH_BY_CUSTOMER - 1) {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LIMIT_SEARCH)));
                    }
                } else {
                    servicios = new ArrayList<>();
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            servicios = new ArrayList<>();
            if (list != null) {
                for (AbonadosSClientesDTO dto : list) {
                    if (incluirRegistro(dto)) {
                        servicios.add(dto);
                    }
                }
            }
        }
    }

    private boolean incluirRegistro(AbonadosCCDTO dto) {
        boolean valid = false;
        String cadena = filtro != null ? filtro : "";
        valid = StringUtils.containsIgnoreCase(dto.getTxtAlias(), cadena) || StringUtils.containsIgnoreCase(dto.getTxtTerminal(), cadena)
                || StringUtils.containsIgnoreCase(dirConverter.getAsString(FacesContext.getCurrentInstance(), null, dto.getDireccion()), cadena);
        return valid;
    }

    private void statusProvisionGolix(AbonadosSClientesDTO abonadosSClientes) {
        if (abonadosSClientes.getCodProvision() != null && abonadosSClientes.getCodProvision() == ProvisionEnum.GOLIX.getValue()
                && provisionStatus.isActive(ProvisionEnum.GOLIX)) {
            try {
                abonadosSClientes.setGolixProvisionStatus(golixBusiness.provisionStatus(golixBusiness.generarIdExterno(abonadosSClientes)));
                abonadosSClientes.setGolixDeviceConfiguration(golixBusiness.deviceConfiguration(golixBusiness.generarIdExterno(abonadosSClientes)));
                abonadosSClientes.setGolixCliente(golixBusiness.buscarCliente(golixBusiness.generarIdExterno(abonadosSClientes)));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    private void statusProvisionPtvMovil(AbonadosSClientesDTO abonadosSClientes) {
        if (abonadosSClientes.getCodProvision() != null && abonadosSClientes.getCodProvision() == ProvisionEnum.PTV_MOVIL.getValue()
                && provisionStatus.isActive(ProvisionEnum.PTV_MOVIL)) {
            try {
                Optional<Linea> optionalLinea = pTVMovilBusiness.advancedFind(abonadosSClientes.getTxtTerminal());
                if (optionalLinea.isPresent() && StringUtils.isNotBlank(optionalLinea.get().getTelf()))
                    abonadosSClientes.setPtvMovilLinea(optionalLinea.get());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
    }

    public void loadServicesGolix() {
        for (AbonadosSClientesDTO item : list) {
            statusProvisionGolix(item);
        }
    }

    public void loadServices() {
        ajaxMessage = "";
        ParamGSDTO param = null;
        boolean tvplusAllPackage = false;
        List<Long> tvplusPackage = null;
        Map<String, WrapperDTO<LineaTelefonicaDTO, Boolean>> mmLineasMap = null;

        setUpIntegrationInfo();

        // if alea xema activo
        Map<Long, String> abonadoXemaServiceName = null;
        if (StringUtils.isBlank((String) JSFUtils.instance.getSessionAttribute(AttributeEnum.ERROR_ALEA.name()))) {
            try {
                if (!StringUtils.isBlank(xemaActivo)) {
                    abonadoXemaServiceName = obtenerDatosRefAleaXema();
                }

            } catch (Exception ex) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CONEXION_ALEA_XEMA)));

                JSFUtils.instance.setSessionAttribute(AttributeEnum.ERROR_ALEA.name(), "y");
                logger.error(ex.getMessage(), ex);
            }
        }

        if (aireActive) {
            try {
                ClienteCCDTO c = aireBusiness.buscarCliente(clienteDTO);
                existAire = c != null && !StringUtils.isBlank(c.getTxtIndfiscal());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }

        if (mmActive) {
            try {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MASMOVIL_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    Optional<AccountRow> customer = masMovilCommunityBusiness.findCustomer(clienteDTO);
                    if (customer.isPresent()) {
                        mmExists = true;

                        List<AssetListRows> assertListRowsList = masMovilCommunityBusiness.getAssetHierarchy(customer.get().getId());

                        mmLineasMap = new HashMap<>();

                        for (AssetListRows assetListRows : assertListRowsList) {
                            LineaTelefonicaDTO item = new LineaTelefonicaDTO();

                            item.setTelefono(assetListRows.getPhone());
                            item.setEstado(assetListRows.getStatus());
                            item.setSiglaTarifa(assetListRows.getProductName());

                            mmLineasMap.put(item.getTelefono(), new WrapperDTO<>(item, Boolean.FALSE));
                        }
                    }
                } else {
                    List<ClienteTelfoniaDTO> mmlist = masMovilBusiness.findCustomer(clienteDTO);
                    if (mmlist != null && !mmlist.isEmpty()) {
                        ClienteTelfoniaDTO c = mmlist.get(0);
                        mmRefCliente = c.getReferencia();
                        mmExists = true;
                        List<LineaTelefonicaDTO> lineas = masMovilBusiness.lineas(c.getReferencia());
                        if (lineas != null && !lineas.isEmpty()) {
                            mmLineasMap = new HashMap<>();
                            for (LineaTelefonicaDTO item : lineas) {
                                mmLineasMap.put(item.getTelefono(), new WrapperDTO<>(item, Boolean.FALSE));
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

        if (!StringUtils.isBlank(tvplusActivo)) {
            if (StringUtils.equals("*", tvplusActivo)) {
                tvplusAllPackage = true;
            } else {
                tvplusPackage = new ArrayList<>(5);
                String[] list = StringUtils.split(tvplusActivo, ",");
                if (list != null) {
                    for (String aux : list) {
                        try {
                            tvplusPackage.add(Long.parseLong(StringUtils.trim(aux)));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }
        }

        CustomerDTO felix = null;
        AbonadoArticuloCCDTO filtroONT = null;
        if (Boolean.TRUE.equals(clienteDTO.getActiveFelix())) {
            try {
                felix = aleaBusiness.obtenerCliente(String.valueOf(clienteDTO.getId()));
                if (felix != null && felix.getId() != null) {
                    idFelix = StringUtils.substringAfterLast(felix.getId(), "/");
                    clienteVinculadoEnFelix = true;
                    ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONT);
                    if (p != null && !StringUtils.isBlank(p.getValor())) {
                        filtroONT = new AbonadoArticuloCCDTO();
                        filtroONT.setAbonado(new AbonadosCCDTO());
                        filtroONT.getAbonado().setCliente(clienteDTO);
                        filtroONT.setArticulosAFiltrar(new ArrayList<>());
                        for (String s : StringUtils.split(p.getValor(), ",")) {
                            try {
                                filtroONT.getArticulosAFiltrar().add(Long.parseLong(s));
                            } catch (Exception ex) {
                            }
                        }
                    }

                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }

        // CALIX
        Map<String, GPONONTDTO> ontCalix = null;
        if (!StringUtils.isBlank(idCalix)) {
            try {
                calixActivo = false;
                List<GPONONTDTO> listont = restCalixBusiness.obtenerONT(idCalix, String.valueOf(clienteDTO.getId()));
                if (listont != null && !listont.isEmpty()) {
                    calixActivo = true;
                    ontCalix = new HashMap<>();
                    for (GPONONTDTO o : listont) {
                        ontCalix.put(o.getSerial(), o);
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
        // END CALIX

        // KRILL
        Map<String, KrillCPEDTO> ontKrill = null;
        Map<String, KrillCPEDTO> ontPotsesKrill = null;
        try {
            if (existeKrill()) {
                param = null;
                KrillCustomerDTO kdto = null;
                krillActivo = false;
                kdto = krillBusiness.readCustomer(String.valueOf(clienteDTO.getId()));
                if (kdto != null) {
                    krillActivo = true;
                    ontKrill = new HashMap<>();
                    ontPotsesKrill = new HashMap<>();
                    if (kdto.getCpes() != null && !kdto.getCpes().isEmpty()) {
                        for (KrillCPEDTO cpe : kdto.getCpes()) {
                            if (!StringUtils.isBlank(cpe.getCpe().getSn())) {
                                ontKrill.put(cpe.getCpe().getSn().toUpperCase(), cpe);
                            } else {
                                if (!StringUtils.isBlank(cpe.getCpe().getMac())) {
                                    ontKrill.put(cpe.getCpe().getMac().toUpperCase(), cpe);
                                }
                            }
                            if (cpe.getPotses() != null && !cpe.getPotses().isEmpty()) {
                                for (PotsDTO pot : cpe.getPotses()) {
                                    if (!StringUtils.isBlank(pot.getCli())) {
                                        ontPotsesKrill.put(pot.getCli(), cpe);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        // END KRILL

        if (list != null //
                && !list.isEmpty() //
                && (radiusActivo //
                        || !StringUtils.isBlank(xemaActivo) //
                        || Boolean.TRUE.equals(clienteDTO.getActiveFelix())//
                        || Boolean.TRUE.equals(existAire) //
                        || calixActivo //
                        || krillActivo //
                        || !StringUtils.isBlank(tvplusActivo) //
                        || mmActive //
                        || provisionStatus.isActive(ProvisionEnum.GOLIX) //
                        || provisionStatus.isActive(ProvisionEnum.PTV_MOVIL))) {

            RadiusDTO rdto = null;
            Map<String, ProductPackageGroupDTO> cachep = new HashMap<>();
            List<AbonadoAtributoCCDTO> atributos = null;
            AbonadoAtributoCCDTO contrato = null;
            AbonadoAtributoCCDTO portabilidadEnCurso = null;
            List<LineaTelefonicaDTO> listTelef = null;
            LineaTelefonicaDTO linea = null;

            for (AbonadosSClientesDTO item : list) {

                statusProvisionGolix(item);

                statusProvisionPtvMovil(item);

                if (radiusActivo) {
                    try {
                        /*
                         * No hacemos la búsqueda del atributo en los atributos del objeto item porque ahí sólo están los atributos que se muestra en
                         * pantalla, si no se muestra en patalla no estarán
                         */
                        AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                                .findById(new AbonadoAtributoCCDTO(item, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

                        if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getName())) {
                            rdto = new RadiusDTO();
                            rdto.setUsername(abonadoAtributo.getName());

                            item.setRadius(radiusBusiness.existe(rdto));

                            if (Boolean.TRUE.equals(item.getRadius())) {
                                item.setRadiusActive(radiusBusiness.isEnable(rdto));
                            } else {
                                item.setRadiusActive(Boolean.FALSE);
                            }
                        } else {
                            item.setRadius(Boolean.FALSE);
                            item.setRadiusActive(Boolean.FALSE);
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    }
                }

                if (integrationInfo.isZapi()) {
                    try {
                        AbonadoAtributoCCDTO zapiAttr = abonadoAtributoCCBusiness
                                .findById(new AbonadoAtributoCCDTO(item, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_ZAPI_USER)));
                        item.setZapi(zapiAttr != null && StringUtils.isNotBlank(zapiAttr.getValue()));
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    }
                }

                // integración con XEMA
                if (!StringUtils.isBlank(xemaActivo) && abonadoXemaServiceName != null) {
                    if (abonadoXemaServiceName.containsKey(item.getId())) {
                        item.setAleaXemaServiceName(abonadoXemaServiceName.get(item.getId()));
                    }
                }

                if (krillActivo) {
                    try {
                        if (UtilsEnum.instance.esTelefono(item.getTxtTerminal()) && ontPotsesKrill.containsKey(item.getTxtTerminal())) {
                            item.setOntKrill(ontPotsesKrill.get(item.getTxtTerminal()));
                            break;
                        } else {
                            List<AbonadoArticuloCCDTO> articulos = abonadoArticuloCCBusiness.find(new AbonadoArticuloCCDTO().setAbonadoObject(item));
                            if (articulos != null && !articulos.isEmpty()) {
                                String refart = null;
                                for (AbonadoArticuloCCDTO a : articulos) {
                                    refart = a.getRefArticulo().toUpperCase();
                                    if (ontKrill.containsKey(refart)) {
                                        item.setOntKrill(ontKrill.get(refart));
                                        break;
                                    }

                                }
                            }
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    }
                }

                if (calixActivo) {
                    try {
                        List<AbonadoArticuloCCDTO> articulos = abonadoArticuloCCBusiness.find(new AbonadoArticuloCCDTO().setAbonadoObject(item));
                        if (articulos != null && !articulos.isEmpty()) {
                            GPONONTDTO ont = null;
                            for (AbonadoArticuloCCDTO a : articulos) {
                                if (ontCalix.containsKey(a.getRefArticulo())) {
                                    ont = ontCalix.get(a.getRefArticulo());
                                } else {
                                    if (ontCalix.containsKey(a.getNumSerie())) {
                                        ont = ontCalix.get(a.getRefArticulo());
                                    }
                                }
                                if (ont != null) {
                                    // solo uno por abonado;
                                    item.setOntCalix(ont);
                                    break;
                                }
                            }
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    }
                }

                if (Boolean.TRUE.equals(clienteDTO.getActiveFelix()) && filtroONT != null && filtroONT.getArticulosAFiltrar() != null
                        && !filtroONT.getArticulosAFiltrar().isEmpty() && felix != null) {
                    try {
                        item.setFelixActive(Boolean.FALSE);
                        filtroONT.getAbonado().setId(item.getId());
                        List<AbonadoArticuloCCDTO> articulos = abonadoArticuloCCBusiness.obtenerArticulosInstalados(filtroONT);

                        if (articulos != null) {
                            ProductPackageGroupDTO paquete = null;
                            StringBuilder sbuild = null;
                            for (AbonadoArticuloCCDTO art : articulos) {
                                for (String ppg : felix.getProduct_package_groups()) {
                                    paquete = obtenerPaquete(cachep, ppg);
                                    for (ProductPackageDTO prod : paquete.getProduct_packages()) {
                                        if (StringUtils.equalsIgnoreCase(prod.getSerial_number(), art.getRefArticulo())) {
                                            item.setFelixActive(Boolean.TRUE);
                                            item.setPPGID(StringUtils.substringAfterLast(paquete.getId(), "/"));
                                            item.setFelixURLPPG(paquete.getId());
                                            item.setNumeroSerieOnt(prod.getSerial_number());
                                            sbuild = new StringBuilder();
                                            for (ProductPackageDTO ptag : paquete.getProduct_packages()) {
                                                sbuild.append(" ").append(ptag.getTemplate().getLabel()).append(",");
                                            }

                                            item.setFelixTemplate(StringUtils.substringBeforeLast(sbuild.toString(), ","));
                                            item.setOntActiva(paquete.getActive());
                                            sbuild = null;
                                        }
                                    }
                                    if (Boolean.TRUE.equals(item.getFelixActive()))
                                        break;
                                }
                                if (Boolean.TRUE.equals(item.getFelixActive()))
                                    break;
                            }
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                }

                if (mmExists && mmLineasMap != null) {
                    if (UtilsEnum.instance.esTelefono(item.getTxtTerminal())) {
                        item.setActiveMasMovil(true);
                        if (mmLineasMap.containsKey(item.getTxtTerminal())) {
                            WrapperDTO<LineaTelefonicaDTO, Boolean> lin = mmLineasMap.get(item.getTxtTerminal());
                            item.setEnMasMovil(true);
                            item.setTarifaAire(lin.getDto().getSiglaTarifa());
                            item.setEstadoLinea(lin.getDto().getEstado());
                            lin.setValue(Boolean.TRUE);
                        } else {
                            try {
                                atributos = abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(item.getId())));

                                if (atributos != null && !atributos.isEmpty()) {
                                    for (AbonadoAtributoCCDTO ele : atributos) {
                                        if (ele.getAtributo().getId().equals(Constantes.ATRIBUTO_MASMOVIL_PORTABILIDAD_EN_CURSO)) {
                                            portabilidadEnCurso = ele;
                                        } else {
                                            if (ele.getAtributo().getId().equals(Constantes.ATRIBUTO_MASMOVIL_CONTRATO_PORTABILIDAD)) {
                                                contrato = ele;
                                            }
                                        }
                                    }
                                    if (portabilidadEnCurso != null && "1".equals(portabilidadEnCurso.getName())) {
                                        linea = new LineaTelefonicaDTO();
                                        linea.setCod(contrato.getName());
                                        listTelef = masMovilBusiness.consultaPortabilidades(linea);
                                        if (listTelef != null && !listTelef.isEmpty()) {
                                            linea = listTelef.get(0);
                                            StringBuilder sbuild = new StringBuilder();
                                            if (!StringUtils.isBlank(linea.getIdEstado()))
                                                sbuild.append(linea.getIdEstado()).append(" - ");
                                            if (!StringUtils.isBlank(linea.getEstado()))
                                                sbuild.append(linea.getEstado()).append(" - ");
                                            if (!StringUtils.isBlank(linea.getIdSubEstado()))
                                                sbuild.append(linea.getIdSubEstado()).append(" - ");
                                            if (!StringUtils.isBlank(linea.getSubEstado()))
                                                sbuild.append(linea.getSubEstado()).append(" - ");
                                            item.setEstadoLinea(sbuild.substring(0, sbuild.length() - 3));
                                            item.setEnMasMovil(true);
                                            item.setTarifaAire(linea.getSiglaTarifa());
                                            item.setContratoPortabilidad(contrato.getName());
                                        }
                                    }
                                }
                            } catch (BusinessException e) {
                                logger.error(e.getMessage(), e);
                            } catch (RuleException e) {
                                logger.error(e.getMessage(), e);
                            }
                        }
                    }
                }

                if (existAire) {
                    try {
                        if (UtilsEnum.instance.esTelefono(item.getTxtTerminal())) {
                            LineaTelefonicaDTO l = aireBusiness.consultaLinea(item);
                            item.setActiveAire(true);
                            if (l == null) {
                                item.setEnAire(false);
                            } else {
                                item.setEstadoLinea(l.getEstado());
                                item.setSolicitud(l.getSolicitud());
                                item.setEnAire(true);
                                if (l.getTarifas() != null && !l.getTarifas().isEmpty()) {
                                    item.setTarifaAire(l.getTarifas().get(0).getNombreTarifa());
                                    if (l.getBonos() != null && !l.getBonos().isEmpty()) {
                                        StringBuilder sbuild = new StringBuilder();
                                        for (BonoDTO b : l.getBonos()) {
                                            sbuild.append(", ").append(b.getNombre());
                                        }
                                        item.setTarifaAire(item.getTarifaAire() + "(" + sbuild.substring(2) + " )");
                                    }
                                }
                                if (l.getSolicitud() && StringUtils.containsIgnoreCase(l.getEstado(), "CANCELADA")) {
                                    item.setEnAire(false);
                                    item.setSolicitud(false);
                                }
                            }
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }

                }

                if (!StringUtils.isBlank(tvplusActivo) && (tvplusAllPackage || tvplusPackage != null) && item.getPaquete() != null
                        && item.getPaquete().getId() != null) {

                    if (tvplusAllPackage || tvplusPackage.contains(item.getPaquete().getId())) {
                        item.setActivoTVPlus(Boolean.TRUE);
                        AbonadoAtributoCCDTO catributo = null;
                        try {
                            try {
                                catributo = new AbonadoAtributoCCDTO(item, new AtributosDTO(Constantes.ATRIBUTO_TV_PLUS_ID));
                                catributo = abonadoAtributoCCBusiness.findById(catributo);
                            } catch (Exception ex) {
                                catributo = null;
                            }
                            if (catributo != null && !StringUtils.isBlank(catributo.getName())) {
                                UserTVPlusReadDTO u = new UserTVPlusReadDTO();
                                u.setId(catributo.getName());
                                u = tvPlusBusiness.getUser(u);
                                if (u != null) {
                                    item.setIdTvPlus(u.getId());
                                    item.setExisteTVPlus(Boolean.TRUE);
                                    item.setTvPlus(u.getPlan().getName());
                                    item.setTvPlusStatus(u.getStatus());
                                    if (u.getPlanExpires() != null) {
                                        item.setTvPlus(item.getTvPlus() + " ("
                                                + (new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT)).format(u.getPlanExpires()) + ")");
                                    }
                                } else {
                                    item.setExisteTVPlus(Boolean.FALSE);
                                }

                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }

                        try {
                            if (catributo != null && !StringUtils.isBlank(catributo.getName())) {
                                UserTVPlusReadDTO u = new UserTVPlusReadDTO();
                                u.setId(catributo.getName());
                                u = tvPlusExtraBusiness.getUser(u);
                                if (u != null) {
                                    item.setIdTvPlusExtra(u.getId());
                                    item.setExisteTvPlusExtra(Boolean.TRUE);
                                    item.setTvPlusExtra(u.getPlan().getName());
                                    item.setTvPlusExtraStatus(u.getStatus());
                                    if (u.getPlanExpires() != null) {
                                        item.setTvPlusExtra(item.getTvPlusExtra() + " ("
                                                + (new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT)).format(u.getPlanExpires()) + ")");
                                    }
                                } else {
                                    item.setExisteTvPlusExtra(Boolean.FALSE);
                                }

                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }

            }

            if (mmExists && mmLineasMap != null) {
                StringBuilder sbuild = new StringBuilder();
                mmLineasNoAsignadas = null;
                for (WrapperDTO<LineaTelefonicaDTO, Boolean> value : mmLineasMap.values())
                    if (Boolean.FALSE.equals(value.getValue()))
                        sbuild.append(", ").append(value.getDto().getTelefono());

                if (sbuild.length() > 0)
                    mmLineasNoAsignadas = sbuild.toString().substring(2);
            }
            // FacesContext.getCurrentInstance().addMessage(
            // null,
            // new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
            // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGA_INTEGRACION_SERVICIOS)));

        }

        if (sageActivo) {
            try {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE);
                if (param != null && !StringUtils.isEmpty(param.getValor())) {

                    String urlService = param.getValor();
                    String userKey = null;
                    String societat;

                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_KEY);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        userKey = param.getValor();
                    }

                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_SOCIETAT);
                    if (param == null || StringUtils.isBlank(param.getValor())) {
                        societat = "RFER";
                    } else {
                        societat = param.getValor();
                    }

                    sageContext = new GSContextImpl(urlService, userKey, societat);
                    sageClient = new SClienteDTO();
                    sageClient.setCodCliente(clienteDTO.getId());

                    ClienteAtributoCCDTO catributo = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_SAGE_CODCLIENTE));
                    try {
                        catributo = clienteAtributoCCBusiness.findById(catributo);
                    } catch (RuleException re) {
                        catributo = null;
                    }
                    if (catributo != null && !StringUtils.isBlank(catributo.getName())) {
                        idSAGE = catributo.getName();

                        try {
                            catributo = new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_SAGE_NCONTRATO));
                            catributo = clienteAtributoCCBusiness.findById(catributo);
                            if (catributo != null && !StringUtils.isBlank(catributo.getName()))
                                nContratoSAGE = catributo.getName();
                        } catch (Exception ex) {
                            catributo = null;
                        }

                        sageClient.setBpcnum(idSAGE);

                        try {
                            serviciosClienteSage.load(clienteDTO.getId());
                        } catch (GSException e) {
                            if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                                for (String msg : e.getErrores())
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
                            } else {
                                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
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

        if (list != null && !list.isEmpty()) {
            try {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    SeafileDTO seafile = null;
                    RequestSeafileDTO requestseafile = new RequestSeafileDTO();
                    requestseafile.setUrlBase(param.getValor());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_TOKEN);
                    requestseafile.setTokenId(param.getValor());
                    requestseafile.setDto(new SeafileDTO());

                    long paquete = Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_PACKAGE).getValor());
                    for (AbonadosSClientesDTO item : list) {
                        if (item.getPaquete() != null && item.getPaquete().getId() != null && item.getPaquete().getId() == paquete) {
                            if (EmailValidator.getInstance().validarMail(item.getTxtAlias())) {
                                item.setTipeseafile(true);
                                requestseafile.getDto().setEmail(item.getTxtAlias());
                                seafile = seafileBusiness.infoUser(requestseafile);
                                item.setExistseafile(!StringUtils.isBlank(seafile.getEmail()));
                                item.setActiveSeafile(Boolean.TRUE.equals(seafile.getIs_active()));
                            } else {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getMessage(FinalKeyPropertiesEnum.SEAFILE_BUSINESS_EMAIL_REVIEW, item.getTxtTerminal())));
                            }
                        }
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }

    }

    private boolean existeKrill() throws BusinessException {
        ParamGSDTO param;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_KWS_URL);
        boolean b = param != null && !StringUtils.isBlank(param.getValor());
        if (!b) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_URL);
            return param != null && !StringUtils.isBlank(param.getValor());
        } else {
            return true;
        }
    }

    private ProductPackageGroupDTO obtenerPaquete(Map<String, ProductPackageGroupDTO> cache, String id) throws BusinessException {
        ProductPackageGroupDTO p = null;
        if (cache.containsKey(id)) {
            p = cache.get(id);
        } else {
            p = aleaBusiness.obtenerPaquete(id);
            if (p != null)
                cache.put(id, p);
        }
        return p;
    }

    private void setUpIntegrationInfo() {
        integrationInfo = new IntegrationCustomerInfo();

        try {
            List<ClienteAtributoCCDTO> listClienteAtributo = clienteAtributoCCBusiness
                    .find(new ClienteAtributoCCDTO(clienteDTO, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_ZAPI_CUSTOMER_ID)));

            integrationInfo.setZapi(listClienteAtributo != null && !listClienteAtributo.isEmpty());
        } catch (BusinessException | RuleException e) {
            logger.debug(e.getMessage(), e);
        }
    }

    private String redireccionarAccionCliente(String accion) {
        if (StringUtils.equals("EDITAR", accion)) {
            return StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.ID.name().toLowerCase() + "=" + clienteDTO.getId() + "&amp;"
                    + AttributeEnum.COD_SEC.name().toLowerCase() + "=" + clienteDTO.getCodSec();
        }

        if (StringUtils.equals("EDITAR_ABONADO", accion)) {
            return StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&amp;" + AttributeEnum.ALTA.name().toLowerCase() + "=true";
        }

        if (StringUtils.equals("ALTA_SUBNIVEL", accion)) {
            return StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&amp;" + AttributeEnum.ALTA.name().toLowerCase() + "=true";
        }

        if (StringUtils.equals("FACTURAS_CLIENTES", accion)) {
            return StaticRed.FACTURAS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("GESTION_COBROS", accion)) {
            return StaticRed.GESTION_COBROS + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId();
        }

        if (StringUtils.equals("ALTA_INCIDENCIA", accion)) {
            StringBuilder outcome = new StringBuilder();

            outcome.append(StaticRed.ALTA_INCIDENCIA).append("?faces-redirect=true&amp;").append(AttributeEnum.COD_CLIENTE.name().toLowerCase())
                    .append("=").append(clienteDTO.getId());

            if (this.list != null && !this.list.isEmpty()) {
                return outcome.append("&amp;").append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append("=").append(this.list.get(0).getId())
                        .toString();
            }
            return outcome.toString();
        }

        if (StringUtils.equals("VER_INCIDENCIA", accion)) {
            if (clienteDTO.getTieneIncidencias()) {
                return StaticRed.BUSCAR_INCIDENCIA + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + clienteDTO.getId();
            }
            return null;
        }

        if (StringUtils.equals("CARGOS_EXTRAS", accion)) {
            return StaticRed.CARGOS_EXTRAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("GESTION_DOCUMENTAL", accion)) {
            return StaticRed.GESTION_DOCUMENTAL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("HISTORICO", accion)) {
            return StaticRed.HISTORICO_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("JERARQUIA_SUB", accion)) {
            return StaticRed.JERARQUIA_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("JERARQUIA_TOTAL", accion)) {
            return StaticRed.JERARQUIA_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + clienteDTO.getId()
                    + StaticRed.AND + AttributeEnum.MODO_JERARQUIA.name().toLowerCase() + "=true";
        }

        if (StringUtils.equalsIgnoreCase("ELIMINAR_CLIENTE", accion)) {
            this.mostrarConfirmacionEliminar = true;
            return null;
        }

        if (StringUtils.equalsIgnoreCase("RESET_CLIENTE", accion)) {

            recPassInternoBean.send(clienteDTO);
            return null;
        }

        if (StringUtils.equalsIgnoreCase("BAJA_CLIENTE", accion)) {
            return this.bajaCliente();
        }

        if (StringUtils.equalsIgnoreCase("REHABILITAR_CLIENTE", accion)) {
            return this.rehabilitarCliente();
        }

        if (StringUtils.equalsIgnoreCase("BUSCAR_ALARMAS", accion)) {
            return StaticRed.BUSCAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("ENVIO_SMS", accion)) {
            return StaticRed.ENVIO_SMS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("DESBLOQUEAR_CLIENTE", accion)) {
            this.cancelarBloqueo();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("BLOQUEAR_CLIENTE", accion)) {
            this.mostrarBloqueo = true;
        }

        if (StringUtils.equalsIgnoreCase("ALEA_FELIX", accion)) {
            return this.redireccionAlea();
        }

        if (StringUtils.equalsIgnoreCase("CENTINELA", accion)) {
            this.formularioCentinela();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("CONFIGURACION_FACTURAS", accion)) {
            return StaticRed.CONFIGURACION_FACTURA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("BORRAR_REFERENCIAS_SEPA_CLIENTE", accion)) {
            this.mostrarAvisoEliminarRefSepa = true;
            return null;
        }

        if (StringUtils.equalsIgnoreCase("MOSTRAR_ARTICULOS", accion)) {
            this.mostrarPopupArticulos();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("DESHACER_JERARQUIA", accion)) {
            this.deshacerJerarquia();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("SAGE_ALTA", accion)) {
            this.altaSage();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("SAGE_ACTUALIZAR", accion)) {
            this.actualizarSage();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("SAGE_ELIMINAR", accion)) {
            this.preparaEliminarSage();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("ALTA_AIRE", accion)) {
            return StaticRed.ALTA_AIRE + "?faces-redirect=true&amp;cod_cliente=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("ACTUALIZAR_AIRE", accion)) {
            this.actualizarAire();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("ALTA_LINEA_NUEVA_AIRE", accion)) {
            return StaticRed.LINEA_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("ALTA_P_AIRE_FIJO", accion)) {
            return StaticRed.LINEA_FIJA_PORTABILIDAD_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId();

        }

        if (StringUtils.equalsIgnoreCase("CONFIRMAR_VENTA", accion)) {
            return StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "="
                    + ConfirmarAccionBean.CONFIRMAR_VENTA;
        }

        if (StringUtils.equalsIgnoreCase("MM_MASMOVIL_ALTA", accion)) {
            this.mmAltaCliente();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("MM_MASMOVIL_ACTUALIZAR", accion)) {
            this.mmActualizarCliente();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("MM_MASMOVIL_LINEA_NUEVA", accion)) {
            return new StringBuilder(StaticRed.MASMOVIL_NEW_LINE).append(StaticRed.JSF_STATIC_REDIRECT).append(AttributeEnum.ID.name().toLowerCase())
                    .append("=").append(mmRefCliente).append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=")
                    .append(clienteDTO.getId()).toString();
        }

        if (StringUtils.equalsIgnoreCase("MM_MASMOVIL_PORTABILIDAD", accion)) {
            return new StringBuilder(StaticRed.MASMOVIL_PORT_LINE).append(StaticRed.JSF_STATIC_REDIRECT).append(AttributeEnum.ID.name().toLowerCase())
                    .append("=").append(mmRefCliente).append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=")
                    .append(clienteDTO.getId()).toString();
        }

        if (StringUtils.equalsIgnoreCase("ALTA_CALIX", accion)) {
            return StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId());
        }

        if (StringUtils.equalsIgnoreCase("INFO_CALIX", accion)) {
            return StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + StaticRed.AND + "tipo=manager";

        }

        if (StringUtils.equalsIgnoreCase("ALTA_KRILL", accion)) {
            this.altaKrill();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("PROVISION_KRILL", accion)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.PROVISION_KRILL
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(clienteDTO.getId()));
            return null;
        }

        if (StringUtils.equalsIgnoreCase("ALTA_ONT_KRILL", accion)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.PROVISION_ONT_KRILL
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(clienteDTO.getId()));
            return null;
        }

        if (StringUtils.equalsIgnoreCase("DESCUENTOS_TOTALES_CLIENTE", accion)) {
            return StaticRed.DESCUENTOS_TOTALES_CLIENTES + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId());
        }

        if (StringUtils.equalsIgnoreCase("EMAGINA_TV", accion)) {
            return StaticRed.EMAGINA_TV + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId());
        }

        if (StringUtils.equalsIgnoreCase("EMAGINA_TV_NADAL_21", accion)) {
            return StaticRed.EMAGINA_TV_NADAL_21 + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId());
        }

        return null;
    }

    public void prepararRedireccionCliente(ActionEvent event) {
        outcome = null;
        String accion = (String) event.getComponent().getAttributes().get("doAction");

        if (clienteDTO != null && clienteDTO.getId() != null && clienteDTO.getCodSec() != null) {
            outcome = this.redireccionarAccionCliente(accion);
        }
    }

    public void prepararRedireccionAbonado(ActionEvent event) {
        outcome = null;
        String accion = (String) event.getComponent().getAttributes().get("doAction");
        FacesContext context = FacesContext.getCurrentInstance();
        AbonadosSClientesDTO ab = context.getApplication().evaluateExpressionGet(context, "#{cc.attrs.bean}", AbonadosSClientesDTO.class);

        if (ab != null && ab.getId() != null) {
            outcome = this.redireccionarAccionAbonado(accion, ab);
        }
    }

    private String redireccionarAccionAbonado(String accion, AbonadosSClientesDTO ab) {
        if (StringUtils.equals("EDITAR", accion)) {
            return StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + ab.getId();
        }

        if (StringUtils.equals("ALTA_INCIDENCIA", accion)) {
            return StaticRed.ALTA_INCIDENCIA + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equals("SUSPENSION_ABONADO", accion)) {
            outcome = StaticRed.SUSPENSION_ABONADO + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId() + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();

            if (!StringUtils.isBlank(ab.getPPGID())) {
                outcome += StaticRed.AND + AttributeEnum.COD_PROVISION.name().toLowerCase() + "=" + ab.getPPGID();
            }

            return outcome;
        }

        if (StringUtils.equals("CONSULTA_LLAMADAS", accion)) {
            return StaticRed.CONSULTA_LLAMADAS + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId() + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("BAJA_ABONADO", accion)) {
            return preparaBajaAbonado(ab);
        }

        if (StringUtils.equalsIgnoreCase("REHABILITAR_ABONADO", accion)) {
            return preparaRehabilitarAbonado(ab);
        }

        if (StringUtils.equalsIgnoreCase("ANULAR_BAJA", accion)) {
            return anularBajaAbonado(ab);
        }

        if (StringUtils.equalsIgnoreCase("OBSERVACIONES", accion)) {
            return preparaObservacionesAbonados(ab);
        }

        if (StringUtils.equalsIgnoreCase("CAMBIAR_CLIENTE", accion)) {
            this.abonado = ab;
            cambiarAbonadoClienteBean.abrir(clienteDTO, ab, new CallBackAction() {
                @Override
                public void action() {
                    ServiciosClientesBean.this.eliminaAbonadoCambiadoCliente();
                }
            });

            return null;
        }

        if (StringUtils.equalsIgnoreCase("ELIMINAR_ABONADO", accion) || StringUtils.equalsIgnoreCase("ELIMINAR_ABONADO_ATENEA", accion)) {
            this.abonado = ab;
            this.mostrarConfirmacionEliminarAbonado = true;
            this.ateneaEliminarAbonado = StringUtils.equalsIgnoreCase("ELIMINAR_ABONADO_ATENEA", accion);
            return null;
        }

        if (StringUtils.equalsIgnoreCase("GUARDAR_ABONADO", accion)) {
            this.abonado = ab;

            return null;
        }

        if (StringUtils.equalsIgnoreCase("CLEARPASS_ALTA", accion)) {
            this.abonado = ab;
            ServiciosClientesBean.this.altaClearPass();

            return null;
        }

        if (StringUtils.equalsIgnoreCase("CLEARPASS_EDICION", accion)) {
            this.abonado = ab;
            ServiciosClientesBean.this.edicionClearPass();

            return null;
        }

        if (StringUtils.equals("CARGOS_EXTRAS", accion)) {
            return StaticRed.CARGOS_EXTRAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        // no funciona
        if (StringUtils.equals("XEMA_ASOCIAR", accion)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            // https://localhost:18443/gos/IncidenciasCC?XemaNivisAbo=583&codSec=1&codAbonado=2124&codContrato=new
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, urlXemaAlta + String.valueOf(clienteDTO.getId()) + "&codSec="
                    + String.valueOf(ab.getCodSec()) + "&codAbonado=" + String.valueOf(ab.getId()) + "&codContrato=new");

            return null;
        }

        if (StringUtils.equals("XEMA_ELIMINAR", accion)) {
            // https://localhost:18443/gos/IncidenciasCC?XemaNivisBorraAsoc=580&codContrato=new
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, urlXemaBaja + String.valueOf(clienteDTO.getId()) + "&codContrato=new");

            return null;
        }

        if (StringUtils.equals("VER_INCIDENCIA", accion)) {
            outcome = null;
            if (clienteDTO.getTieneIncidencias()) {
                outcome = StaticRed.BUSCAR_INCIDENCIA + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
            }

            return outcome;
        }

        if (StringUtils.equals("PROVISION_SFV", accion)) {
            return StaticRed.PROVISION_ABONADO + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equals("CONN_SFV", accion)) {
            return mostrarDatosConexion(ab.getId());
        }

        if (StringUtils.equalsIgnoreCase("IPTV_ALTA", accion)) {
            return this.altaIPTV(ab);
        }

        if (StringUtils.equalsIgnoreCase("ESTADO_CPE_ALEA_FELIX", accion)) {
            return StaticRed.ESTADO_CPE_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId() + StaticRed.AND + "back=servicios-cliente" + StaticRed.AND + "serialNumber=" + ab.getNumeroSerieOnt();
        }

        if (StringUtils.equalsIgnoreCase("IPTV_ACTUALIZAR", accion)) {
            return this.actualizarIPTV(ab);
        }

        if (StringUtils.equalsIgnoreCase("IPTV_ELIMINAR", accion)) {
            return this.eliminarIPTV(ab);
        }

        if (StringUtils.equalsIgnoreCase("MIKROTIK", accion)) {
            return StaticRed.MIKROKIT + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("MIKROTIK_WL", accion)) {
            return StaticRed.MIKROTIK_WL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("ALTA_SEAFILE", accion) || StringUtils.equalsIgnoreCase("EDITAR_SEAFILE", accion)) {
            return StaticRed.EDITAR_SEAFILE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("ELIMINAR_SEAFILE", accion)) {
            this.abonado = ab;

            return null;
        }

        if (StringUtils.equalsIgnoreCase("FELIX", accion)) {
            return StaticRed.EDITAR_PAQUETE_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "="
                    + String.valueOf(ab.getId());
        }

        if (StringUtils.equals("ALTA_AIRE", accion)) {
            return StaticRed.LINEA_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equals("EDITAR_AIRE", accion)) {
            return StaticRed.LINEA_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId() + "&amp;upd=true";
        }

        if (StringUtils.equals("CANCELAR_SOLICITUD_AIRE", accion)) {
            return cancelarSolicitudAIRE(ab);
        }

        if (StringUtils.equalsIgnoreCase("ENVIO_SMS", accion)) {
            return StaticRed.ENVIO_SMS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + "&amp;" + AttributeEnum.TELEFONO.name().toLowerCase() + "="
                    + StringUtils.trim(ab.getTxtTerminal());
        }

        if (StringUtils.equalsIgnoreCase("DESINSTALAR_ABONADO", accion)) {
            return desinstalarAbonado(ab);
        }

        if (StringUtils.equals("AIRE_FIJO", accion)) {
            return StaticRed.LINEA_FIJA_PORTABILIDAD_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + "&amp;" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + String.valueOf(ab.getId())
                    + "&amp;" + AttributeEnum.TELEFONO.name().toLowerCase() + "=" + StringUtils.trim(ab.getTxtTerminal());
        }

        if (StringUtils.equalsIgnoreCase("CALIX", accion)) {
            return StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "="
                    + String.valueOf(ab.getId()) + StaticRed.AND + AttributeEnum.SN.name().toLowerCase() + "=" + ab.getOntCalix().getSerial();
        }

        if (StringUtils.equalsIgnoreCase("MIKROTIK_HOTSPOT", accion)) {
            return StaticRed.MIKROTIK_HOTSPOT + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId() + "&" + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("KRILL", accion)) {
            return StaticRed.PROVISION_ONT_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(ab.getOntKrill().getCpe().getId());
        }

        if (StringUtils.equalsIgnoreCase("OUT_KRILL", accion) && !StringUtils.isBlank(externalKrillURL)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN,
                    externalKrillURL + new DecimalFormat("0000").format(ab.getOntKrill().getCpe().getId()));

            return null;
        }

        if (StringUtils.equalsIgnoreCase("GEST_DOC_AIRE", accion)) {
            return StaticRed.GESTION_DOCUMENTAL_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.TELEFONO.name().toLowerCase() + "="
                    + String.valueOf(ab.getTxtTerminal());
        }

        if (StringUtils.equals("GESTION_DOCUMENTAL", accion)) {
            return StaticRed.GESTION_DOCUMENTAL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + String.valueOf(ab.getId());
        }

        if (StringUtils.equalsIgnoreCase("PROVISION_TVPLUS", accion) || StringUtils.equalsIgnoreCase("PROVISION_TVPLUSEXTRA", accion)) {

            String provision = StringUtils.equalsIgnoreCase("PROVISION_TVPLUS", accion) ? StaticRed.PROVISION_TVPLUS
                    : StaticRed.PROVISION_TVPLUSEXTRA;

            outcome = provision + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + clienteDTO.getId()
                    + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + "=" + ab.getId();

            try {
                if (!StringUtils.isBlank(ab.getIdTvPlus())) {
                    outcome += StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + "=" + URLEncoder.encode(ab.getIdTvPlus(), "UTF-8");
                } else if (!StringUtils.isBlank(ab.getIdTvPlusExtra())) {
                    outcome += StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + "=" + URLEncoder.encode(ab.getIdTvPlusExtra(), "UTF-8");
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            return outcome;
        }

        if (StringUtils.equalsIgnoreCase("DESACTIVAR_FELIX", accion)) {
            return felixDesactivarONT(ab);
        }

        if (StringUtils.equalsIgnoreCase("ACTIVAR_FELIX", accion)) {
            return felixActivarONT(ab);
        }

        if (StringUtils.equalsIgnoreCase("MM_DETALLE_PORTABILIDAD", accion)) {
            return StaticRed.MASMOVIL_PORT_DETAIL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(ab.getContratoPortabilidad()) + StaticRed.AND + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(clienteDTO.getId());
        }

        if (StringUtils.equalsIgnoreCase("MM_MODIFICAR_PLAN", accion)) {
            return new StringBuilder(StaticRed.MASMOVIL_UPD_LINE).append(StaticRed.JSF_STATIC_REDIRECT).append(AttributeEnum.ID.name().toLowerCase())
                    .append("=").append(mmRefCliente).append(StaticRed.AND).append(AttributeEnum.TELEFONO.name().toLowerCase()).append("=")
                    .append(ab.getTxtTerminal()).append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name()).append("=").append(clienteDTO.getId())
                    .append(StaticRed.AND).append(AttributeEnum.COD_ABONADO.name()).append("=").append(ab.getId()).toString();

        }

        if (StringUtils.equalsIgnoreCase("ALTA_RADIUS", accion)) {
            return new StringBuilder(StaticRed.PROVISION_RADIUS).append(StaticRed.JSF_STATIC_REDIRECT)
                    .append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append("=").append(ab.getId()).toString();
        }

        if (StringUtils.equalsIgnoreCase("DESCUENTOS_TOTALES_ABONADO", accion)) {
            return new StringBuilder(StaticRed.DESCUENTOS_TOTALES_CLIENTES).append(StaticRed.JSF_STATIC_REDIRECT)
                    .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(clienteDTO.getId()).append(StaticRed.AND)
                    .append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append("=").append(ab.getId()).toString();
        }

        return null;
    }

    private String redireccionAlea() {
        String redirectTo = null;
        if (clienteDTO != null && clienteDTO.getId() != null) {

            for (int i = 0; i < 3; i++) {
                try {
                    if (StringUtils.isBlank(idFelix))
                        idFelix = aleaBusiness.existeCliente(clienteDTO);
                    if (StringUtils.isBlank(idFelix)) {
                        redirectTo = StaticRed.BUSCAR_USUARIO_ALEA_FELIX + "?faces-redirect=true&amp;id=" + String.valueOf(clienteDTO.getId());
                    } else {
                        redirectTo = StaticRed.PERFIL_USUARIO_ALEA_FELIX + "?faces-redirect=true&amp;"
                                + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + String.valueOf(clienteDTO.getId());
                    }
                    break;
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_INTEGRATION_ACCESO)));
                    try {
                        Thread.sleep(1000l);
                    } catch (InterruptedException ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }
        }
        return redirectTo;
    }

    private String felixDesactivarONT(AbonadosSClientesDTO abonado) {
        outcome = null;
        if (Boolean.TRUE.equals(abonado.getFelixActive()) && Boolean.TRUE.equals(abonado.getOntActiva())) {
            try {
                ProductPackageGroupDTO ppg = new ProductPackageGroupDTO();
                ppg.setId(abonado.getFelixURLPPG());
                this.aleaBusiness.desactivarONT(clienteDTO, ppg);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                abonado.setOntActiva(Boolean.FALSE);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return outcome;
    }

    private String felixActivarONT(AbonadosSClientesDTO abonado) {
        outcome = null;
        if (Boolean.TRUE.equals(abonado.getFelixActive()) && !Boolean.TRUE.equals(abonado.getOntActiva())) {
            try {
                ProductPackageGroupDTO ppg = new ProductPackageGroupDTO();
                ppg.setId(abonado.getFelixURLPPG());
                this.aleaBusiness.activarONT(clienteDTO, ppg);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                abonado.setOntActiva(Boolean.TRUE);
            } catch (BusinessException e) {
                abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return outcome;
    }

    public String doAction() {
        return outcome;
    }

    private void eliminaAbonadoCambiadoCliente() {
        if (abonado != null) {
            List<AbonadosSClientesDTO> toDel = new ArrayList<>();

            for (AbonadosSClientesDTO item : this.servicios) {
                if (item.getCodAbonadoPadre() != null && item.getCodAbonadoPadre().equals(abonado.getId())) {
                    toDel.add(item);
                }
            }

            this.servicios.remove(abonado);

            if (!toDel.isEmpty()) {
                this.servicios.removeAll(toDel);
            }
        }
    }

    private String bajaCliente() {
        String redirectTo = null;
        try {
            boolean valido = true;
            if (list != null && !list.isEmpty()) {
                for (AbonadosCCDTO item : list) {
                    if (item.getFecBaja() == null) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_FAIL_BAJA_LOGICA)));
                        break;
                    }
                }
            }

            if (valido) {
                clienteCCBusiness.bajaLogicaCliente(clienteDTO);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_BAJA_LOGICA,
                                clienteDTO.getTxtNombre(), StringUtils.isBlank(clienteDTO.getTxtApellido()) ? "" : clienteDTO.getTxtApellido(),
                                StringUtils.isBlank(clienteDTO.getTxtLastApellido()) ? "" : clienteDTO.getTxtLastApellido())));

                if (Boolean.TRUE.equals(clienteDTO.getActiveFelix())) {
                    // 0 baja cliente, 1 eliminar cliente, 2 activar cliente
                    redirectTo = StaticRed.CONFIRMAR_ACCION_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.ID.name().toLowerCase() + "="
                            + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.NAME.name().toLowerCase() + "="
                            + String.valueOf(clienteDTO.getName()) + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=0";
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
        return redirectTo;
    }

    private String rehabilitarCliente() {
        String redirectTo = null;
        try {
            clienteCCBusiness.rehabilitarClienteEnBaja(clienteDTO);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_REHABILITAR,
                                    clienteDTO.getTxtNombre(), StringUtils.isBlank(clienteDTO.getTxtApellido()) ? "" : clienteDTO.getTxtApellido(),
                                    StringUtils.isBlank(clienteDTO.getTxtLastApellido()) ? "" : clienteDTO.getTxtLastApellido())));

            if (Boolean.TRUE.equals(clienteDTO.getActiveFelix())) {
                // 0 baja cliente, 1 eliminar cliente, 2 activar cliente
                redirectTo = StaticRed.CONFIRMAR_ACCION_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.ID.name().toLowerCase() + "="
                        + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.NAME.name().toLowerCase() + "="
                        + String.valueOf(clienteDTO.getName()) + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=2";
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return redirectTo;
    }

    public void eliminarAbonado(ActionEvent event) {
        GosUser gosUser = JSFUtils.instance.getUser();
        if (!StringUtils.isBlank(passwdConfirmacion) && StringUtils.equals(gosUser.getDigestPasswd(),
                DigestUtilsEnum.instance.getStringMessageDigest(passwdConfirmacion, AlgorithmDigest.SHA1))) {
            try {

                if (mostrarAvisoPenalizacion || !tienePermanencia(new Date())) {
                    if (ateneaEliminarAbonado) {
                        deleteAteneaSubscriberBusiness.delete(abonado);
                    } else {
                        abonadosCCBusiness.delete(abonado);
                    }
                    mostrarConfirmacionEliminarAbonado = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_ELIMINAR_ABONADO, abonado.getTxtTerminal())));
                    if (servicios != null && !servicios.isEmpty()) {
                        servicios.remove(abonado);
                    }
                    abonado = null;
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                } else {
                    llamarAccionPenalizacionDe = 2;
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                mostrarConfirmacionEliminarAbonado = false;
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            }
        } else {
            // La contraseña indicada es incorrecta
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_INCORRECT_PASSWORD)));
        }
    }

    public void cancelarEliminarAbonado(ActionEvent event) {
        mostrarConfirmacionEliminarAbonado = false;
        abonado = null;
    }

    public void eliminarCliente(ActionEvent event) {
        GosUser gosUser = JSFUtils.instance.getUser();
        if (!StringUtils.isBlank(passwdConfirmacion) && StringUtils.equals(gosUser.getDigestPasswd(),
                DigestUtilsEnum.instance.getStringMessageDigest(passwdConfirmacion, AlgorithmDigest.SHA1))) {
            try {
                clienteCCBusiness.delete(clienteDTO);
                outcome = StaticRed.HOME + StaticRed.JSF_STATIC_REDIRECT;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_ELIMINAR,
                                clienteDTO.getTxtNombre(), (StringUtils.isBlank(clienteDTO.getTxtApellido()) ? "" : clienteDTO.getTxtApellido()),
                                (StringUtils.isBlank(clienteDTO.getTxtLastApellido()) ? "" : clienteDTO.getTxtLastApellido()))));

                mostrarConfirmacionEliminar = false;
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);

                if (Boolean.TRUE.equals(clienteDTO.getActiveFelix())) {
                    // 0 baja cliente, 1 eliminar cliente, 2 activar cliente
                    outcome = StaticRed.CONFIRMAR_ACCION_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.ID.name().toLowerCase() + "="
                            + String.valueOf(clienteDTO.getId()) + StaticRed.AND + AttributeEnum.NAME.name().toLowerCase() + "="
                            + String.valueOf(clienteDTO.getName()) + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=1";
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);

                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                mostrarConfirmacionEliminar = false;
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            // La contraseña indicada es incorrecta
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_INCORRECT_PASSWORD)));
        }

    }

    public void eliminarReferenciasSEPACliente(ActionEvent evt) {
        mostrarAvisoEliminarRefSepa = false;
        try {
            clienteCCBusiness.eliminarReferenciasSEPA(clienteDTO);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_REGISTROS_SEPA_ELIMINADOS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            clienteDTO = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void cancelarElimianrCliente(ActionEvent event) {
        mostrarConfirmacionEliminar = false;
    }

    public boolean esAbonadoAtenea(AbonadosCCDTO subscriber) {
        return subscriber.getCodProvision() != null && subscriber.getCodProvision() == ProvisionEnum.ATENEA.getValue()
                && UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal());
    }

    private Date calcularFechaBajaAbonado() throws BusinessException, RuleException {
        Date fecha = new Date();
        ParamGSDTO paramActivarLogica = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_LOGICA_AB_FACTURADOS);
        ParamGSDTO paramFechaLogica = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOGICA_AB_FACTURADOS_FECHA);
        Integer day = 1;
        if (paramActivarLogica != null && !StringUtils.isBlank(paramActivarLogica.getValor()) && esAbonadoAtenea(getAbonado())) {

            Calendar cal = Calendar.getInstance();

            if (paramFechaLogica != null && !StringUtils.isBlank(paramFechaLogica.getValor())) {
                day = Integer.valueOf(paramFechaLogica.getValor());
            }

            // en el caso de que no sea el primer dia del mes se toma el siguiente mes como fecha de baja
            if (cal.get(Calendar.DAY_OF_MONTH) != day) {
                cal.add(Calendar.MONTH, 1);
            }

            cal.set(Calendar.DAY_OF_MONTH, day);
            fecha = cal.getTime();

            if (clienteDTO != null && clienteDTO.getCodCliente() != null) {

                // si el ciclo ya se ha facturado se devuelve el mes siguiente como fecha de baja
                if (clientesBIBusiness.estaFacturadoElPeriodoActual(clienteDTO)) {
                    cal.add(Calendar.MONTH, 1);
                    fecha = cal.getTime();
                }
            }
        }

        return fecha;
    }

    private String preparaBajaAbonado(AbonadosSClientesDTO abonado) {
        outcome = null;
        mostrarBajaAbonado = true;
        try {
            MotivosOperGEDTO filtro = new MotivosOperGEDTO();
            filtro.setCodOperacion(MotivosOperEnum.BAJA_ABONADO.getValue()); // BAJA
            motivos = UtilsEnum.instance.parser2SelectItem(motivosOperGEBusiness.find(filtro));
            observaciones = null;
            this.abonado = abonado;

            fecBaja = calcularFechaBajaAbonado();

            codMotivo = null;
            validarFechaBajaMes = false;
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FECHA_BAJA_MINMES);
            validarFechaBajaMes = p != null && !StringUtils.isBlank(p.getValor());

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BAJA_ABONADO_CON_HIJOS);

            if (param != null && !StringUtils.isBlank(param.getValor()) && param.getValor().equals("1")) {

                showChildsWarningMessage(abonado);

            }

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

    private void showChildsWarningMessage(AbonadosCCDTO dto) throws RuleException, BusinessException {

        StringBuilder abonadosAsociados = new StringBuilder();

        AbonadosCCDTO rootSubscriber = new AbonadosCCDTO(dto.getId());
        rootSubscriber.setTxtTerminal(dto.getTxtTerminal());

        writeTxtTerminalChilds(abonadosAsociados, rootSubscriber);

        if (abonadosAsociados.length() > 0) {
            FacesContext.getCurrentInstance().addMessage("messagesBajaAbonado",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_BAJA_PADRE_CON_HIJOS, abonadosAsociados.substring(2))));
        }
    }

    private void writeTxtTerminalChilds(StringBuilder abonadosAsociados, AbonadosCCDTO dto) throws RuleException, BusinessException {

        if (dto.getCodAbonadoPadre() != null)
            abonadosAsociados.append(", ").append(dto.getTxtTerminal());

        dto.setSubscribersChild(abonadosCCBusiness.getChilds(new AbonadosCCDTO(dto.getId())));

        if (dto.getSubscribersChild() != null && !dto.getSubscribersChild().isEmpty()) {
            for (AbonadosCCDTO child : dto.getSubscribersChild()) {
                if (child.getFecBaja() == null) {
                    writeTxtTerminalChilds(abonadosAsociados, child);
                }
            }
        }
    }

    public void bajaAbonado(ActionEvent event) {

        try {
            boolean valido = validarAbonadoBaja();

            if (valido) {
                AbonadosCCDTO abn = new AbonadosCCDTO();
                abn.setId(abonado.getId());
                abn.setFecBaja(fecBaja);
                abn.setFecDesde(abonado.getFecDesde());
                abn.setFecInstalacion(abonado.getFecInstalacion());

                abn.setTxtTerminal(abonado.getTxtTerminal());
                abn.setPaquete(abonado.getPaquete());
                abn.setPlanTarifario(abonado.getPlanTarifario());
                abn.setCliente(clienteDTO);
                abn.setAbonadoObs(new AbonadoObsCCDTO());
                abn.getAbonadoObs().setAbonado(abn);
                abn.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
                abn.getAbonadoObs().getMotivo().setId(codMotivo);
                abn.getAbonadoObs().setCodSec(null); // se calcula sólo
                abn.getAbonadoObs().setFecOperacion(null);
                abn.getAbonadoObs().setOperacion(AbonadoObsOperacionEnum.BAJA);
                abn.getAbonadoObs().setTxtObservacion(observaciones);
                abn.setIdProvision(abonado.getPPGID());
                abn.setCodProvision(abonado.getCodProvision());
                abn.setCodAbonadoPadre(abonado.getCodAbonadoPadre());

                Long codSecMin = null;
                boolean saltarValidacionVersionesAFuturo = false;
                // comprobamos que en la fecha de baja el abonado esté vigente. Nos saltamos la validación si la fecha es superior al año 4000
                if (UtilsEnum.instance.compararFechas(abonado.getFecDesde(),
                        Date.from(LocalDate.of(4000, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant())) < 0) {
                    // para el cod_sec=1 comparamos por la fecha de instalación en lugar de la fecha desde.
                    codSecMin = abonadosCCBusiness.consultaAbonadoVigenteFecBaja(abn);
                } else {
                    codSecMin = 0l;
                    saltarValidacionVersionesAFuturo = true;
                    abn.setCodSec(abonado.getCodSec());
                }

                if (codSecMin == null) {
                    // El abonado no está vigente en la fecha de baja.
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_VIGENCIA,
                                            new SimpleDateFormat("dd/MM/yyyy").format(fecBaja))));
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                } else {
                    // está vigente.

                    // si el abonado NO tiene una fecha superior al año 4000 consultamos si tiene vigencias a futuro.
                    if (!saltarValidacionVersionesAFuturo) {
                        codSecMin = abonadosCCBusiness.consultaVersionesAbonadoPostFecBaja(abn);
                    }
                    if (codSecMin == null || codSecMin.longValue() <= 0) {

                        if (mostrarAvisoPenalizacion || !tienePermanencia(fecBaja)) {

                            if (abonado.getPenalizacion() != null) {
                                abn.setPenalizacion(abonado.getPenalizacion());
                            }
                            // no tiene vigencia a futuro
                            // si da error queremos que se vuelva a abrir
                            mostrarAvisoBajaAbonado = false;

                            abonadosCCBusiness.bajaAbonado(abn);
                            mostrarBajaAbonado = false;

                            if (abn.getNotificaciones() != null && !abn.getNotificaciones().isEmpty()) {
                                for (IncidenciasPasosSPDTO n : abn.getNotificaciones())
                                    incidenciasPasosSPBusiness.lanzarNotificaciones(n);
                            }

                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);

                            if (abonado.getFecInstalacion() != null && UtilsEnum.instance.compararFechas(fecBaja, abonado.getFecInstalacion()) < 0) {
                                abonado.setFecInstalacion(null);
                            }

                            updateDismissDateSubscriberView(abonado, fecBaja);

                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                            FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_ABONADO_BAJA, abonado.getTxtTerminal())));

                        } else {
                            llamarAccionPenalizacionDe = 0;
                        }

                    } else {
                        // tiene vigencia a futuro, si se confirma ver método bajaDirecta
                        mostrarAvisoBajaAbonado = true;
                        message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_BAJA,
                                (new SimpleDateFormat("dd/MM/yyyy")).format(abn.getFecBaja()));
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false); // cerramos popup y abrimos el nuevo
                        // Va a realizar la baja con fecha '' todas las versiones del abonado superiores a dicha fecha serán eliminados.
                    }
                }
            }
        } catch (RuleException e) {
            mostrarAvisoPenalizacion = false;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            mostrarAvisoPenalizacion = false;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void updateDismissDateSubscriberView(AbonadosCCDTO dismissSubscriber, Date dateDismiss) {

        dismissSubscriber.setFecBaja(dateDismiss);
        dismissSubscriber.setPenalizacion(null);

        if (list != null) {
            for (AbonadosCCDTO child : list) {
                if (child.getCodAbonadoPadre() != null && child.getCodAbonadoPadre().equals(dismissSubscriber.getId())) {
                    updateDismissDateSubscriberView(child, dateDismiss);
                }
            }
        }
    }

    public void bajaAbonadoPenalizacionCargos(ActionEvent event) {
        abonado.getPenalizacion().setGenerarCargo(2);
        switch (llamarAccionPenalizacionDe) {
            case 1:
                bajaDirecta(event);
                break;

            case 2:
                eliminarAbonado(event);
                break;

            default:
                bajaAbonado(event);
                break;
        }
        mostrarAvisoPenalizacion = false;
    }

    public void bajaAbonadoPenalizacionFI(ActionEvent event) {
        abonado.getPenalizacion().setGenerarCargo(1);
        switch (llamarAccionPenalizacionDe) {
            case 1:
                bajaDirecta(event);
                break;

            case 2:
                eliminarAbonado(event);
                break;

            default:
                bajaAbonado(event);
                break;
        }
        if (abonado.getFecBaja() != null) {
            try {
                Double deuda = carteraCOBusiness.deudaTotalCliente(new CarteraCODTO().setCodClienteObject(clienteDTO.getCodCliente()));

                if (deuda != null && deuda.doubleValue() > 0) {
                    clienteDTO.setDeuda(deuda);
                } else {
                    if (deuda != null && deuda.doubleValue() < 0) {
                        clienteDTO.setCantidadAFavor(Math.abs(deuda));
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }
        }
        mostrarAvisoPenalizacion = false;
    }

    public void cancelarAabonadoPenalizacion() {
        mostrarAvisoPenalizacion = false;
        abonado.setPenalizacion(null);
    }

    private boolean tienePermanencia(Date fecBaja) {
        boolean permanencia = false;
        try {
            PenalizacionAbonadoCCDTO penalizacion = new PenalizacionAbonadoCCDTO(abonado.getId());
            List<PenalizacionAbonadoCCDTO> list = penalizacionAbonadoCCBusiness.find(penalizacion);
            if (list != null && !list.isEmpty()) {
                penalizacion = list.get(0);

                if (!fecBaja.before(penalizacion.getFecDesde())) {

                    penalizacion.setCodCliente(abonado.getCliente().getId());
                    abonado.setPenalizacion(penalizacion);
                    Long dias = penalizacionAbonadoCCBusiness.diasRestantePenalizacion(penalizacion, fecBaja);
                    if (dias != null && dias > 0) {
                        permanencia = true;
                        DecimalNumberConverter decformat = new DecimalNumberConverter();
                        mostrarAvisoPenalizacion = true;
                        Date fechaFin = penalizacionAbonadoCCBusiness.calcularFechaFinPenalizacion(penalizacion);
                        avisoPenalizacion = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_AVISO_PERMANENCIA,
                                abonado.getTxtTerminal(), new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT).format(fechaFin),
                                decformat.getAsString(null, null,
                                        penalizacionAbonadoCCBusiness.calcularImportePenalizacionSinImpuestos(penalizacion, fecBaja)) + " + IVA ("
                                        + decformat.getAsString(null, null,
                                                penalizacionAbonadoCCBusiness.calcularImportePenalizacion(penalizacion, fecBaja))
                                        + "€)");
                        avisoAfuturo = "";
                        if (LocalDate.now().plusMonths(1l).isBefore(fecBaja.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())) {
                            avisoAfuturo = UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_AVISO_PERMANENCIA_FUTURO);
                        }
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                    }
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return permanencia;
    }

    private boolean validarAbonadoBaja() throws BusinessException {
        boolean valido = true;

        if (fecBaja == null) {
            // El campo fecha de baja es obligatorio
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA)));
            valido = false;
        } else {

            ParamGSDTO paramLimitador = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LIMITADOR_DIAS_BAJA_ABONADO);

            if (paramLimitador != null && !StringUtils.isBlank(paramLimitador.getValor())) {

                Date fechaLimite = obtenerFechaLimite(Integer.parseInt(paramLimitador.getValor()));

                if (fecBaja.before(fechaLimite)) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_LIMITADOR_DIAS,
                                            new SimpleDateFormat("dd/MM/yyyy").format(fecBaja))));

                    valido = false;
                }

            }

            if (Boolean.TRUE.equals(validarFechaBajaMes) && !validarFechaBajaMes()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_MES_ACTUAL)));
                valido = false;
            } else {
                if (codMotivo == null || codMotivo < 0) {
                    // el campo motivo es obligatorio
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_MOTIVO)));
                    valido = false;
                } else {

                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BAJA_ABONADO_CON_HIJOS);

                    if (param == null || (param != null && !StringUtils.isBlank(param.getValor()) && !param.getValor().equals("1"))) {

                        StringBuilder abonadosAsociados = new StringBuilder();

                        AbonadosCCDTO rootSubscriber = new AbonadosCCDTO(abonado.getId());
                        rootSubscriber.setTxtTerminal(abonado.getTxtTerminal());

                        if (abonadoConHijosActivos(rootSubscriber, abonadosAsociados)) {

                            valido = false;

                            FacesContext.getCurrentInstance().addMessage("messagesBajaAbonado",
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                            UtilsMessagesEnum.instance.getMessage(
                                                    FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_BAJA_PADRE_CON_HIJOS_ACTIVOS,
                                                    StringUtils.chop(abonadosAsociados.toString()))));

                        }

                    }

                    if (valido) {

                        if (abonado.getFecInstalacion() != null) {
                            // obtenemos la fechaDesde inicial
                            Date fecDesdeInicial = abonadosCCBusiness.obtenerFecDesdeInicial(abonado);
                            if (fecDesdeInicial == null) {
                                fecDesdeInicial = abonado.getFecDesde();
                            }

                            if (UtilsEnum.instance.compararFechas(abonado.getFecInstalacion(), fecDesdeInicial) <= 0) {
                                if (UtilsEnum.instance.compararFechas(fecBaja, abonado.getFecInstalacion()) < 0) {
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                    UtilsMessagesEnum.instance.getMessage(
                                                            FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_INF_INSTA,
                                                            new SimpleDateFormat("dd/MM/yyyy").format(abonado.getFecInstalacion()))));
                                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                                    valido = false;
                                }
                            } else {
                                if (UtilsEnum.instance.compararFechas(fecBaja, fecDesdeInicial) < 0) {
                                    FacesContext.getCurrentInstance().addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                    UtilsMessagesEnum.instance.getMessage(
                                                            FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_INF_DESDE,
                                                            new SimpleDateFormat("dd/MM/yyyy").format(fecDesdeInicial))));
                                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                                    valido = false;
                                }
                            }
                        } else {
                            if (UtilsEnum.instance.compararFechas(fecBaja, abonado.getFecDesde()) < 0) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                UtilsMessagesEnum.instance.getMessage(
                                                        FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_INF_DESDE,
                                                        new SimpleDateFormat("dd/MM/yyyy").format(abonado.getFecDesde()))));
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                                valido = false;
                            }
                        }

                    }

                }
            }
        }
        return valido;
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

    private boolean abonadoConHijosActivos(AbonadosCCDTO rootSubscriber, StringBuilder abonadosAsociados) {
        boolean hijosActivos = false;
        try {
            List<AbonadosCCDTO> listadoHijos = abonadosCCBusiness.getChilds(new AbonadosCCDTO(rootSubscriber.getId()));

            if (listadoHijos != null && !listadoHijos.isEmpty()) {

                for (AbonadosCCDTO abonadosCCDTO : listadoHijos) {
                    if (abonadosCCDTO.getFecBaja() == null) {
                        abonadosAsociados.append(abonadosCCDTO.getTxtTerminal() + ",");
                        hijosActivos = true;
                        // break; no es necesario porque así imprimimos todos los hijos activos.
                    }
                }

            }
        } catch (Exception ex) {

            logger.error(ex.getMessage(), ex);
        }
        return hijosActivos;
    }

    private boolean validarFechaBajaMes() {
        GregorianCalendar gc = new GregorianCalendar();
        gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
        gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
        if (UtilsEnum.instance.compararFechas(fecBaja, gc.getTime()) <= 0) {
            return false;
        }
        return true;
    }

    public void cancelarBajaAbonado(ActionEvent evt) {
        mostrarBajaAbonado = false;
        mostrarAvisoBajaAbonado = false;
    }

    public void bajaDirecta(ActionEvent event) {
        try {
            mostrarAvisoBajaAbonado = false;

            if (mostrarAvisoPenalizacion || !tienePermanencia(fecBaja)) {

                AbonadosCCDTO abn = new AbonadosCCDTO();
                if (abonado.getPenalizacion() != null) {
                    abn.setPenalizacion(abonado.getPenalizacion());
                }
                abn.setId(abonado.getId());
                abn.setFecBaja(fecBaja);
                abn.setFecDesde(abonado.getFecDesde());
                abn.setFecInstalacion(abonado.getFecInstalacion());
                abn.setPaquete(abonado.getPaquete());
                abn.setPlanTarifario(abonado.getPlanTarifario());
                abn.setTxtTerminal(abonado.getTxtTerminal());
                abn.setCliente(clienteDTO);

                abn.setAbonadoObs(new AbonadoObsCCDTO());
                abn.getAbonadoObs().setAbonado(abn);
                abn.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
                abn.getAbonadoObs().getMotivo().setId(codMotivo);
                abn.getAbonadoObs().setCodSec(null); // se calcula sólo
                abn.getAbonadoObs().setFecOperacion(null);
                abn.getAbonadoObs().setOperacion(AbonadoObsOperacionEnum.BAJA);
                abn.getAbonadoObs().setTxtObservacion(observaciones);

                abn.setIdProvision(abonado.getPPGID());
                abn.setCodProvision(abonado.getCodProvision());

                abonadosCCBusiness.bajaAbonado(abn);
                if (abn.getNotificaciones() != null && !abn.getNotificaciones().isEmpty()) {
                    for (IncidenciasPasosSPDTO n : abn.getNotificaciones())
                        incidenciasPasosSPBusiness.lanzarNotificaciones(n);
                }

                mostrarBajaAbonado = false;

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                // actualizar los valores para reflejarlo en la interfaz de usuario sin lanzar otra query a bbdd
                abonado.setFecBaja(fecBaja);
                abonado.setPenalizacion(null);
                abonado.setCodSec(abonadosCCBusiness.obtenerCodSec(abn));
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_ABONADO_BAJA, abonado.getTxtTerminal())));
            } else {
                llamarAccionPenalizacionDe = 1;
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

    public void cancelarBajaDirecta(ActionEvent event) {
        mostrarAvisoBajaAbonado = false;
    }

    private String preparaRehabilitarAbonado(AbonadosSClientesDTO abonado) {
        outcome = null;
        try {
            this.abonado = abonado;
            MotivosOperGEDTO filtro = new MotivosOperGEDTO();
            filtro.setCodOperacion(MotivosOperEnum.REHABILITAR_ABONADO.getValue()); // BAJA
            motivos = UtilsEnum.instance.parser2SelectItem(motivosOperGEBusiness.find(filtro));
            facturarAlta = Boolean.FALSE;
            observaciones = null;
            fecBaja = new Date();
            mostrarRehabilitar = true;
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

    public void rehabilitarAbonado(ActionEvent event) {
        try {

            boolean valido = true;

            if (fecBaja == null) {
                // El campo fecha de baja es obligatorio
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_OPERACION)));
                valido = false;

            } else {

                ParamGSDTO paramLimitador = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LIMITADOR_DIAS_HAB_ABONADO);

                if (paramLimitador != null && !StringUtils.isBlank(paramLimitador.getValor())) {

                    Date fechaLimite = obtenerFechaLimite(Integer.parseInt(paramLimitador.getValor()));

                    if (fecBaja.before(fechaLimite)) {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_LIMITADOR_DIAS,
                                                new SimpleDateFormat("dd/MM/yyyy").format(fecBaja))));
                        valido = false;
                    }

                }

            }

            if (valido) {

                AbonadosCCDTO abn = new AbonadosCCDTO();
                abn.setAbonadoObs(new AbonadoObsCCDTO());
                abn.getAbonadoObs().setAbonado(abn);
                abn.setId(abonado.getId());
                abn.setTxtTerminal(abonado.getTxtTerminal());
                abn.setFecBaja(fecBaja);
                abn.setAbonadoObs(new AbonadoObsCCDTO());
                abn.getAbonadoObs().setAbonado(abn);
                abn.getAbonadoObs().setMotivo(new MotivosOperGEDTO());
                abn.getAbonadoObs().getMotivo().setId(codMotivo);
                abn.getAbonadoObs().setCodSec(null); // se calcula sólo
                abn.getAbonadoObs().setFecOperacion(fecBaja);
                abn.getAbonadoObs().setOperacion(AbonadoObsOperacionEnum.REHABILITAR);
                abn.getAbonadoObs().setTxtObservacion(observaciones);
                abn.setIndFacturacion(Boolean.TRUE.equals(this.facturarAlta) ? 1 : 0);
                abn.setCliente(clienteDTO);
                abn.setCodProvision(abonado.getCodProvision());
                abn.setIdProvision(abonado.getPPGID());

                validarOnlyBonificacion(abonado);
                abonadosCCBusiness.rehabilitarAbonado(abn);
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_ABONADO_REHABILITAR, abonado.getTxtTerminal())));
                // actualizar datos prioritarios para el refresco de la pantlla.
                abonado.setFecBaja(null);
                abonado.setFecHasta(null);
                abonado.setFecDesde(fecBaja);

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

    public void cancelarRehabilitarAbonado(ActionEvent event) {
        mostrarRehabilitar = false;
    }

    private String anularBajaAbonado(AbonadosSClientesDTO abonado) {
        outcome = null;
        if (abonado != null) {
            try {
                validarOnlyBonificacion(abonado);
                abonado.setIdProvision(abonado.getPPGID());
                abonadosCCBusiness.anularBajaAbonado(abonado);

                abonado.setFecBaja(null);
                abonado.setFecHasta(null);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SUCESS_ABONADO_ANULAR_BAJA, abonado.getTxtTerminal())));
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
     * @param abonado
     * @throws BusinessException
     * @throws RuleException
     */
    private void validarOnlyBonificacion(AbonadosCCDTO abonado) throws BusinessException, RuleException {
        if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), "OnlyCable")) {
            AbonadoServicioCCDTO ele = new AbonadoServicioCCDTO();
            ele.setAbonado(abonado);
            Long val = abonadoServicioCCBusiness.validarBonificaionOnly(ele);
            if (val != null && val.longValue() > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_SERV_BONI));
            }
        }
    }

    private String desinstalarAbonado(AbonadosCCDTO abonado) {
        outcome = null;
        if (abonado.getFecInstalacion() != null) {
            try {
                abonadosCCBusiness.desinstalar(abonado);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ABONADO_DESINSTALAR)));
                abonado.setFecInstalacion(null);
            } catch (BusinessException e) {
                abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    public String preparaObservacionesAbonados(AbonadosSClientesDTO dto) {
        outcome = null;
        AbonadoObsCCDTO filtro = new AbonadoObsCCDTO();
        filtro.setAbonado(dto);
        this.abonado = dto;
        try {
            abonado.setObservaciones(abonadoObsCCBusiness.find(filtro));
            mostrarObservacionesAboandos = true;
        } catch (BusinessException e) {
            abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    public void activarBloqueo(ActionEvent evt) {
        try {
            clienteBloqueado.setCodCliente(clienteDTO.getCodCliente());
            clienteBloqueoCCBusiness.create(clienteBloqueado);
            clienteDTO.setBloqueado(true);
            mostrarBloqueo = false;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } catch (BusinessException e) {
            abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            abonado.setObservaciones(new ArrayList<AbonadoObsCCDTO>());
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cancelarBloqueo() {
        try {
            ClienteBloqueoCCDTO clblq = new ClienteBloqueoCCDTO();
            clblq.setCodCliente(clienteDTO.getCodCliente());
            clienteBloqueoCCBusiness.delete(clblq);
            clienteDTO.setBloqueado(false);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String anteriorCliente() {
        String outcome = null;
        if (prevCliente != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + prevCliente;
        }
        return outcome;

    }

    public String siguienteCliente() {
        String outcome = null;
        if (nextCliente != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + nextCliente;
        }
        return outcome;
    }

    public void enableRadius(ActionEvent evt) {
        try {
            RadiusDTO rdto = new RadiusDTO();
            /*
             * No hacemos la búsqueda del atributo en los atributos del objeto global abonado porque ahí sólo están los atributos que se muestra en
             * pantalla, si no se muestra en patalla no estarán
             */
            AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                    .findById(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

            if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getName())) {
                rdto.setUsername(abonadoAtributo.getName());

                radiusBusiness.enable(rdto);
                abonado.setRadiusActive(Boolean.TRUE);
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

    public void disableRadius(ActionEvent evt) {
        try {
            RadiusDTO rdto = new RadiusDTO();
            /*
             * No hacemos la búsqueda del atributo en los atributos del objeto global abonado porque ahí sólo están los atributos que se muestra en
             * pantalla, si no se muestra en patalla no estarán
             */
            AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                    .findById(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

            if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getName())) {
                rdto.setUsername(abonadoAtributo.getName());

                radiusBusiness.disable(rdto);
                abonado.setRadiusActive(Boolean.FALSE);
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

    public void radiusBaja(ActionEvent evt) {
        try {
            RadiusDTO rdto = new RadiusDTO();
            /*
             * No hacemos la búsqueda del atributo en los atributos del objeto global abonado porque ahí sólo están los atributos que se muestra en
             * pantalla, si no se muestra en patalla no estarán
             */
            AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                    .findById(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

            if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getName())) {
                rdto.setUsername(abonadoAtributo.getName());

                radiusBusiness.delete(rdto);

                abonadoAtributo = new AbonadoAtributoCCDTO();
                abonadoAtributo.setAbonado(abonado);
                abonadoAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER));

                abonadoAtributoCCBusiness.delete(abonadoAtributo);

                abonadoAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_PASS));
                abonadoAtributoCCBusiness.delete(abonadoAtributo);

                abonado.setRadius(Boolean.FALSE);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RADIUS_BAJA, abonado.getTxtTerminal())));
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

    public void cerrarObservacionesAbonado(ActionEvent evt) {
        mostrarObservacionesAboandos = false;
    }

    public void formularioCentinela() {
        if (!StringUtils.isBlank(urlCentinela)) {
            // inicializamos
            clienteMacs = null;
            centinelaMAC = null;

            try {
                AbonadoArticuloCCDTO filtro = new AbonadoArticuloCCDTO();
                List<AbonadoArticuloCCDTO> listArticulos = null;

                filtro.setAbonado(new AbonadosCCDTO());
                filtro.getAbonado().setCliente(clienteDTO);
                listArticulos = abonadoArticuloCCBusiness.obtenerMacClientes(filtro);

                filtro = null;

                if (listArticulos != null && !listArticulos.isEmpty()) {
                    clienteMacs = new ArrayList<SelectItem>();
                    if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), "Caravaca")) {
                        for (AbonadoArticuloCCDTO item : listArticulos) {
                            if (UtilsEnum.instance.validarMAC(item.getNumSerie())) {
                                clienteMacs
                                        .add(new SelectItem(item.getNumSerie(), StringUtils.trim(item.getName() + " - MAC: " + item.getNumSerie())));
                            }
                        }
                    } else {
                        for (AbonadoArticuloCCDTO item : listArticulos) {
                            if (UtilsEnum.instance.validarMAC(item.getRefArticulo())) {
                                clienteMacs.add(
                                        new SelectItem(item.getRefArticulo(), StringUtils.trim(item.getName() + " - MAC: " + item.getRefArticulo())));
                            }
                        }
                    }
                }
                listArticulos = null;

                if (clienteMacs != null && !clienteMacs.isEmpty()) {
                    mostrarFormularioCentinela = true;
                } else {
                    mostrarFormularioCentinela = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_CENTINELA_NO_MACS)));
                }
            } catch (BusinessException e) {
                mostrarObservacionesAboandos = false;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void cerrarFormularioCentinela() {
        this.mostrarFormularioCentinela = false;
    }

    public void obtenerURLCentinela() {
        if (!StringUtils.isBlank(centinelaMAC)) {
            this.mostrarFormularioCentinela = false;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            try {
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN,
                        urlCentinela + URLEncoder.encode(StringUtils.trim(centinelaMAC), "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, urlCentinela + StringUtils.trim(centinelaMAC));
            }
        }
    }

    public void clearpassLazzyLoad(ActionEvent evt) {
        AbonadosSClientesDTO ab = FacesContext.getCurrentInstance().getApplication().evaluateExpressionGet(FacesContext.getCurrentInstance(),
                "#{cc.attrs.bean}", AbonadosSClientesDTO.class);
        if (clearpass) {
            try {
                ClearPassDTO clp = clearPassBean.obtenerUsuario(ab);
                if (clp != null) {
                    ab.setClpEnable(clp.isEnable());
                    ab.setClpExiste(true);
                } else {
                    ab.setClpExiste(false);
                }
                ab.setMostrarEliminarEndPoint((codPaqueteEndPoint != null
                        && es.gossan.core.jsf.validator.EmailValidator.getInstance()
                                .validarMail(StringUtils.trim(StringUtils.replace(ab.getTxtTerminal(), "PUNTO WIFI", "")))
                        && ab.getPaquete() != null && ab.getPaquete().getId() != null
                        && ab.getPaquete().getId().longValue() == codPaqueteEndPoint.longValue()));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    public void altaClearPass() {
        this.clearPassBean.abrirPopup(abonado, true);
    }

    public void edicionClearPass() {
        this.clearPassBean.abrirPopup(abonado, false);
    }

    public void habilitarClearPass(ActionEvent evt) {
        if (abonado != null) {
            this.clearPassBean.habilitar(abonado);
        }
    }

    public void deshabilitarClearPass(ActionEvent evt) {
        if (abonado != null) {
            this.clearPassBean.deshabilitar(abonado);
        }
    }

    public void eliminarEndPoint(ActionEvent evt) {
        if (abonado != null) {
            this.clearPassBean.eliminarEndPoint(abonado);
        }
    }

    public void mostrarPopupArticulos() {
        mostrarArticulos = true;

        if (listArticulos == null) {
            listArticulos = new ArrayList<>();

            try {

                if (list != null && !list.isEmpty()) {

                    AbonadoArticuloCCDTO filtro = null;
                    for (AbonadosCCDTO ele : list) {
                        filtro = new AbonadoArticuloCCDTO(ele.getId(), null, null);
                        filtro.setArticuloIdentificaAbonado(Boolean.FALSE);
                        ele.setArticulos(abonadoArticuloCCBusiness.find(filtro));
                        if (ele.getArticulos() != null) {
                            for (AbonadoArticuloCCDTO abdto : ele.getArticulos()) {
                                abdto.setAbonado(ele);
                                listArticulos.add(new WrapperDTO<>(abdto, false));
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
    }

    public void cerarPopupArticulos(ActionEvent evt) {
        mostrarArticulos = false;
    }

    public String crearFacturaArticulos() {
        String outcome = null;
        if (listArticulos != null && !listArticulos.isEmpty()) {

            boolean checked = false;
            StringBuilder sbuild = new StringBuilder();
            for (WrapperDTO<AbonadoArticuloCCDTO, Boolean> ele : listArticulos) {
                if (Boolean.TRUE.equals(ele.getValue())) {
                    sbuild.append(FacturaInmediata.FACTURA_ARTICULO_SEPARATOR_CHARS).append(ele.getDto().getArticulo().getId());

                    sbuild.append(FacturaInmediata.FACTURA_ARTICULO_SEPARATON_CHARS_ID_OTHER);

                    if (ele.getDto().getRefArticulo() == null)
                        sbuild.append(StringUtils.EMPTY);
                    else
                        sbuild.append(ele.getDto().getRefArticulo());

                    sbuild.append(FacturaInmediata.FACTURA_ARTICULO_SEPARATON_CHARS_ID_OTHER);

                    if (ele.getDto().getNumSerie() == null)
                        sbuild.append(StringUtils.EMPTY);
                    else
                        sbuild.append(ele.getDto().getNumSerie());

                    checked = true;
                }
            }
            if (checked) {
                outcome = new StringBuilder(StaticRed.FACTURAS_INMEDIATA).append(StaticRed.JSF_STATIC_REDIRECT)
                        .append(AttributeEnum.ART.name().toLowerCase()).append("=").append(sbuild.substring(1)).append(StaticRed.AND)
                        .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(clienteDTO.getId()).toString();
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ABONADO_FACT_ARTICULOS)));
            }
        }
        return outcome;
    }

    private String mostrarDatosConexion(Long codAbonado) {
        outcome = null;
        mostrarSFW = false;
        if (!StringUtils.isBlank(urlConnSafeView)) {
            try {
                HttpClient httpclient = null;
                if (StringUtils.startsWithIgnoreCase(urlConnSafeView.toLowerCase().trim(), "https")) {
                    httpclient = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    httpclient = new DefaultHttpClient();
                }
                // Prepare a request object
                HttpGet httpget = new HttpGet(urlConnSafeView.toString() + String.valueOf(codAbonado));

                // Execute the request
                HttpResponse response = httpclient.execute(httpget);

                // Get hold of the response entity
                HttpEntity entity = response.getEntity();

                // If the response does not enclose an entity, there is no need
                // to worry about connection release
                if (entity != null) {
                    InputStream instream = entity.getContent();
                    if (instream != null) {
                        dataConnSafeView = new String(IOUtils.toByteArray(instream));
                    }
                }
                mostrarSFW = true;
            } catch (Exception ex) {
                logger.error(new BusinessException(ex.getMessage(), ex));
            }
        }
        return outcome;
    }

    private void deshacerJerarquia() {
        try {
            clienteCCBusiness.deshacerJerarquia(clienteDTO);
            clienteDTO.setTieneJerarquia(false);
            clienteDTO.setCodClienteP(null);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_BREAK_HIERARCHY)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void preparaDesinstalarArticulos(ActionEvent e) {
        articuloADesinstalar = (AbonadoArticuloCCDTO) e.getComponent().getAttributes().get("ele");
        if (articuloADesinstalar != null && genCargoExtra) {
            try {
                if (articuloADesinstalar.getCargosExtra() != null && articuloADesinstalar.getCargosExtra().getId() != null
                        && articuloADesinstalar.getCargosExtra().getCodAbonado() == null) {
                    articuloADesinstalar.setCargosExtra(cargosBIBusiness.findById(articuloADesinstalar.getCargosExtra()));
                    articuloADesinstalar.setNumUnidades(articuloADesinstalar.getCargosExtra().getNumUnidades());
                }
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            } catch (RuleException ex) {
                logger.debug(ex.getMessage(), ex);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
            }
        }
    }

    public void desinstalarArticulos(ActionEvent e) {
        if (articuloADesinstalar != null) {
            if (fecDesInstalarArticulo != null) {

                // es.gossan.gosbilling.cc.abonado.validacion.fecha.desinstalacion = No se puede informar una fecha de desinstalaci\u00F3n sin
                // informar la fecha de instalaci\u00F3n
                // es.gossan.gosbilling.cc.abonado.validacion.fecha.install.desinstall
                AbonadosCCDTO ab = articuloADesinstalar.getAbonado();
                articuloADesinstalar.setAbonado(null);
                AbonadoArticuloCCDTO clon = UtilsEnum.instance.clone(articuloADesinstalar);
                articuloADesinstalar.setAbonado(ab);
                ab = null;
                clon.setFecDesinst(fecDesInstalarArticulo);
                List<AbonadoArticuloCCDTO> listadoArticulos = Arrays.asList(clon);

                if (ValidarArticuloAbonado.newInstance(genCargoExtra).validar(FacesContext.getCurrentInstance(), listadoArticulos)) {

                    articuloADesinstalar.setFecDesinst(fecDesInstalarArticulo);
                    articuloADesinstalar.getAbonado().setArticulos(Arrays.asList(articuloADesinstalar));
                    try {
                        abonadosCCBusiness.modificarArticulosAbonados(articuloADesinstalar.getAbonado());
                        fecDesInstalarArticulo = null;
                        articuloADesinstalar = null;
                    } catch (BusinessException be) {
                        articuloADesinstalar.setFecDesinst(null);
                        logger.error(be.getMessage(), be);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(be.getMessage())));
                    } catch (RuleException ex) {
                        articuloADesinstalar.setFecDesinst(null);
                        logger.debug(ex.getMessage(), ex);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
                    }
                }

            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FECHA_DESINSTALACION_OBL)));
            }

        }
    }

    public void cerarConnSafeView(ActionEvent evt) {
        mostrarSFW = false;
    }

    private String altaIPTV(AbonadosSClientesDTO ab) {
        outcome = null;
        if (iptvActivo) {
            try {
                IPTVIntegrationDTO user = new IPTVIntegrationDTO(ab.getTxtTerminal());
                user.setName(StringUtils.trim(clienteDTO.getTxtNombre()));
                String lastName = "";
                if (!StringUtils.isBlank(clienteDTO.getTxtApellido())) {
                    lastName += clienteDTO.getTxtApellido() + " ";
                }
                if (!StringUtils.isBlank(clienteDTO.getTxtLastApellido())) {
                    lastName += clienteDTO.getTxtLastApellido();
                }
                user.setLastName(StringUtils.trim(lastName));
                lastName = null;

                iptvIntegrationBusiness.createUser(user);
                ab.setTxtTerminal(user.getTxtTerminal());
                generarDescripcionAbonado(ab);
                abonadosCCBusiness.actualizarAboandoIPTV(ab);
                ab.setIptvExiste(true);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ITV_ALTA, String.valueOf(clienteDTO.getId()))));
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            } catch (RuleException ex) {
                logger.debug(ex.getMessage(), ex);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
            }
        }
        return outcome;
    }

    private String actualizarIPTV(AbonadosSClientesDTO ab) {
        outcome = null;
        if (iptvActivo) {
            try {
                IPTVIntegrationDTO iptv = new IPTVIntegrationDTO(ab.getTxtTerminal());
                iptv.setServices(abonadosCCBusiness.obtenerTodoServiciosOpcionales(ab));
                iptvIntegrationBusiness.createUserPackage(iptv);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ITV_ACTUALIZAR, String.valueOf(clienteDTO.getId()))));
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            } catch (RuleException ex) {
                logger.debug(ex.getMessage(), ex);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
            }
        }
        return outcome;
    }

    private String eliminarIPTV(AbonadosSClientesDTO ab) {
        outcome = null;
        if (iptvActivo) {
            try {
                iptvIntegrationBusiness.deleteUser(new IPTVIntegrationDTO(ab.getTxtTerminal()));
                ab.setIptvExiste(false);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ITV_ELIMINAR, String.valueOf(clienteDTO.getId()))));
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
        }
        return outcome;
    }

    private void mmAltaCliente() {
        try {
            masMovilBusiness.createCustomer(clienteDTO);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE, String.valueOf(clienteDTO.getId()))));
            mmExists = true;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void mmActualizarCliente() {
        try {
            if (mmExists && StringUtils.isBlank(mmRefCliente)) {
                List<ClienteTelfoniaDTO> clist = masMovilBusiness.findCustomer(clienteDTO);
                if (clist != null && clist.size() == 1) {
                    mmRefCliente = clist.get(0).getReferencia();
                }
            }
            if (!StringUtils.isBlank(mmRefCliente)) {
                masMovilBusiness.updateCustomer(mmRefCliente, clienteDTO);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE, String.valueOf(clienteDTO.getId()))));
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

    public void mmEliminarCliente() {
        try {
            if (mmExists && StringUtils.isBlank(mmRefCliente)) {
                List<ClienteTelfoniaDTO> clist = masMovilBusiness.findCustomer(clienteDTO);
                if (clist != null && clist.size() == 1) {
                    mmRefCliente = clist.get(0).getReferencia();
                }
            }
            if (!StringUtils.isBlank(mmRefCliente)) {
                masMovilBusiness.deleteCustomer(mmRefCliente);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE, String.valueOf(clienteDTO.getId()))));
                mmExists = false;
                mmRefCliente = null;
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

    private void altaSage() {
        try {
            if (!clienteCCBusiness.esClientePotencial(this.clienteDTO)) {
                serviciosClienteSage.alta(clienteDTO);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_CREADO)));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_CLIENTEPOTENCIAL)));
            }
        } catch (GSException e) {
            if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                for (String msg : e.getErrores())
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
            } else {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_SAGE.getCode())));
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

    private void actualizarSage() {
        try {

            sageClient = serviciosClienteSage.gossan2sageClient(clienteDTO, idSAGE, nContratoSAGE);
            try {
                sageContext.actualizarCliente(sageClient);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_SAGE_ACTUALIZADO)));
            } catch (GSException e) {
                if (e.getErrores() != null && !e.getErrores().isEmpty()) {
                    for (String msg : e.getErrores())
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, msg));
                } else {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_SAGE.getCode())));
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

    private void preparaEliminarSage() {
        sageClient.setCodCliente(clienteDTO.getCodCliente());
        confirmarBajaSage = true;
    }

    public void cancelarEliminarSage(ActionEvent evt) {
        confirmarBajaSage = false;
    }

    public void eliminarSeafile(ActionEvent ev) {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                RequestSeafileDTO request = new RequestSeafileDTO();
                request.setUrlBase(param.getValor());
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SEAFILE_TOKEN);
                request.setTokenId(param.getValor());
                request.setDto(new SeafileDTO());
                request.getDto().setEmail(abonado.getTxtAlias());

                seafileBusiness.deleteUser(request);
                abonado.setExistseafile(false);
                abonado.setActiveSeafile(false);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void actualizarAire() {
        if (aireActive) {
            try {
                ErrorDTO err = aireBusiness.modifyUser(clienteDTO);
                if (err != null && Boolean.TRUE.equals(err.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.getMessage()));
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_EDITAR, "AIRENETWORK")));
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    private String cancelarSolicitudAIRE(AbonadosSClientesDTO ab) {
        outcome = null;
        if (aireActive) {
            try {
                aireBusiness.canclearSolicitud(ab);
                ab.setActiveAire(false);
                ab.setSolicitud(false);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_EDITAR, "AIRENETWORK")));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
        return outcome;
    }

    private void altaKrill() {
        es.gossan.services.dto.krillws.CustomerDTO krillCustomer = new es.gossan.services.dto.krillws.CustomerDTO();

        if (clienteDTO.getDirecciones() != null && !clienteDTO.getDirecciones().isEmpty()) {
            DireccionCCDTO dir = null;
            for (DireccionClienteCCDTO d : clienteDTO.getDirecciones()) {
                if (d.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.INSTALACION.getValor())) {
                    dir = d.getDireccion();
                    break;
                }
            }
            if (dir != null) {
                krillCustomer.setAddress(DireccionCCConverter.generarCalle(dir));
                krillCustomer.setCity(dir.getLocalidad().getName());
                krillCustomer.setCountry(dir.getLocalidad().getPaisGEDTO().getName());
                krillCustomer.setPostalcode(dir.getCodPostal());
                krillCustomer.setLongitude(dir.getTxtCoordenadasY());
                krillCustomer.setLatitude(dir.getTxtCoordenadasX());
            }
        }
        krillCustomer.setExternal_id(String.valueOf(clienteDTO.getId()));
        krillCustomer.setName(clienteDTO.getTxtNombre());
        String surname = clienteDTO.getTxtApellido();
        if (!StringUtils.isBlank(clienteDTO.getTxtLastApellido())) {
            if (!StringUtils.isBlank(surname)) {
                surname += " " + clienteDTO.getTxtLastApellido();
            } else {
                surname = clienteDTO.getTxtLastApellido();
            }
        }
        krillCustomer.setSurname(surname);
        es.gossan.core.dto.ErrorDTO err = krillBusiness.createCustomer(krillCustomer);
        krillActivo = true;
        if (Boolean.TRUE.equals(err.getError())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        }
    }

    public void costeTotalPaqueteContratadoConsultaChange(AjaxBehaviorEvent event) {
        try {
            costeTotalCliente = 0d;

            for (AbonadosSClientesDTO abonadosSClientesLoop : list) {
                calcularCosteTotalAbonado(abonadosSClientesLoop);

                actualizarCosteTotalCliente(abonadosSClientesLoop);

                generarDescripcionAbonado(abonadosSClientesLoop);
            }
        } catch (BusinessException e) {
            logger.error(e);
        }
    }

    private void inicializarCosteTotalPaqueteContratadoConsulta() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COSTE_TOTAL_PAQUETE_CONTRATADO_CONSULTA);

        if (param != null) {
            costeTotalPaqueteContratadoConsulta = CosteTotalPaqueteContratadoConsultaEnum.fromValue(Integer.parseInt(param.getValor()));
        }

        if (costeTotalPaqueteContratadoConsulta == null)
            costeTotalPaqueteContratadoConsulta = CosteTotalPaqueteContratadoConsultaEnum.ACTUAL;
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
     * @return the clienteDTO
     */
    public ClienteCCDTO getClienteDTO() {
        return clienteDTO;
    }

    /**
     * @param clienteDTO
     *            the clienteDTO to set
     */
    public void setClienteDTO(ClienteCCDTO clienteDTO) {
        this.clienteDTO = clienteDTO;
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
     * @return the filtro
     */
    public String getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the incidenciasSPBusiness
     */
    public IIncidenciasSPBusiness getIncidenciasSPBusiness() {
        return incidenciasSPBusiness;
    }

    /**
     * @param incidenciasSPBusiness
     *            the incidenciasSPBusiness to set
     */
    public void setIncidenciasSPBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        this.incidenciasSPBusiness = incidenciasSPBusiness;
    }

    /**
     * @return the viewFacturaBIBusiness
     */
    public IViewFacturaBIBusiness getViewFacturaBIBusiness() {
        return viewFacturaBIBusiness;
    }

    /**
     * @param viewFacturaBIBusiness
     *            the viewFacturaBIBusiness to set
     */
    public void setViewFacturaBIBusiness(IViewFacturaBIBusiness viewFacturaBIBusiness) {
        this.viewFacturaBIBusiness = viewFacturaBIBusiness;
    }

    /**
     * @return the mostrarConfirmacionEliminar
     */
    public boolean isMostrarConfirmacionEliminar() {
        return mostrarConfirmacionEliminar;
    }

    /**
     * @return the passwdConfirmacion
     */
    public String getPasswdConfirmacion() {
        return passwdConfirmacion;
    }

    /**
     * @param mostrarConfirmacionEliminar
     *            the mostrarConfirmacionEliminar to set
     */
    public void setMostrarConfirmacionEliminar(boolean mostrarConfirmacionEliminar) {
        this.mostrarConfirmacionEliminar = mostrarConfirmacionEliminar;
    }

    /**
     * @param passwdConfirmacion
     *            the passwdConfirmacion to set
     */
    public void setPasswdConfirmacion(String passwdConfirmacion) {
        this.passwdConfirmacion = passwdConfirmacion;
    }

    /**
     * @return the mostrarBajaAbonado
     */
    public boolean isMostrarBajaAbonado() {
        return mostrarBajaAbonado;
    }

    /**
     * @return the avisoBaja
     */
    public String getAvisoBaja() {
        return avisoBaja;
    }

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @return the motivos
     */
    public List<SelectItem> getMotivos() {
        return motivos;
    }

    /**
     * @return the codMotivo
     */
    public Long getCodMotivo() {
        return codMotivo;
    }

    /**
     * @return the observaciones
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * @param mostrarBajaAbonado
     *            the mostrarBajaAbonado to set
     */
    public void setMostrarBajaAbonado(boolean mostrarBajaAbonado) {
        this.mostrarBajaAbonado = mostrarBajaAbonado;
    }

    /**
     * @param avisoBaja
     *            the avisoBaja to set
     */
    public void setAvisoBaja(String avisoBaja) {
        this.avisoBaja = avisoBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @param motivos
     *            the motivos to set
     */
    public void setMotivos(List<SelectItem> motivos) {
        this.motivos = motivos;
    }

    /**
     * @param codMotivo
     *            the codMotivo to set
     */
    public void setCodMotivo(Long codMotivo) {
        this.codMotivo = codMotivo;
    }

    /**
     * @param observaciones
     *            the observaciones to set
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    /**
     * @return the motivosOperGEBusiness
     */
    public IMotivosOperGEBusiness getMotivosOperGEBusiness() {
        return motivosOperGEBusiness;
    }

    /**
     * @param motivosOperGEBusiness
     *            the motivosOperGEBusiness to set
     */
    public void setMotivosOperGEBusiness(IMotivosOperGEBusiness motivosOperGEBusiness) {
        this.motivosOperGEBusiness = motivosOperGEBusiness;
    }

    /**
     * @return the mostrarAvisoBajaAbonado
     */
    public boolean isMostrarAvisoBajaAbonado() {
        return mostrarAvisoBajaAbonado;
    }

    /**
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param mostrarAvisoBajaAbonado
     *            the mostrarAvisoBajaAbonado to set
     */
    public void setMostrarAvisoBajaAbonado(boolean mostrarAvisoBajaAbonado) {
        this.mostrarAvisoBajaAbonado = mostrarAvisoBajaAbonado;
    }

    /**
     * @param message
     *            the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * @return the facturarAlta
     */
    public Boolean getFacturarAlta() {
        return facturarAlta;
    }

    /**
     * @return the mostrarRehabilitar
     */
    public boolean isMostrarRehabilitar() {
        return mostrarRehabilitar;
    }

    /**
     * @param facturarAlta
     *            the facturarAlta to set
     */
    public void setFacturarAlta(Boolean facturarAlta) {
        this.facturarAlta = facturarAlta;
    }

    /**
     * @param mostrarRehabilitar
     *            the mostrarRehabilitar to set
     */
    public void setMostrarRehabilitar(boolean mostrarRehabilitar) {
        this.mostrarRehabilitar = mostrarRehabilitar;
    }

    /**
     * @return the abonado
     */
    public AbonadosSClientesDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public void setAbonado(AbonadosSClientesDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the observacionesAbonado
     */
    public List<AbonadoObsCCDTO> getObservacionesAbonado() {
        return observacionesAbonado;
    }

    /**
     * @return the mostrarObservacionesAboandos
     */
    public boolean isMostrarObservacionesAboandos() {
        return mostrarObservacionesAboandos;
    }

    /**
     * @param observacionesAbonado
     *            the observacionesAbonado to set
     */
    public void setObservacionesAbonado(List<AbonadoObsCCDTO> observacionesAbonado) {
        this.observacionesAbonado = observacionesAbonado;
    }

    /**
     * @param mostrarObservacionesAboandos
     *            the mostrarObservacionesAboandos to set
     */
    public void setMostrarObservacionesAboandos(boolean mostrarObservacionesAboandos) {
        this.mostrarObservacionesAboandos = mostrarObservacionesAboandos;
    }

    /**
     * @return the abonadoObsCCBusiness
     */
    public IAbonadoObsCCBusiness getAbonadoObsCCBusiness() {
        return abonadoObsCCBusiness;
    }

    /**
     * @param abonadoObsCCBusiness
     *            the abonadoObsCCBusiness to set
     */
    public void setAbonadoObsCCBusiness(IAbonadoObsCCBusiness abonadoObsCCBusiness) {
        this.abonadoObsCCBusiness = abonadoObsCCBusiness;
    }

    /**
     * @return the cambiarAbonadoClienteBean
     */
    public CambiarAbonadoClienteBean getCambiarAbonadoClienteBean() {
        return cambiarAbonadoClienteBean;
    }

    /**
     * @param cambiarAbonadoClienteBean
     *            the cambiarAbonadoClienteBean to set
     */
    public void setCambiarAbonadoClienteBean(CambiarAbonadoClienteBean cambiarAbonadoClienteBean) {
        this.cambiarAbonadoClienteBean = cambiarAbonadoClienteBean;
    }

    /**
     * @return the carteraCOBusiness
     */
    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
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
     * @return the clienteBloqueado
     */
    public ClienteBloqueoCCDTO getClienteBloqueado() {
        return clienteBloqueado;
    }

    /**
     * @param clienteBloqueado
     *            the clienteBloqueado to set
     */
    public void setClienteBloqueado(ClienteBloqueoCCDTO clienteBloqueado) {
        this.clienteBloqueado = clienteBloqueado;
    }

    /**
     * @return the tiposBloqueos
     */
    public List<SelectItem> getTiposBloqueos() {
        return tiposBloqueos;
    }

    /**
     * @param tiposBloqueos
     *            the tiposBloqueos to set
     */
    public void setTiposBloqueos(List<SelectItem> tiposBloqueos) {
        this.tiposBloqueos = tiposBloqueos;
    }

    /**
     * @return the mostrarBloqueo
     */
    public boolean isMostrarBloqueo() {
        return mostrarBloqueo;
    }

    /**
     * @param mostrarBloqueo
     *            the mostrarBloqueo to set
     */
    public void setMostrarBloqueo(boolean mostrarBloqueo) {
        this.mostrarBloqueo = mostrarBloqueo;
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
     * @return the aleaBusiness
     */
    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    /**
     * @param aleaBusiness
     *            the aleaBusiness to set
     */
    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    /**
     * @return the nextCliente
     */
    public Long getNextCliente() {
        return nextCliente;
    }

    /**
     * @param nextCliente
     *            the nextCliente to set
     */
    public void setNextCliente(Long nextCliente) {
        this.nextCliente = nextCliente;
    }

    /**
     * @return the prevCliente
     */
    public Long getPrevCliente() {
        return prevCliente;
    }

    /**
     * @param prevCliente
     *            the prevCliente to set
     */
    public void setPrevCliente(Long prevCliente) {
        this.prevCliente = prevCliente;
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
     * @return the radiusBusiness
     */
    public IRadiusBusiness getRadiusBusiness() {
        return radiusBusiness;
    }

    /**
     * @param radiusBusiness
     *            the radiusBusiness to set
     */
    public void setRadiusBusiness(IRadiusBusiness radiusBusiness) {
        this.radiusBusiness = radiusBusiness;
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
     * @return the mostrarConfirmacionEliminarAbonado
     */
    public Boolean getMostrarConfirmacionEliminarAbonado() {
        return mostrarConfirmacionEliminarAbonado;
    }

    /**
     * @param mostrarConfirmacionEliminarAbonado
     *            the mostrarConfirmacionEliminarAbonado to set
     */
    public void setMostrarConfirmacionEliminarAbonado(Boolean mostrarConfirmacionEliminarAbonado) {
        this.mostrarConfirmacionEliminarAbonado = mostrarConfirmacionEliminarAbonado;
    }

    /**
     * @return the activeIndex
     */
    public String getActiveIndex() {
        return activeIndex;
    }

    /**
     * @param activeIndex
     *            the activeIndex to set
     */
    public void setActiveIndex(String activeIndex) {
        this.activeIndex = activeIndex;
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
     * @return the menucliente
     */
    public MenuModel getMenucliente() {
        return menucliente;
    }

    /**
     * @param menucliente
     *            the menucliente to set
     */
    public void setMenucliente(MenuModel menucliente) {
        this.menucliente = menucliente;
    }

    /**
     * @return the mostrarFormularioCentinela
     */
    public Boolean getMostrarFormularioCentinela() {
        return mostrarFormularioCentinela;
    }

    /**
     * @param mostrarFormularioCentinela
     *            the mostrarFormularioCentinela to set
     */
    public void setMostrarFormularioCentinela(Boolean mostrarFormularioCentinela) {
        this.mostrarFormularioCentinela = mostrarFormularioCentinela;
    }

    /**
     * @return the centinelaMAC
     */
    public String getCentinelaMAC() {
        return centinelaMAC;
    }

    /**
     * @param centinelaMAC
     *            the centinelaMAC to set
     */
    public void setCentinelaMAC(String centinelaMAC) {
        this.centinelaMAC = centinelaMAC;
    }

    /**
     * @return the clienteMacs
     */
    public List<SelectItem> getClienteMacs() {
        return clienteMacs;
    }

    /**
     * @param clienteMacs
     *            the clienteMacs to set
     */
    public void setClienteMacs(List<SelectItem> clienteMacs) {
        this.clienteMacs = clienteMacs;
    }

    /**
     * @return the urlCentinela
     */
    public String getUrlCentinela() {
        return urlCentinela;
    }

    /**
     * @param urlCentinela
     *            the urlCentinela to set
     */
    public void setUrlCentinela(String urlCentinela) {
        this.urlCentinela = urlCentinela;
    }

    /**
     * @return the clearpass
     */
    public boolean isClearpass() {
        return clearpass;
    }

    /**
     * @param clearpass
     *            the clearpass to set
     */
    public void setClearpass(boolean clearpass) {
        this.clearpass = clearpass;
    }

    /**
     * @return the clearPassBean
     */
    public ClearPassBean getClearPassBean() {
        return clearPassBean;
    }

    /**
     * @param clearPassBean
     *            the clearPassBean to set
     */
    public void setClearPassBean(ClearPassBean clearPassBean) {
        this.clearPassBean = clearPassBean;
    }

    /**
     * @return the mostrarAvisoEliminarRefSepa
     */
    public Boolean getMostrarAvisoEliminarRefSepa() {
        return mostrarAvisoEliminarRefSepa;
    }

    /**
     * @param mostrarAvisoEliminarRefSepa
     *            the mostrarAvisoEliminarRefSepa to set
     */
    public void setMostrarAvisoEliminarRefSepa(Boolean mostrarAvisoEliminarRefSepa) {
        this.mostrarAvisoEliminarRefSepa = mostrarAvisoEliminarRefSepa;
    }

    /**
     * @return the mostrarArticulos
     */
    public boolean isMostrarArticulos() {
        return mostrarArticulos;
    }

    /**
     * @param mostrarArticulos
     *            the mostrarArticulos to set
     */
    public void setMostrarArticulos(boolean mostrarArticulos) {
        this.mostrarArticulos = mostrarArticulos;
    }

    /**
     * @return the listArticulos
     */
    public List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> getListArticulos() {
        return listArticulos;
    }

    /**
     * @param listArticulos
     *            the listArticulos to set
     */
    public void setListArticulos(List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> listArticulos) {
        this.listArticulos = listArticulos;
    }

    /**
     * @return the showObs
     */
    public boolean isShowObs() {
        return showObs;
    }

    /**
     * @param showObs
     *            the showObs to set
     */
    public void setShowObs(boolean showObs) {
        this.showObs = showObs;
    }

    /**
     * @return the clientesHijos
     */
    public final List<ClienteCCDTO> getClientesHijos() {
        return clientesHijos;
    }

    /**
     * @param clientesHijos
     *            the clientesHijos to set
     */
    public final void setClientesHijos(List<ClienteCCDTO> clientesHijos) {
        this.clientesHijos = clientesHijos;
    }

    /**
     * @return the fieldNameCalsificacion
     */
    public final String getFieldNameCalsificacion() {
        return fieldNameCalsificacion;
    }

    /**
     * @param fieldNameCalsificacion
     *            the fieldNameCalsificacion to set
     */
    public final void setFieldNameCalsificacion(String fieldNameCalsificacion) {
        this.fieldNameCalsificacion = fieldNameCalsificacion;
    }

    /**
     * @return the servicios
     */
    public final List<AbonadosSClientesDTO> getServicios() {
        return servicios;
    }

    /**
     * @param servicios
     *            the servicios to set
     */
    public final void setServicios(List<AbonadosSClientesDTO> servicios) {
        this.servicios = servicios;
    }

    /**
     * @return the list
     */
    public final List<AbonadosSClientesDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<AbonadosSClientesDTO> list) {
        this.list = list;
    }

    /**
     * @return the ajaxMessage
     */
    public final String getAjaxMessage() {
        return ajaxMessage;
    }

    /**
     * @param ajaxMessage
     *            the ajaxMessage to set
     */
    public final void setAjaxMessage(String ajaxMessage) {
        this.ajaxMessage = ajaxMessage;
    }

    /**
     * @return the dataConnSafeView
     */
    public final String getDataConnSafeView() {
        return dataConnSafeView;
    }

    /**
     * @param dataConnSafeView
     *            the dataConnSafeView to set
     */
    public final void setDataConnSafeView(String dataConnSafeView) {
        this.dataConnSafeView = dataConnSafeView;
    }

    /**
     * @return the mostrarSFW
     */
    public final boolean isMostrarSFW() {
        return mostrarSFW;
    }

    /**
     * @param mostrarSFW
     *            the mostrarSFW to set
     */
    public final void setMostrarSFW(boolean mostrarSFW) {
        this.mostrarSFW = mostrarSFW;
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
     * @return the llamarServiciosSegundoPlano
     */
    public final boolean isLlamarServiciosSegundoPlano() {
        return llamarServiciosSegundoPlano;
    }

    /**
     * @param llamarServiciosSegundoPlano
     *            the llamarServiciosSegundoPlano to set
     */
    public final void setLlamarServiciosSegundoPlano(boolean llamarServiciosSegundoPlano) {
        this.llamarServiciosSegundoPlano = llamarServiciosSegundoPlano;
    }

    /**
     * @return the txtAnularBaja
     */
    public final String getTxtAnularBaja() {
        return txtAnularBaja;
    }

    /**
     * @param txtAnularBaja
     *            the txtAnularBaja to set
     */
    public final void setTxtAnularBaja(String txtAnularBaja) {
        this.txtAnularBaja = txtAnularBaja;
    }

    /**
     * @return the clienteAtributoCCBusiness
     */
    public final IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    /**
     * @param clienteAtributoCCBusiness
     *            the clienteAtributoCCBusiness to set
     */
    public final void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    /**
     * @return the showStyleObsCliente
     */
    public final String getShowStyleObsCliente() {
        return showStyleObsCliente;
    }

    /**
     * @param showStyleObsCliente
     *            the showStyleObsCliente to set
     */
    public final void setShowStyleObsCliente(String showStyleObsCliente) {
        this.showStyleObsCliente = showStyleObsCliente;
    }

    /**
     * @return the fecDesInstalarArticulo
     */
    public final Date getFecDesInstalarArticulo() {
        return fecDesInstalarArticulo;
    }

    /**
     * @param fecDesInstalarArticulo
     *            the fecDesInstalarArticulo to set
     */
    public final void setFecDesInstalarArticulo(Date fecDesInstalarArticulo) {
        this.fecDesInstalarArticulo = fecDesInstalarArticulo;
    }

    /**
     * @return the articuloADesinstalar
     */
    public final AbonadoArticuloCCDTO getArticuloADesinstalar() {
        return articuloADesinstalar;
    }

    /**
     * @param articuloADesinstalar
     *            the articuloADesinstalar to set
     */
    public final void setArticuloADesinstalar(AbonadoArticuloCCDTO articuloADesinstalar) {
        this.articuloADesinstalar = articuloADesinstalar;
    }

    /**
     * @return the cargosBIBusiness
     */
    public final ICargosBIBusiness getCargosBIBusiness() {
        return cargosBIBusiness;
    }

    /**
     * @param cargosBIBusiness
     *            the cargosBIBusiness to set
     */
    public final void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    /**
     * @return the iptvActivo
     */
    public final boolean isIptvActivo() {
        return iptvActivo;
    }

    /**
     * @param iptvActivo
     *            the iptvActivo to set
     */
    public final void setIptvActivo(boolean iptvActivo) {
        this.iptvActivo = iptvActivo;
    }

    /**
     * @return the iptvIntegrationBusiness
     */
    public final IIPTVIntegrationBusiness getIptvIntegrationBusiness() {
        return iptvIntegrationBusiness;
    }

    /**
     * @param iptvIntegrationBusiness
     *            the iptvIntegrationBusiness to set
     */
    public final void setIptvIntegrationBusiness(IIPTVIntegrationBusiness iptvIntegrationBusiness) {
        this.iptvIntegrationBusiness = iptvIntegrationBusiness;
    }

    /**
     * @return the iptvPRBusiness
     */
    public final IIPTVPRBusiness getIptvPRBusiness() {
        return iptvPRBusiness;
    }

    /**
     * @param iptvPRBusiness
     *            the iptvPRBusiness to set
     */
    public final void setIptvPRBusiness(IIPTVPRBusiness iptvPRBusiness) {
        this.iptvPRBusiness = iptvPRBusiness;
    }

    /**
     * @return the sageActivo
     */
    public final boolean isSageActivo() {
        return sageActivo;
    }

    /**
     * @param sageActivo
     *            the sageActivo to set
     */
    public final void setSageActivo(boolean sageActivo) {
        this.sageActivo = sageActivo;
    }

    /**
     * @return the estaEnSage
     */
    // public final boolean isEstaEnSage() {
    // return estaEnSage;
    // }

    /**
     * @param estaEnSage
     *            the estaEnSage to set
     */
    // public final void setEstaEnSage(boolean estaEnSage) {
    // this.estaEnSage = estaEnSage;
    // }

    /**
     * @return the confirmarBajaSage
     */
    public final boolean isConfirmarBajaSage() {
        return confirmarBajaSage;
    }

    /**
     * @param confirmarBajaSage
     *            the confirmarBajaSage to set
     */
    public final void setConfirmarBajaSage(boolean confirmarBajaSage) {
        this.confirmarBajaSage = confirmarBajaSage;
    }

    /**
     * @return the clienteActivoSage
     */
    // public final boolean isClienteActivoSage() {
    // return clienteActivoSage;
    // }

    /**
     * @param clienteActivoSage
     *            the clienteActivoSage to set
     */
    // public final void setClienteActivoSage(boolean clienteActivoSage) {
    // this.clienteActivoSage = clienteActivoSage;
    // }

    public ISeafileBusiness getSeafileBusiness() {
        return seafileBusiness;
    }

    public void setSeafileBusiness(ISeafileBusiness seafileBusiness) {
        this.seafileBusiness = seafileBusiness;
    }

    public final ServiciosClienteSageBean getServiciosClienteSage() {
        return serviciosClienteSage;
    }

    public final void setServiciosClienteSage(ServiciosClienteSageBean serviciosClienteSage) {
        this.serviciosClienteSage = serviciosClienteSage;
    }

    public boolean isClienteVinculadoEnFelix() {
        return clienteVinculadoEnFelix;
    }

    public void setClienteVinculadoEnFelix(boolean clienteVinculadoEnFelix) {
        this.clienteVinculadoEnFelix = clienteVinculadoEnFelix;
    }

    public IAireBusiness getAireBusiness() {
        return aireBusiness;
    }

    public void setAireBusiness(IAireBusiness aireBusiness) {
        this.aireBusiness = aireBusiness;
    }

    public boolean isAireActive() {
        return aireActive;
    }

    public void setAireActive(boolean aireActive) {
        this.aireActive = aireActive;
    }

    public boolean isExistAire() {
        return existAire;
    }

    public void setExistAire(boolean existAire) {
        this.existAire = existAire;
    }

    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public Double getCosteTotalCliente() {
        return costeTotalCliente;
    }

    public void setCosteTotalCliente(Double costeTotalCliente) {
        this.costeTotalCliente = costeTotalCliente;
    }

    public boolean isMontillaMikrotik() {
        return montillaMikrotik;
    }

    public void setMontillaMikrotik(boolean montillaMikrotik) {
        this.montillaMikrotik = montillaMikrotik;
    }

    public IRESTCalixBusiness getRestCalixBusiness() {
        return restCalixBusiness;
    }

    public void setRestCalixBusiness(IRESTCalixBusiness restCalixBusiness) {
        this.restCalixBusiness = restCalixBusiness;
    }

    public boolean isCalixActivo() {
        return calixActivo;
    }

    public void setCalixActivo(boolean calixActivo) {
        this.calixActivo = calixActivo;
    }

    public ICalixPRBusiness getCalixPRBusiness() {
        return calixPRBusiness;
    }

    public void setCalixPRBusiness(ICalixPRBusiness calixPRBusiness) {
        this.calixPRBusiness = calixPRBusiness;
    }

    public IKrillBusiness getKrillBusiness() {
        return krillBusiness;
    }

    public void setKrillBusiness(IKrillBusiness krillBusiness) {
        this.krillBusiness = krillBusiness;
    }

    public boolean isKrillActivo() {
        return krillActivo;
    }

    public void setKrillActivo(boolean krillActivo) {
        this.krillActivo = krillActivo;
    }

    public IPenalizacionAbonadoCCBusiness getPenalizacionAbonadoCCBusiness() {
        return penalizacionAbonadoCCBusiness;
    }

    public void setPenalizacionAbonadoCCBusiness(IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness) {
        this.penalizacionAbonadoCCBusiness = penalizacionAbonadoCCBusiness;
    }

    public boolean isMostrarAvisoPenalizacion() {
        return mostrarAvisoPenalizacion;
    }

    public String getAvisoPenalizacion() {
        return avisoPenalizacion;
    }

    public String getAvisoAfuturo() {
        return avisoAfuturo;
    }

    public void setMostrarAvisoPenalizacion(boolean mostrarAvisoPenalizacion) {
        this.mostrarAvisoPenalizacion = mostrarAvisoPenalizacion;
    }

    public void setAvisoPenalizacion(String avisoPenalizacion) {
        this.avisoPenalizacion = avisoPenalizacion;
    }

    public void setAvisoAfuturo(String avisoAfuturo) {
        this.avisoAfuturo = avisoAfuturo;
    }

    public ITVPlusBusiness getTvPlusBusiness() {
        return tvPlusBusiness;
    }

    public void setTvPlusBusiness(ITVPlusBusiness tvPlusBusiness) {
        this.tvPlusBusiness = tvPlusBusiness;
    }

    public ITVPlusBusiness getTvPlusExtraBusiness() {
        return tvPlusExtraBusiness;
    }

    public void setTvPlusExtraBusiness(ITVPlusBusiness tvPlusExtraBusiness) {
        this.tvPlusExtraBusiness = tvPlusExtraBusiness;
    }

    public boolean isActivarSincronizacionManual() {
        return activarSincronizacionManual;
    }

    public void setActivarSincronizacionManual(boolean activarSincronizacionManual) {
        this.activarSincronizacionManual = activarSincronizacionManual;
    }

    public IMasMovilBusiness getMasMovilBusiness() {
        return masMovilBusiness;
    }

    public void setMasMovilBusiness(IMasMovilBusiness masMovilBusiness) {
        this.masMovilBusiness = masMovilBusiness;
    }

    public boolean isMmActive() {
        return mmActive;
    }

    public void setMmActive(boolean mmActive) {
        this.mmActive = mmActive;
    }

    public boolean isMmExists() {
        return mmExists;
    }

    public void setMmExists(boolean mmExists) {
        this.mmExists = mmExists;
    }

    public String getMmLineasNoAsignadas() {
        return mmLineasNoAsignadas;
    }

    public void setMmLineasNoAsignadas(String mmLineasNoAsignadas) {
        this.mmLineasNoAsignadas = mmLineasNoAsignadas;
    }

    public String getTxtFelixConnection() {
        return txtFelixConnection;
    }

    public void setTxtFelixConnection(String txtFelixConnection) {
        this.txtFelixConnection = txtFelixConnection;
    }

    public boolean isRadiusActivo() {
        return radiusActivo;
    }

    public void setRadiusActivo(boolean radiusActivo) {
        this.radiusActivo = radiusActivo;
    }

    public IntegrationCustomerInfo getIntegrationInfo() {
        return integrationInfo;
    }

    public void setIntegrationInfo(IntegrationCustomerInfo integrationInfo) {
        this.integrationInfo = integrationInfo;
    }

    public void setDeleteAteneaSubscriberBusiness(DeleteAteneaSubscriberBusiness deleteAteneaSubscriberBusiness) {
        this.deleteAteneaSubscriberBusiness = deleteAteneaSubscriberBusiness;
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public PTVMovilBusiness getpTVMovilBusiness() {
        return pTVMovilBusiness;
    }

    public void setpTVMovilBusiness(PTVMovilBusiness pTVMovilBusiness) {
        this.pTVMovilBusiness = pTVMovilBusiness;
    }

    public boolean isCustomerWithTooManySubscriber() {
        return customerWithTooManySubscriber;
    }

    public void setAbonadoGolixCCBusiness(IAbonadoGolixCCBusiness abonadoGolixCCBusiness) {
        this.abonadoGolixCCBusiness = abonadoGolixCCBusiness;
    }

    public void setAbonadoGolixVoipCCBusiness(IAbonadoGolixVoipCCBusiness abonadoGolixVoipCCBusiness) {
        this.abonadoGolixVoipCCBusiness = abonadoGolixVoipCCBusiness;
    }

    /**
     * @return the clientesBIBusiness
     */
    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    /**
     * @param clientesBIBusiness
     *            the clientesBIBusiness to set
     */
    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public RecPassInternoBean getRecPassInternoBean() {
        return recPassInternoBean;
    }

    public void setRecPassInternoBean(RecPassInternoBean recPassInternoBean) {
        this.recPassInternoBean = recPassInternoBean;
    }

    public void setMasMovilCommunityBusiness(IMasMovilCommunityBusiness masMovilCommunityBusiness) {
        this.masMovilCommunityBusiness = masMovilCommunityBusiness;
    }

    public int getCosteTotalPaqueteContratadoConsulta() {
        return costeTotalPaqueteContratadoConsulta.getValue();
    }

    public void setCosteTotalPaqueteContratadoConsulta(int costeTotalPaqueteContratadoConsulta) {
        this.costeTotalPaqueteContratadoConsulta = CosteTotalPaqueteContratadoConsultaEnum.fromValue(costeTotalPaqueteContratadoConsulta);
    }
}
