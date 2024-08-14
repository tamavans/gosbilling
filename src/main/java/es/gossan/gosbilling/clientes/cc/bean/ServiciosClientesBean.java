package es.gossan.gosbilling.clientes.cc.bean;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Method;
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
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.AnchorTarget;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.core.utils.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.HTTPUtils;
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
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionAbonadoGenerarCargoEnum;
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
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class ServiciosClientesBean extends BasicBean {

    private static final long serialVersionUID = 2234304217605173574L;

    public static final Logger logger = Logger.getLogger(ServiciosClientesBean.class);

    private static final long DEFAULT_MAX_SUBSCRIBER = IAbonadosCCBusiness.LIMIT_SEARCH_BY_CUSTOMER;

    private static final String COLOR_HEXADECIMAL = "color: #";
    private static final String UTF_8 = "UTF-8";
    private static final String COD_CONTRATO_EQUAL_NEW = "&codContrato=new";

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
    private transient IGolixBusiness golixBusiness;
    private transient PTVMovilBusiness pTVMovilBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IIPTVIntegrationBusiness iptvIntegrationBusiness;
    private IIPTVPRBusiness iptvPRBusiness;
    private transient ISeafileBusiness seafileBusiness;
    private ServiciosClienteSageBean serviciosClienteSage;
    private transient IAireBusiness aireBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private transient IRESTCalixBusiness restCalixBusiness;
    private IKrillBusiness krillBusiness;
    private ICalixPRBusiness calixPRBusiness;
    private IPenalizacionAbonadoCCBusiness penalizacionAbonadoCCBusiness;
    private transient ITVPlusBusiness tvPlusBusiness;
    private transient ITVPlusBusiness tvPlusExtraBusiness;
    private IMasMovilBusiness masMovilBusiness;
    private IMasMovilCommunityBusiness masMovilCommunityBusiness;
    private DeleteAteneaSubscriberBusiness deleteAteneaSubscriberBusiness;
    private transient IProvisionStatus provisionStatus;
    private IClientesBIBusiness clientesBIBusiness;
    private RecPassInternoBean recPassInternoBean;

    private Boolean mostrarConfirmacionEliminarAbonado = null;
    private Boolean ateneaEliminarAbonado = null;
    private Boolean mostrarAvisoEliminarRefSepa = false;
    private Boolean mostrarFormularioCentinela = null;

    private String centinelaMAC;
    private List<SelectItem> clienteMacs;
    private String urlCentinela;

    private String outcome; // redireccion

    private ClienteCCDTO clienteDTO;
    private List<ClienteCCDTO> clientesHijos; // clientes que dependen del padre

    private List<AbonadosSClientesDTO> list; // Listado de todos los abonados
    private List<AbonadosSClientesDTO> servicios; // Listado de abonados filtrados
    private String filtro;

    private AbonadosSClientesDTO abonado;

    private transient DireccionCCConverter dirConverter = null;

    private String activeIndex = "";

    private boolean mostrarConfirmacionEliminar = false; // validar eliminar usuario
    private String passwdConfirmacion = ""; // pass para confirmar el borrado fisico del usuario.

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

    private boolean mostrarArticulos;
    private transient List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> listArticulos;

    private List<AbonadoObsCCDTO> observacionesAbonado = null;
    private boolean mostrarObservacionesAboandos;

    private List<SelectItem> tiposBloqueos = null;
    private boolean mostrarBloqueo = false;
    private ClienteBloqueoCCDTO clienteBloqueado = null;

    private Long nextCliente = null;
    private Long prevCliente = null;

    // Provision
    private boolean clearpass = false; // indica que la integración con clearpass está activa
    private Long codPaqueteEndPoint = null;
    private ClearPassBean clearPassBean;
    private String urlXemaAlta = "";
    private String urlXemaBaja = "";
    private boolean mostrarCampoGrpImpresion = false;
    private boolean showObs = false;

    private transient MenuModel menucliente;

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

    private String imgCliente;

    private String txtAnularBaja = ""; // nombre del campo anular baja del abonado --> petición de polaris

    private String showStyleObsCliente = ""; // indica a la vista los estilos con los que tiene que mostrar las observaciones del cliente.

    private Date fecDesInstalarArticulo;
    private AbonadoArticuloCCDTO articuloADesinstalar = null;
    private boolean genCargoExtra = false;

    // integraciones

    // iptv integracion
    private boolean iptvActivo;

    private transient GSContext sageContext = null;
    private boolean sageActivo = false;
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

    private transient IntegrationCustomerInfo integrationInfo;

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

                if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.MONTILLA)) {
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
                        setCodPaqueteEndpoint(param);
                    }
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_MOVIL_WSDL);
                aireActive = param != null && !StringUtils.isBlank(param.getValor());

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_EXTERNAL_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    externalKrillURL = param.getValor();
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

                        for (ClienteAtributoCCDTO a : clienteDTO.getAtributos()) {
                            mapCliAttr.put(a.getAtributo().getId(), a);
                        }

                        clienteDTO.setAtributos(new ArrayList<>());

                        for (String sid : values) {
                            procesarAtributosCliente(mapCliAttr, sid);
                        }
                    }
                } else {
                    clienteDTO.setAtributos(null);
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTAR_OBSERVACIONES_CLIENTES);
                showObs = (param != null && !StringUtils.isBlank(param.getValor()) && "1".equalsIgnoreCase(StringUtils.trim(param.getValor())));

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.HTTP_CLIENT_TIMEOUT);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    setTimeOut(param);
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTAR_CAMPO_GRP_IMPRESION_EN_SERVICIOS_DEL_CLIENTE);
                mostrarCampoGrpImpresion = param != null && !StringUtils.isBlank(param.getValor())
                        && "1".equalsIgnoreCase(StringUtils.trim(param.getValor()));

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

                // obtener facturas
                ViewFacturaBIDTO filtroDTO = new ViewFacturaBIDTO();
                filtroDTO.setCodCliente(clienteDTO.getId());
                filtroDTO.setMax(3);
                clienteDTO.setFacturas(viewFacturaBIBusiness.findFacturasByCliente(filtroDTO));

                clienteDTO.setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(clienteDTO.getId())) >= 1);
                mostrarBloqueo = false;
                clienteBloqueado = new ClienteBloqueoCCDTO();
                clienteBloqueado.setCodTipoBloqueo(2l);
                tiposBloqueos = new ArrayList<>();
                tiposBloqueos.add(
                        new SelectItem(1l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEO_TIPO_BLQ + "1")));
                tiposBloqueos.add(
                        new SelectItem(2l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEO_TIPO_BLQ + "2")));

                nextCliente = clienteCCBusiness.siguienteCliente(clienteDTO);
                prevCliente = clienteCCBusiness.anteriorCliente(clienteDTO);

                crearMenuImpresionCliente();

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.URL_CENTINELA);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlCentinela = StringUtils.trim(param.getValor());
                } else {
                    urlCentinela = null;
                }
                mostrarObservacionesAboandos = false;

                // obtener imagen
                List<GestionDocumentalCCDTO> listDoc = gestionDocumentalCCBusiness
                        .find((new GestionDocumentalCCDTO()).setCodClienteObject(clienteDTO.getId()).setNameDoc("cliente.png"));
                if (listDoc != null && !listDoc.isEmpty()) {
                    imgCliente = "/user/clientes/descarga-img.xhtml?idFile=" + listDoc.get(0).getId();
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
                    setActiveFelixConnection();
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

        }

        ajaxMessage = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGA_INTEGRACION_SERVICIOS_AJAX_STATUS);

    }

    private void setTimeOut(ParamGSDTO param) {
        try {
            timeOut = Integer.parseInt(param.getValor());
        } catch (Exception ex) {
            timeOut = 30000;
        }
    }

    private void setActiveFelixConnection() {
        try {
            aleaBusiness.configure(clienteDTO);
            txtFelixConnection = aleaBusiness.connectionID();
        } catch (RuleException | BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void procesarAtributosCliente(Map<Long, ClienteAtributoCCDTO> mapCliAttr, String sid) {
        String[] v;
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
                            a.setStyleValue(COLOR_HEXADECIMAL + colores[0]);
                            break;
                        case 2:
                            a.setStyleTitle(COLOR_HEXADECIMAL + colores[0]);
                            a.setStyleValue(COLOR_HEXADECIMAL + colores[1]);
                            break;
                        default:
                            break;
                    }
                }
            }
        } catch (Exception ex) {
            // No hacemos nada
        }
    }

    private void setCodPaqueteEndpoint(ParamGSDTO param) {
        try {
            codPaqueteEndPoint = Long.parseLong(param.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private List<AbonadosSClientesDTO> loadExtraDataSubscriber(List<AbonadosCCDTO> listAbonados) throws BusinessException, RuleException {
        List<AbonadosSClientesDTO> listAbonadosSClientes = new ArrayList<>();

        costeTotalCliente = 0d;

        for (AbonadosCCDTO abonadoLoop : listAbonados) {
            AbonadosSClientesDTO abonadosSClientes = AbonadosSClientesDTO.of(abonadoLoop);

            configurarTxtSyleClassBaja(abonadosSClientes);

            abonadosSClientes.setEnvioSMS(UtilsEnum.instance.esTelefono(abonadosSClientes.getTxtTerminal()));
            abonadosSClientes.setMenu(crearMenuImpresionAbonado(abonadosSClientes));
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
                        + abonadosSClientes.getId() + COD_CONTRATO_EQUAL_NEW);
            }

            // Xema url baja
            if (!StringUtils.isBlank(urlXemaBaja)) {
                abonadosSClientes.setXemaDesvincular(urlXemaBaja + clienteDTO.getId() + COD_CONTRATO_EQUAL_NEW);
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
                                            a.setStyleValue(COLOR_HEXADECIMAL + colores[0]);
                                            break;
                                        case 2:
                                            a.setStyleTitle(COLOR_HEXADECIMAL + colores[0]);
                                            a.setStyleValue(COLOR_HEXADECIMAL + colores[1]);
                                            break;
                                        default:
                                            break;
                                    }
                                }
                            }
                        } catch (Exception ex) {
                            // No hacemos nada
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

    public final String getImgCliente() {
        return imgCliente;
    }

    private Map<Long, String> obtenerDatosRefAleaXema()
            throws GosConnectionException, SAXException, IOException, ParserConfigurationException, GosRuleConnectionException {

        String url = xemaActivo + String.valueOf(clienteDTO.getId());

        Map<Long, String> map = new HashMap<>();

        ClassicHttpResponse response = HTTPUtils.client.send(timeOut, Method.GET, null, url, null, null);

        HTTPUtils.client.validateResponse(response);

        String contenido = HTTPUtils.client.readResponse(response);

        logger.info("Contenido Xema (" + clienteDTO.getId() + "):" + contenido);

        if (!StringUtils.isBlank(contenido)) {
            Document doc = null;
            Node node = null;
            doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(contenido.getBytes()));
            NodeList lista = doc.getDocumentElement().getElementsByTagName("elemento");
            NodeList auxList = null;
            if (lista != null && lista.getLength() > 0) {
                for (int i = 0, max = lista.getLength(); i < max; i++) {
                    node = lista.item(i);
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

        return map;
    }

    private void crearMenuImpresionCliente() throws BusinessException {

        DefaultMenuItem menuItem = null;
        ParamGSDTO param = null;

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.CONSULTA_CLIENTE)) {
            StringBuilder sbuild = null;
            boolean habilitadaFirmaContrato = (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO) != null);
            String pagina;

            if (habilitadaFirmaContrato) {
                pagina = JSFUtils.instance.getContextPATH() + StaticRed.CONTRATO + StaticRed.HTTP_STATIC_REDIRECT;
            } else {
                pagina = JSFUtils.instance.getContextPATH() + StaticRed.DESCARGA_CLIENTE + StaticRed.HTTP_STATIC_REDIRECT;
            }

            for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_OPERACION_KEY.getKey() + String.valueOf(x));

                if (param != null) {

                    menuItem = DefaultMenuItem.builder()
                            .value(StringUtils.replace(StringUtils.trim(param.getValor()),
                                    "%" + Constantes.ImpresionContratoParam.COD_CLIENTE.toUpperCase() + "%", String.valueOf(clienteDTO.getId())))
                            .build();

                    if (!habilitadaFirmaContrato && param.getItipo() != null
                            && param.getItipo().intValue() == Constantes.ImpresionContratoTipo.INFORME) {

                        String name = StringUtils.replace(StringUtils.trim(param.getValor()),
                                "%" + Constantes.ImpresionContratoParam.COD_CLIENTE.toUpperCase() + "%", String.valueOf(clienteDTO.getId()));

                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_OPERACION_VALUE.getKey() + String.valueOf(x));

                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            sbuild = new StringBuilder();
                            sbuild.append(JSFUtils.instance.getContextPATH()).append(StaticRed.INFORMES_DESCARGA)
                                    .append(StaticRed.HTTP_STATIC_REDIRECT);
                            sbuild.append(param.getValor()).append("&").append(Constantes.ImpresionContratoParam.COD_CLIENTE.toUpperCase())
                                    .append(StaticRed.EQUAL).append(clienteDTO.getId());

                            if (!StringUtils.contains(param.getValor(), Constantes.ImpresionContratoParam.NAME + StaticRed.EQUAL)) {
                                try {
                                    sbuild.append("&").append(Constantes.ImpresionContratoParam.NAME).append(StaticRed.EQUAL)
                                            .append(URLEncoder.encode(name, StandardCharsets.UTF_8.name())).append(".")
                                            .append(Constantes.ImpresionContratoParam.PDF);
                                } catch (UnsupportedEncodingException e) {
                                    logger.error(e.getMessage(), e);
                                }
                            }

                            menuItem.setUrl(sbuild.toString());
                        } else {
                            menuItem = null;
                        }
                    } else {
                        sbuild = new StringBuilder(pagina);

                        sbuild.append(Constantes.ImpresionContratoParam.COD).append(StaticRed.EQUAL).append(String.valueOf(clienteDTO.getId())) //
                                .append("&").append(Constantes.ImpresionContratoParam.SEC).append(StaticRed.EQUAL).append(clienteDTO.getCodSec()) //
                                .append("&").append(Constantes.ImpresionContratoParam.KEY).append(StaticRed.EQUAL)
                                .append(FinalParamGSEnum.CLI_OPERACION_VALUE.getKey()).append(x) //
                                .append("&").append(Constantes.ImpresionContratoParam.NAME).append(StaticRed.EQUAL)
                                .append(StringUtils.replace(StringUtils.replace(StringUtils.trim(param.getValor()),
                                        "%" + Constantes.ImpresionContratoParam.COD_CLIENTE.toUpperCase() + "%", String.valueOf(clienteDTO.getId())),
                                        " ", "_"))
                                .append(".").append(Constantes.ImpresionContratoParam.PDF);

                        menuItem.setUrl(sbuild.toString());
                    }

                    if (menuItem != null) {
                        menuItem.setTarget(AnchorTarget.BLANK.getValue());
                        if (menucliente == null) {
                            menucliente = new DefaultMenuModel();
                        }
                        menucliente.getElements().add(menuItem);
                    }
                } else {
                    break;
                }
            }
        }
    }

    private MenuModel crearMenuImpresionAbonado(AbonadosCCDTO ab) throws BusinessException {

        MenuModel menu = null;
        DefaultMenuItem menuItem = null;

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.CONSULTA_CLIENTE)) {
            ParamGSDTO param = null;
            String pagina;

            if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO) != null) {
                pagina = JSFUtils.instance.getContextPATH() + StaticRed.CONTRATO + StaticRed.HTTP_STATIC_REDIRECT;
            } else {
                pagina = JSFUtils.instance.getContextPATH() + StaticRed.DESCARGA_CLIENTE + StaticRed.HTTP_STATIC_REDIRECT;
            }

            for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ABN_OPERACION_KEY.getKey() + x);
                if (param != null) {
                    menuItem = DefaultMenuItem.builder().value(StringUtils.trim(param.getValor())).build();

                    menuItem.setUrl(pagina + //
                            Constantes.ImpresionContratoParam.COD + StaticRed.EQUAL + clienteDTO.getId() + //
                            "&" + Constantes.ImpresionContratoParam.SEC + StaticRed.EQUAL + clienteDTO.getCodSec() + //
                            "&" + Constantes.ImpresionContratoParam.ABID + StaticRed.EQUAL + ab.getId() + //
                            "&" + Constantes.ImpresionContratoParam.ABSEQ + StaticRed.EQUAL + ab.getCodSec() + //
                            "&" + Constantes.ImpresionContratoParam.KEY + StaticRed.EQUAL + FinalParamGSEnum.ABN_OPERACION_VALUE.getKey() + x + //
                            "&" + Constantes.ImpresionContratoParam.NAME + StaticRed.EQUAL
                            + StringUtils.replace(StringUtils.trim(param.getValor()), " ", "_") + "." + Constantes.ImpresionContratoParam.PDF);

                    menuItem.setTarget(AnchorTarget.BLANK.getValue());

                    if (menu == null) {
                        menu = new DefaultMenuModel();
                    }

                    menu.getElements().add(menuItem);
                } else {
                    break;
                }
            }
        }
        return menu;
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

                            if (StringUtils.isNotBlank(assetListRows.getPhone())) {
                                item.setTelefono(assetListRows.getPhone());
                                item.setEstado(assetListRows.getStatus());
                                item.setSiglaTarifa(assetListRows.getProductName());

                                mmLineasMap.put(item.getTelefono(), new WrapperDTO<>(item, Boolean.FALSE));
                            }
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
                String[] listTpv = StringUtils.split(tvplusActivo, ",");
                if (listTpv != null) {
                    for (String aux : listTpv) {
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
                            getArticulosAFiltrar(filtroONT, s);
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

                        if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getValue())) {
                            rdto = new RadiusDTO();
                            rdto.setUsername(abonadoAtributo.getValue());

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
                if (!StringUtils.isBlank(xemaActivo) && abonadoXemaServiceName != null && abonadoXemaServiceName.containsKey(item.getId())) {
                    item.setAleaXemaServiceName(abonadoXemaServiceName.get(item.getId()));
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
                                    item.setOntCalix(ont); // solo uno por abonado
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

                if (mmExists && mmLineasMap != null && UtilsEnum.instance.esTelefono(item.getTxtTerminal())) {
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
                                if (portabilidadEnCurso != null && "1".equals(portabilidadEnCurso.getValue())) {
                                    linea = new LineaTelefonicaDTO();
                                    linea.setCod(contrato.getValue());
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
                                        item.setContratoPortabilidad(contrato.getValue());
                                    }
                                }
                            }
                        } catch (BusinessException | RuleException e) {
                            logger.error(e.getMessage(), e);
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
                                if (Boolean.TRUE.equals(l.getSolicitud()) && StringUtils.containsIgnoreCase(l.getEstado(), "CANCELADA")) {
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

                if (!StringUtils.isBlank(tvplusActivo) //
                        && (tvplusAllPackage || tvplusPackage != null) //
                        && item.getPaquete() != null //
                        && item.getPaquete().getId() != null //
                        && (tvplusAllPackage || tvplusPackage.contains(item.getPaquete().getId()))) {

                    item.setActivoTVPlus(Boolean.TRUE);
                    AbonadoAtributoCCDTO catributo = null;

                    try {
                        catributo = new AbonadoAtributoCCDTO(item, new AtributosDTO(Constantes.ATRIBUTO_TV_PLUS_ID));
                        catributo = abonadoAtributoCCBusiness.findById(catributo);
                    } catch (BusinessException | RuleException ex) {
                        catributo = null;
                    }

                    try {
                        if (catributo != null && !StringUtils.isBlank(catributo.getValue())) {
                            UserTVPlusReadDTO u = new UserTVPlusReadDTO();
                            u.setId(catributo.getValue());
                            u = tvPlusBusiness.getUser(u);
                            if (u != null) {
                                item.setIdTvPlus(u.getId());
                                item.setExisteTVPlus(Boolean.TRUE);
                                item.setTvPlus(u.getPlan().getName());
                                item.setTvPlusStatus(u.getStatus());
                                if (u.getPlanExpires() != null) {
                                    item.setTvPlus(item.getTvPlus() + " ("
                                            + (new SimpleDateFormat(Constantes.DateFormat.SHORT)).format(u.getPlanExpires()) + ")");
                                }
                            } else {
                                item.setExisteTVPlus(Boolean.FALSE);
                            }
                        }
                    } catch (BusinessException ex) {
                        logger.error(ex.getMessage(), ex);
                    }

                    try {
                        if (catributo != null && !StringUtils.isBlank(catributo.getValue())) {
                            UserTVPlusReadDTO u = new UserTVPlusReadDTO();
                            u.setId(catributo.getValue());
                            u = tvPlusExtraBusiness.getUser(u);
                            if (u != null) {
                                item.setIdTvPlusExtra(u.getId());
                                item.setExisteTvPlusExtra(Boolean.TRUE);
                                item.setTvPlusExtra(u.getPlan().getName());
                                item.setTvPlusExtraStatus(u.getStatus());
                                if (u.getPlanExpires() != null) {
                                    item.setTvPlusExtra(item.getTvPlusExtra() + " ("
                                            + (new SimpleDateFormat(Constantes.DateFormat.SHORT)).format(u.getPlanExpires()) + ")");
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

            if (mmExists && mmLineasMap != null) {
                StringBuilder sbuild = new StringBuilder();
                mmLineasNoAsignadas = null;
                for (WrapperDTO<LineaTelefonicaDTO, Boolean> value : mmLineasMap.values())
                    if (Boolean.FALSE.equals(value.getValue()))
                        sbuild.append(", ").append(value.getDto().getTelefono());

                if (sbuild.length() > 0)
                    mmLineasNoAsignadas = sbuild.toString().substring(2);
            }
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

                    serviciosClienteSage.load(clienteDTO.getId());

                    if (StringUtils.isNotBlank(serviciosClienteSage.getIdSAGE())) {
                        idSAGE = serviciosClienteSage.getIdSAGE();
                        nContratoSAGE = serviciosClienteSage.getnContratoSAGE();
                        sageClient.setBpcnum(idSAGE);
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

    private void getArticulosAFiltrar(AbonadoArticuloCCDTO filtroONT, String s) {
        try {
            filtroONT.getArticulosAFiltrar().add(Long.parseLong(s));
        } catch (Exception ex) {
            // No hacemos nada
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
            return StaticRed.EDITAR_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_SEC.name().toLowerCase() + StaticRed.EQUAL + clienteDTO.getCodSec();
        }

        if (StringUtils.equals("EDITAR_ABONADO", accion)) {
            return StaticRed.EDITAR_ABONADO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.ALTA.name().toLowerCase() + StaticRed.EQUAL_TRUE;
        }

        if (StringUtils.equals("ALTA_SUBNIVEL", accion)) {
            return StaticRed.EDITAR_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.ALTA.name().toLowerCase() + StaticRed.EQUAL_TRUE;
        }

        if (StringUtils.equals("FACTURAS_CLIENTES", accion)) {
            return StaticRed.FACTURAS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("GESTION_COBROS", accion)) {
            return StaticRed.GESTION_COBROS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("ALTA_INCIDENCIA", accion)) {
            return new StringBuilder(StaticRed.ALTA_INCIDENCIA).append(StaticRed.JSF_STATIC_REDIRECT)
                    .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append(StaticRed.EQUAL).append(clienteDTO.getId()).toString();
        }

        if (StringUtils.equals("VER_INCIDENCIA", accion)) {
            if (Boolean.TRUE.equals(clienteDTO.getTieneIncidencias())) {
                return StaticRed.BUSCAR_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                        + clienteDTO.getId();
            }
            return null;
        }

        if (StringUtils.equals("CARGOS_EXTRAS", accion)) {
            return StaticRed.CARGOS_EXTRAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("GESTION_DOCUMENTAL", accion)) {
            return StaticRed.GESTION_DOCUMENTAL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equals("HISTORICO", accion)) {
            return StaticRed.HISTORICO_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("JERARQUIA_SUB", accion)) {
            return StaticRed.JERARQUIA_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("JERARQUIA_TOTAL", accion)) {
            return StaticRed.JERARQUIA_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.MODO_JERARQUIA.name().toLowerCase() + StaticRed.EQUAL_TRUE;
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
            return StaticRed.BUSCAR_ALARMAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("ENVIO_SMS", accion)) {
            return StaticRed.ENVIO_SMS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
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
            return StaticRed.CONFIGURACION_FACTURA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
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
            return StaticRed.ALTA_AIRE + StaticRed.JSF_STATIC_REDIRECT + "cod_cliente=" + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("ACTUALIZAR_AIRE", accion)) {
            this.actualizarAire();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("ALTA_LINEA_NUEVA_AIRE", accion)) {
            return StaticRed.LINEA_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("ALTA_P_AIRE_FIJO", accion)) {
            return StaticRed.LINEA_FIJA_PORTABILIDAD_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                    + StaticRed.EQUAL + clienteDTO.getId();

        }

        if (StringUtils.equalsIgnoreCase("CONFIRMAR_VENTA", accion)) {
            return StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + StaticRed.EQUAL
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
                    .append(StaticRed.EQUAL).append(mmRefCliente).append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name().toLowerCase())
                    .append(StaticRed.EQUAL).append(clienteDTO.getId()).toString();
        }

        if (StringUtils.equalsIgnoreCase("MM_MASMOVIL_PORTABILIDAD", accion)) {
            return new StringBuilder(StaticRed.MASMOVIL_PORT_LINE).append(StaticRed.JSF_STATIC_REDIRECT).append(AttributeEnum.ID.name().toLowerCase())
                    .append(StaticRed.EQUAL).append(mmRefCliente).append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name().toLowerCase())
                    .append(StaticRed.EQUAL).append(clienteDTO.getId()).toString();
        }

        if (StringUtils.equalsIgnoreCase("ALTA_CALIX", accion)) {
            return StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("INFO_CALIX", accion)) {
            return StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + "tipo=manager";

        }

        if (StringUtils.equalsIgnoreCase("ALTA_KRILL", accion)) {
            this.altaKrill();
            return null;
        }

        if (StringUtils.equalsIgnoreCase("PROVISION_KRILL", accion)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.PROVISION_KRILL
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL + clienteDTO.getId());
            return null;
        }

        if (StringUtils.equalsIgnoreCase("ALTA_ONT_KRILL", accion)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.PROVISION_ONT_KRILL
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL + clienteDTO.getId());
            return null;
        }

        if (StringUtils.equalsIgnoreCase("DESCUENTOS_TOTALES_CLIENTE", accion)) {
            return StaticRed.DESCUENTOS_TOTALES_CLIENTES + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                    + StaticRed.EQUAL + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("EMAGINA_TV", accion)) {
            return StaticRed.EMAGINA_TV + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("EMAGINA_TV_NADAL_21", accion)) {
            return StaticRed.EMAGINA_TV_NADAL_21 + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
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
            return StaticRed.EDITAR_ABONADO + StaticRed.JSF_STATIC_REDIRECT + "id=" + ab.getId();
        }

        if (StringUtils.equals("ALTA_INCIDENCIA", accion)) {
            return StaticRed.ALTA_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equals("SUSPENSION_ABONADO", accion)) {
            outcome = StaticRed.SUSPENSION_ABONADO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();

            if (!StringUtils.isBlank(ab.getPPGID())) {
                outcome += StaticRed.AND + AttributeEnum.COD_PROVISION.name().toLowerCase() + StaticRed.EQUAL + ab.getPPGID();
            }

            return outcome;
        }

        if (StringUtils.equals("CONSULTA_LLAMADAS", accion)) {
            return StaticRed.CONSULTA_LLAMADAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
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
            return StaticRed.CARGOS_EXTRAS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        // no funciona
        if (StringUtils.equals("XEMA_ASOCIAR", accion)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            // https://localhost:18443/gos/IncidenciasCC?XemaNivisAbo=583&codSec=1&codAbonado=2124&codContrato=new
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN,
                    urlXemaAlta + clienteDTO.getId() + "&codSec=" + ab.getCodSec() + "&codAbonado=" + ab.getId() + COD_CONTRATO_EQUAL_NEW);

            return null;
        }

        if (StringUtils.equals("XEMA_ELIMINAR", accion)) {
            // https://localhost:18443/gos/IncidenciasCC?XemaNivisBorraAsoc=580&codContrato=new
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN,
                    urlXemaBaja + String.valueOf(clienteDTO.getId()) + COD_CONTRATO_EQUAL_NEW);

            return null;
        }

        if (StringUtils.equals("VER_INCIDENCIA", accion)) {
            outcome = null;
            if (Boolean.TRUE.equals(clienteDTO.getTieneIncidencias())) {
                outcome = StaticRed.BUSCAR_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                        + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL
                        + ab.getId();
            }

            return outcome;
        }

        if (StringUtils.equals("PROVISION_SFV", accion)) {
            return StaticRed.PROVISION_ABONADO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equals("CONN_SFV", accion)) {
            return mostrarDatosConexion(ab.getId());
        }

        if (StringUtils.equalsIgnoreCase("IPTV_ALTA", accion)) {
            return this.altaIPTV(ab);
        }

        if (StringUtils.equalsIgnoreCase("ESTADO_CPE_ALEA_FELIX", accion)) {
            return StaticRed.ESTADO_CPE_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + "back=servicios-cliente" + StaticRed.AND + "serialNumber=" + ab.getNumeroSerieOnt();
        }

        if (StringUtils.equalsIgnoreCase("IPTV_ACTUALIZAR", accion)) {
            return this.actualizarIPTV(ab);
        }

        if (StringUtils.equalsIgnoreCase("IPTV_ELIMINAR", accion)) {
            return this.eliminarIPTV(ab);
        }

        if (StringUtils.equalsIgnoreCase("MIKROTIK", accion)) {
            return StaticRed.MIKROKIT + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + "&" + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("MIKROTIK_WL", accion)) {
            return StaticRed.MIKROTIK_WL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + "&" + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("ALTA_SEAFILE", accion) || StringUtils.equalsIgnoreCase("EDITAR_SEAFILE", accion)) {
            return StaticRed.EDITAR_SEAFILE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("ELIMINAR_SEAFILE", accion)) {
            this.abonado = ab;

            return null;
        }

        if (StringUtils.equalsIgnoreCase("FELIX", accion)) {
            return StaticRed.EDITAR_PAQUETE_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                    + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL
                    + ab.getId();
        }

        if (StringUtils.equals("ALTA_AIRE", accion)) {
            return StaticRed.LINEA_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equals("EDITAR_AIRE", accion)) {
            return StaticRed.LINEA_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId()
                    + "&amp;upd=true";
        }

        if (StringUtils.equals("CANCELAR_SOLICITUD_AIRE", accion)) {
            return cancelarSolicitudAIRE(ab);
        }

        if (StringUtils.equalsIgnoreCase("ENVIO_SMS", accion)) {
            return StaticRed.ENVIO_SMS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.TELEFONO.name().toLowerCase() + StaticRed.EQUAL
                    + StringUtils.trim(ab.getTxtTerminal());
        }

        if (StringUtils.equalsIgnoreCase("DESINSTALAR_ABONADO", accion)) {
            return desinstalarAbonado(ab);
        }

        if (StringUtils.equals("AIRE_FIJO", accion)) {
            return StaticRed.LINEA_FIJA_PORTABILIDAD_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                    + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL
                    + ab.getId() + StaticRed.AND + AttributeEnum.TELEFONO.name().toLowerCase() + StaticRed.EQUAL
                    + StringUtils.trim(ab.getTxtTerminal());
        }

        if (StringUtils.equalsIgnoreCase("CALIX", accion)) {
            return StaticRed.PROVISION_CALIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId()
                    + StaticRed.AND + AttributeEnum.SN.name().toLowerCase() + StaticRed.EQUAL + ab.getOntCalix().getSerial();
        }

        if (StringUtils.equalsIgnoreCase("MIKROTIK_HOTSPOT", accion)) {
            return StaticRed.MIKROTIK_HOTSPOT + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + "&" + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("KRILL", accion)) {
            return StaticRed.PROVISION_ONT_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + ab.getOntKrill().getCpe().getId();
        }

        if (StringUtils.equalsIgnoreCase("OUT_KRILL", accion) && !StringUtils.isBlank(externalKrillURL)) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN,
                    externalKrillURL + new DecimalFormat("0000").format(ab.getOntKrill().getCpe().getId()));

            return null;
        }

        if (StringUtils.equalsIgnoreCase("GEST_DOC_AIRE", accion)) {
            return StaticRed.GESTION_DOCUMENTAL_AIRE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                    + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.TELEFONO.name().toLowerCase() + StaticRed.EQUAL
                    + ab.getTxtTerminal();
        }

        if (StringUtils.equals("GESTION_DOCUMENTAL", accion)) {
            return StaticRed.GESTION_DOCUMENTAL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();
        }

        if (StringUtils.equalsIgnoreCase("PROVISION_TVPLUS", accion) || StringUtils.equalsIgnoreCase("PROVISION_TVPLUSEXTRA", accion)) {

            String provision = StringUtils.equalsIgnoreCase("PROVISION_TVPLUS", accion) ? StaticRed.PROVISION_TVPLUS
                    : StaticRed.PROVISION_TVPLUSEXTRA;

            outcome = provision + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId() + StaticRed.AND + AttributeEnum.COD_ABONADO.name().toLowerCase() + StaticRed.EQUAL + ab.getId();

            try {
                if (!StringUtils.isBlank(ab.getIdTvPlus())) {
                    outcome += StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL + URLEncoder.encode(ab.getIdTvPlus(), UTF_8);
                } else if (!StringUtils.isBlank(ab.getIdTvPlusExtra())) {
                    outcome += StaticRed.AND + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                            + URLEncoder.encode(ab.getIdTvPlusExtra(), UTF_8);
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
            return StaticRed.MASMOVIL_PORT_DETAIL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + StaticRed.EQUAL
                    + ab.getContratoPortabilidad() + StaticRed.AND + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + clienteDTO.getId();
        }

        if (StringUtils.equalsIgnoreCase("MM_MODIFICAR_PLAN", accion)) {
            return new StringBuilder(StaticRed.MASMOVIL_UPD_LINE).append(StaticRed.JSF_STATIC_REDIRECT).append(AttributeEnum.ID.name().toLowerCase())
                    .append(StaticRed.EQUAL).append(mmRefCliente).append(StaticRed.AND).append(AttributeEnum.TELEFONO.name().toLowerCase())
                    .append(StaticRed.EQUAL).append(ab.getTxtTerminal()).append(StaticRed.AND).append(AttributeEnum.COD_CLIENTE.name())
                    .append(StaticRed.EQUAL).append(clienteDTO.getId()).append(StaticRed.AND).append(AttributeEnum.COD_ABONADO.name())
                    .append(StaticRed.EQUAL).append(ab.getId()).toString();

        }

        if (StringUtils.equalsIgnoreCase("ALTA_RADIUS", accion)) {
            return new StringBuilder(StaticRed.PROVISION_RADIUS).append(StaticRed.JSF_STATIC_REDIRECT)
                    .append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append(StaticRed.EQUAL).append(ab.getId()).toString();
        }

        if (StringUtils.equalsIgnoreCase("DESCUENTOS_TOTALES_ABONADO", accion)) {
            return new StringBuilder(StaticRed.DESCUENTOS_TOTALES_CLIENTES).append(StaticRed.JSF_STATIC_REDIRECT)
                    .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append(StaticRed.EQUAL).append(clienteDTO.getId()).append(StaticRed.AND)
                    .append(AttributeEnum.COD_ABONADO.name().toLowerCase()).append(StaticRed.EQUAL).append(ab.getId()).toString();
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
                        redirectTo = StaticRed.BUSCAR_USUARIO_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + "id=" + clienteDTO.getId();
                    } else {
                        redirectTo = StaticRed.PERFIL_USUARIO_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT
                                + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL + clienteDTO.getId();
                    }
                    break;
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_INTEGRATION_ACCESO)));
                    UtilsEnum.instance.sleep(1000l);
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
                abonado.setObservaciones(new ArrayList<>());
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
                    redirectTo = StaticRed.CONFIRMAR_ACCION_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase()
                            + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.NAME.name().toLowerCase() + StaticRed.EQUAL
                            + clienteDTO.getName() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=0";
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
                redirectTo = StaticRed.CONFIRMAR_ACCION_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase()
                        + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.NAME.name().toLowerCase() + StaticRed.EQUAL
                        + clienteDTO.getName() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=2";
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void eliminarAbonado(ActionEvent event) {
        GosUserDTO gosUser = JSFUtils.instance.getUser();
        if (!StringUtils.isBlank(passwdConfirmacion) && StringUtils.equals(gosUser.getDigestPasswd(),
                DigestUtilsEnum.instance.getStringMessageDigest(passwdConfirmacion, AlgorithmDigest.SHA1))) {
            try {

                if (mostrarAvisoPenalizacion || !tienePermanencia(new Date())) {
                    if (Boolean.TRUE.equals(ateneaEliminarAbonado)) {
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
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_INCORRECT_PASSWORD)));
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cancelarEliminarAbonado(ActionEvent event) {
        mostrarConfirmacionEliminarAbonado = false;
        abonado = null;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void eliminarCliente(ActionEvent event) {
        GosUserDTO gosUser = JSFUtils.instance.getUser();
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
                    outcome = StaticRed.CONFIRMAR_ACCION_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase()
                            + StaticRed.EQUAL + clienteDTO.getId() + StaticRed.AND + AttributeEnum.NAME.name().toLowerCase() + StaticRed.EQUAL
                            + clienteDTO.getName() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=1";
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
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_INCORRECT_PASSWORD)));
        }

    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void eliminarReferenciasSEPACliente(ActionEvent event) {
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cancelarElimianrCliente(ActionEvent event) {
        mostrarConfirmacionEliminar = false;
    }

    public boolean esAbonadoAtenea(AbonadosCCDTO subscriber) {
        return subscriber.getCodProvision() != null && subscriber.getCodProvision() == ProvisionEnum.ATENEA.getValue()
                && UtilsEnum.instance.esTelefonoMovil(subscriber.getTxtTerminal());
    }

    private Date calcularFechaBajaAbonado() throws BusinessException {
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

            // si el ciclo ya se ha facturado se devuelve el mes siguiente como fecha de baja
            if (clienteDTO != null && clienteDTO.getCodCliente() != null && clientesBIBusiness.estaFacturadoElPeriodoActual(clienteDTO)) {
                cal.add(Calendar.MONTH, 1);
                fecha = cal.getTime();
            }

        }

        return fecha;
    }

    private String preparaBajaAbonado(AbonadosSClientesDTO abonado) {
        outcome = null;
        mostrarBajaAbonado = true;

        try {
            MotivosOperGEDTO motivoOperFiltro = new MotivosOperGEDTO();
            motivoOperFiltro.setCodOperacion(MotivosOperEnum.BAJA_ABONADO.getValue());
            motivoOperFiltro.setVisible(true);
            motivos = UtilsEnum.instance.parser2SelectItem(motivosOperGEBusiness.find(motivoOperFiltro));
            observaciones = null;
            this.abonado = abonado;
            fecBaja = calcularFechaBajaAbonado();
            codMotivo = null;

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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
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
                                            new SimpleDateFormat(Constantes.DateFormat.SHORT).format(fecBaja))));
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

                            configurarTxtSyleClassBaja(abonado);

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
                                (new SimpleDateFormat(Constantes.DateFormat.SHORT)).format(abn.getFecBaja()));
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false); // cerramos popup y abrimos el nuevo
                        // Va a realizar la baja con fecha '' todas las versiones del abonado superiores a dicha fecha serán eliminados.
                    }
                }
            }
        } catch (RuleException e) {
            mostrarAvisoPenalizacion = false;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            mostrarAvisoPenalizacion = false;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            mostrarAvisoPenalizacion = false;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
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
        abonado.getPenalizacion().setGenerarCargo(PenalizacionAbonadoGenerarCargoEnum.CARGO_EXTRA);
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
        abonado.getPenalizacion().setGenerarCargo(PenalizacionAbonadoGenerarCargoEnum.FACTURA_INMEDIATA);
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
            List<PenalizacionAbonadoCCDTO> lista = penalizacionAbonadoCCBusiness.find(penalizacion);
            if (lista != null && !lista.isEmpty()) {
                penalizacion = lista.get(0);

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
                                abonado.getTxtTerminal(), new SimpleDateFormat(Constantes.DateFormat.SHORT).format(fechaFin),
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
                                            new SimpleDateFormat(Constantes.DateFormat.SHORT).format(fecBaja))));

                    valido = false;
                }

            }

            if (codMotivo == null || codMotivo < 0) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_MOTIVO)));
                valido = false;
            } else {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BAJA_ABONADO_CON_HIJOS);

                if (param == null || (!StringUtils.isBlank(param.getValor()) && !param.getValor().equals("1"))) {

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
                                                        new SimpleDateFormat(Constantes.DateFormat.SHORT).format(abonado.getFecInstalacion()))));
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                                valido = false;
                            }
                        } else {
                            if (UtilsEnum.instance.compararFechas(fecBaja, fecDesdeInicial) < 0) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                UtilsMessagesEnum.instance.getMessage(
                                                        FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_INF_DESDE,
                                                        new SimpleDateFormat(Constantes.DateFormat.SHORT).format(fecDesdeInicial))));
                                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                                valido = false;
                            }
                        }
                    } else {
                        if (UtilsEnum.instance.compararFechas(fecBaja, abonado.getFecDesde()) < 0) {
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ABONADO_VALIDAR_FEC_BAJA_INF_DESDE,
                                                    new SimpleDateFormat(Constantes.DateFormat.SHORT).format(abonado.getFecDesde()))));
                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
                            valido = false;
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cancelarBajaAbonado(ActionEvent event) {
        mostrarBajaAbonado = false;
        mostrarAvisoBajaAbonado = false;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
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

                configurarTxtSyleClassBaja(abonado);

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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cancelarBajaDirecta(ActionEvent event) {
        mostrarAvisoBajaAbonado = false;
    }

    private String preparaRehabilitarAbonado(AbonadosSClientesDTO abonado) {
        outcome = null;
        try {
            this.abonado = abonado;
            MotivosOperGEDTO filter = new MotivosOperGEDTO();
            filter.setCodOperacion(MotivosOperEnum.REHABILITAR_ABONADO.getValue()); // BAJA
            motivos = UtilsEnum.instance.parser2SelectItem(motivosOperGEBusiness.find(filter));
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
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
                                                new SimpleDateFormat(Constantes.DateFormat.SHORT).format(fecBaja))));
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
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

                configurarTxtSyleClassBaja(abonado);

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

    private void validarOnlyBonificacion(AbonadosCCDTO abonado) throws BusinessException, RuleException {
        if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.ONLY_CABLE)) {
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
                abonado.setObservaciones(new ArrayList<>());
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                abonado.setObservaciones(new ArrayList<>());
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    public String preparaObservacionesAbonados(AbonadosSClientesDTO dto) {
        outcome = null;
        AbonadoObsCCDTO filter = new AbonadoObsCCDTO();
        filter.setAbonado(dto);
        this.abonado = dto;
        try {
            abonado.setObservaciones(abonadoObsCCBusiness.find(filter));
            mostrarObservacionesAboandos = true;
        } catch (BusinessException e) {
            abonado.setObservaciones(new ArrayList<>());
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            abonado.setObservaciones(new ArrayList<>());
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void activarBloqueo(ActionEvent event) {
        try {
            clienteBloqueado.setCodCliente(clienteDTO.getCodCliente());
            clienteBloqueoCCBusiness.create(clienteBloqueado);
            clienteDTO.setBloqueado(true);
            mostrarBloqueo = false;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } catch (BusinessException e) {
            abonado.setObservaciones(new ArrayList<>());
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            abonado.setObservaciones(new ArrayList<>());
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
        String outCome = null;
        if (prevCliente != null) {
            outCome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + prevCliente;
        }
        return outCome;

    }

    public String siguienteCliente() {
        String outCome = null;
        if (nextCliente != null) {
            outCome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + StaticRed.EQUAL
                    + nextCliente;
        }
        return outCome;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void enableRadius(ActionEvent event) {
        try {
            RadiusDTO rdto = new RadiusDTO();
            /*
             * No hacemos la búsqueda del atributo en los atributos del objeto global abonado porque ahí sólo están los atributos que se muestra en
             * pantalla, si no se muestra en patalla no estarán
             */
            AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                    .findById(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

            if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getValue())) {
                rdto.setUsername(abonadoAtributo.getValue());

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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void disableRadius(ActionEvent event) {
        try {
            RadiusDTO rdto = new RadiusDTO();
            /*
             * No hacemos la búsqueda del atributo en los atributos del objeto global abonado porque ahí sólo están los atributos que se muestra en
             * pantalla, si no se muestra en patalla no estarán
             */
            AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                    .findById(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

            if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getValue())) {
                rdto.setUsername(abonadoAtributo.getValue());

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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void radiusBaja(ActionEvent event) {
        try {
            RadiusDTO rdto = new RadiusDTO();
            /*
             * No hacemos la búsqueda del atributo en los atributos del objeto global abonado porque ahí sólo están los atributos que se muestra en
             * pantalla, si no se muestra en patalla no estarán
             */
            AbonadoAtributoCCDTO abonadoAtributo = abonadoAtributoCCBusiness
                    .findById(new AbonadoAtributoCCDTO(abonado, new AtributosDTO(Constantes.ATRIBUTO_INTEGRACION_RADIUS_USER)));

            if (abonadoAtributo != null && StringUtils.isNoneBlank(abonadoAtributo.getValue())) {
                rdto.setUsername(abonadoAtributo.getValue());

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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cerrarObservacionesAbonado(ActionEvent event) {
        mostrarObservacionesAboandos = false;
    }

    public void formularioCentinela() {
        if (!StringUtils.isBlank(urlCentinela)) {
            clienteMacs = null;
            centinelaMAC = null;

            try {
                AbonadoArticuloCCDTO filtroMacClientes = new AbonadoArticuloCCDTO();
                List<AbonadoArticuloCCDTO> listArticulosMacClientes = null;

                filtroMacClientes.setAbonado(new AbonadosCCDTO());
                filtroMacClientes.getAbonado().setCliente(clienteDTO);
                listArticulosMacClientes = abonadoArticuloCCBusiness.obtenerMacClientes(filtroMacClientes);

                if (listArticulosMacClientes != null && !listArticulosMacClientes.isEmpty()) {
                    clienteMacs = new ArrayList<>();
                    if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.CARAVACA)) {
                        for (AbonadoArticuloCCDTO item : listArticulosMacClientes) {
                            if (UtilsEnum.instance.validarMAC(item.getNumSerie())) {
                                clienteMacs
                                        .add(new SelectItem(item.getNumSerie(), StringUtils.trim(item.getName() + " - MAC: " + item.getNumSerie())));
                            }
                        }
                    } else {
                        for (AbonadoArticuloCCDTO item : listArticulosMacClientes) {
                            if (UtilsEnum.instance.validarMAC(item.getRefArticulo())) {
                                clienteMacs.add(
                                        new SelectItem(item.getRefArticulo(), StringUtils.trim(item.getName() + " - MAC: " + item.getRefArticulo())));
                            }
                        }
                    }
                }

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
                        urlCentinela + URLEncoder.encode(StringUtils.trim(centinelaMAC), UTF_8));
            } catch (UnsupportedEncodingException e) {
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, urlCentinela + StringUtils.trim(centinelaMAC));
            }
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void clearpassLazzyLoad(ActionEvent event) {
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void habilitarClearPass(ActionEvent event) {
        if (abonado != null) {
            this.clearPassBean.habilitar(abonado);
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void deshabilitarClearPass(ActionEvent event) {
        if (abonado != null) {
            this.clearPassBean.deshabilitar(abonado);
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void eliminarEndPoint(ActionEvent event) {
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

                    AbonadoArticuloCCDTO filter = null;
                    for (AbonadosCCDTO ele : list) {
                        filter = new AbonadoArticuloCCDTO(ele.getId(), null, null);
                        filter.setArticuloIdentificaAbonado(Boolean.FALSE);
                        ele.setArticulos(abonadoArticuloCCBusiness.find(filter));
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cerarPopupArticulos(ActionEvent event) {
        mostrarArticulos = false;
    }

    public String crearFacturaArticulos() {
        String outCome = null;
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
                outCome = new StringBuilder(StaticRed.FACTURAS_INMEDIATA).append(StaticRed.JSF_STATIC_REDIRECT)
                        .append(AttributeEnum.ART.name().toLowerCase()).append(StaticRed.EQUAL).append(sbuild.substring(1)).append(StaticRed.AND)
                        .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append(StaticRed.EQUAL).append(clienteDTO.getId()).toString();
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_ABONADO_FACT_ARTICULOS)));
            }
        }
        return outCome;
    }

    private String mostrarDatosConexion(Long codAbonado) {
        outcome = null;
        mostrarSFW = false;
        if (!StringUtils.isBlank(urlConnSafeView)) {
            try {
                ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, null, urlConnSafeView + codAbonado, null, null);

                HTTPUtils.client.validateResponse(response);

                dataConnSafeView = HTTPUtils.client.readResponse(response);

                mostrarSFW = true;
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void desinstalarArticulos(ActionEvent event) {
        try {
            if (articuloADesinstalar != null) {
                if (fecDesInstalarArticulo != null) {
                    if (ValidarArticuloAbonado.newInstance(genCargoExtra).validar(FacesContext.getCurrentInstance(),
                            Arrays.asList(articuloADesinstalar))) {

                        articuloADesinstalar.setFecDesinst(fecDesInstalarArticulo);

                        abonadoArticuloCCBusiness.modify(articuloADesinstalar);

                        fecDesInstalarArticulo = null;
                        articuloADesinstalar = null;
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FECHA_DESINSTALACION_OBL)));
                }
            }
        } catch (BusinessException be) {
            articuloADesinstalar.setFecDesinst(null);
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        } catch (RuleException ex) {
            articuloADesinstalar.setFecDesinst(null);
            logger.debug(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
        }
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cerarConnSafeView(ActionEvent event) {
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
            actualizarClienteSage();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void actualizarClienteSage() {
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
    }

    private void preparaEliminarSage() {
        sageClient.setCodCliente(clienteDTO.getCodCliente());
        confirmarBajaSage = true;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void cancelarEliminarSage(ActionEvent event) {
        confirmarBajaSage = false;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void eliminarSeafile(ActionEvent event) {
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

    public void costeTotalPaqueteContratadoConsultaChange() {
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
     * Configura la propiedad txtSyleClassBaja del parámetro según proceda.
     * 
     * @param abonadosSClientes
     */
    private void configurarTxtSyleClassBaja(AbonadosSClientesDTO abonadosSClientes) throws BusinessException {
        // Establecemos si la cabecera del abonado se debe de mostrar en rojo.
        if (abonadosSClientes.getFecBaja() != null) {
            if (paramGSBusiness.obtenerValor(FinalParamGSEnum.SERVICIOS_CLIENTES_CABECERA_ABONADO_ROJO_SOLO_BAJA_EFECTIVA,
                    String.valueOf(Constantes.Values.INACTIVE)).trim().equals(String.valueOf(Constantes.Values.INACTIVE))) {
                // Si el abonado tiene fecha de baja establecida, establecemos la cabecera en rojo.
                abonadosSClientes.setTxtStyleClassBaja("titulo-rojo");
            } else {
                // Solo establecemos la cabecera en rojo y la fecha de baja es anterior a la fecha actual.
                if (abonadosSClientes.getFecBaja().compareTo(new Date()) < 0) {
                    abonadosSClientes.setTxtStyleClassBaja("titulo-rojo");
                } else {
                    abonadosSClientes.setTxtStyleClassBaja(null);
                }
            }
        } else {
            abonadosSClientes.setTxtStyleClassBaja(null);
        }
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public ClienteCCDTO getClienteDTO() {
        return clienteDTO;
    }

    public void setClienteDTO(ClienteCCDTO clienteDTO) {
        this.clienteDTO = clienteDTO;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public String getFiltro() {
        return filtro;
    }

    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    public void setIncidenciasSPBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        this.incidenciasSPBusiness = incidenciasSPBusiness;
    }

    public void setViewFacturaBIBusiness(IViewFacturaBIBusiness viewFacturaBIBusiness) {
        this.viewFacturaBIBusiness = viewFacturaBIBusiness;
    }

    public boolean isMostrarConfirmacionEliminar() {
        return mostrarConfirmacionEliminar;
    }

    public String getPasswdConfirmacion() {
        return passwdConfirmacion;
    }

    public void setMostrarConfirmacionEliminar(boolean mostrarConfirmacionEliminar) {
        this.mostrarConfirmacionEliminar = mostrarConfirmacionEliminar;
    }

    public void setPasswdConfirmacion(String passwdConfirmacion) {
        this.passwdConfirmacion = passwdConfirmacion;
    }

    public boolean isMostrarBajaAbonado() {
        return mostrarBajaAbonado;
    }

    public String getAvisoBaja() {
        return avisoBaja;
    }

    public Date getFecBaja() {
        return fecBaja;
    }

    public List<SelectItem> getMotivos() {
        return motivos;
    }

    public Long getCodMotivo() {
        return codMotivo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setMostrarBajaAbonado(boolean mostrarBajaAbonado) {
        this.mostrarBajaAbonado = mostrarBajaAbonado;
    }

    public void setAvisoBaja(String avisoBaja) {
        this.avisoBaja = avisoBaja;
    }

    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    public void setMotivos(List<SelectItem> motivos) {
        this.motivos = motivos;
    }

    public void setCodMotivo(Long codMotivo) {
        this.codMotivo = codMotivo;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public void setMotivosOperGEBusiness(IMotivosOperGEBusiness motivosOperGEBusiness) {
        this.motivosOperGEBusiness = motivosOperGEBusiness;
    }

    public boolean isMostrarAvisoBajaAbonado() {
        return mostrarAvisoBajaAbonado;
    }

    public String getMessage() {
        return message;
    }

    public void setMostrarAvisoBajaAbonado(boolean mostrarAvisoBajaAbonado) {
        this.mostrarAvisoBajaAbonado = mostrarAvisoBajaAbonado;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getFacturarAlta() {
        return facturarAlta;
    }

    public boolean isMostrarRehabilitar() {
        return mostrarRehabilitar;
    }

    public void setFacturarAlta(Boolean facturarAlta) {
        this.facturarAlta = facturarAlta;
    }

    public void setMostrarRehabilitar(boolean mostrarRehabilitar) {
        this.mostrarRehabilitar = mostrarRehabilitar;
    }

    public AbonadosSClientesDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosSClientesDTO abonado) {
        this.abonado = abonado;
    }

    public List<AbonadoObsCCDTO> getObservacionesAbonado() {
        return observacionesAbonado;
    }

    public boolean isMostrarObservacionesAboandos() {
        return mostrarObservacionesAboandos;
    }

    public void setObservacionesAbonado(List<AbonadoObsCCDTO> observacionesAbonado) {
        this.observacionesAbonado = observacionesAbonado;
    }

    public void setMostrarObservacionesAboandos(boolean mostrarObservacionesAboandos) {
        this.mostrarObservacionesAboandos = mostrarObservacionesAboandos;
    }

    public void setAbonadoObsCCBusiness(IAbonadoObsCCBusiness abonadoObsCCBusiness) {
        this.abonadoObsCCBusiness = abonadoObsCCBusiness;
    }

    public CambiarAbonadoClienteBean getCambiarAbonadoClienteBean() {
        return cambiarAbonadoClienteBean;
    }

    public void setCambiarAbonadoClienteBean(CambiarAbonadoClienteBean cambiarAbonadoClienteBean) {
        this.cambiarAbonadoClienteBean = cambiarAbonadoClienteBean;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public ClienteBloqueoCCDTO getClienteBloqueado() {
        return clienteBloqueado;
    }

    public void setClienteBloqueado(ClienteBloqueoCCDTO clienteBloqueado) {
        this.clienteBloqueado = clienteBloqueado;
    }

    public List<SelectItem> getTiposBloqueos() {
        return tiposBloqueos;
    }

    public void setTiposBloqueos(List<SelectItem> tiposBloqueos) {
        this.tiposBloqueos = tiposBloqueos;
    }

    public boolean isMostrarBloqueo() {
        return mostrarBloqueo;
    }

    public void setMostrarBloqueo(boolean mostrarBloqueo) {
        this.mostrarBloqueo = mostrarBloqueo;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    public Long getNextCliente() {
        return nextCliente;
    }

    public void setNextCliente(Long nextCliente) {
        this.nextCliente = nextCliente;
    }

    public Long getPrevCliente() {
        return prevCliente;
    }

    public void setPrevCliente(Long prevCliente) {
        this.prevCliente = prevCliente;
    }

    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    public void setRadiusBusiness(IRadiusBusiness radiusBusiness) {
        this.radiusBusiness = radiusBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public Boolean getMostrarConfirmacionEliminarAbonado() {
        return mostrarConfirmacionEliminarAbonado;
    }

    public void setMostrarConfirmacionEliminarAbonado(Boolean mostrarConfirmacionEliminarAbonado) {
        this.mostrarConfirmacionEliminarAbonado = mostrarConfirmacionEliminarAbonado;
    }

    public String getActiveIndex() {
        return activeIndex;
    }

    public void setActiveIndex(String activeIndex) {
        this.activeIndex = activeIndex;
    }

    public void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    public MenuModel getMenucliente() {
        return menucliente;
    }

    public void setMenucliente(MenuModel menucliente) {
        this.menucliente = menucliente;
    }

    public Boolean getMostrarFormularioCentinela() {
        return mostrarFormularioCentinela;
    }

    public void setMostrarFormularioCentinela(Boolean mostrarFormularioCentinela) {
        this.mostrarFormularioCentinela = mostrarFormularioCentinela;
    }

    public String getCentinelaMAC() {
        return centinelaMAC;
    }

    public void setCentinelaMAC(String centinelaMAC) {
        this.centinelaMAC = centinelaMAC;
    }

    public List<SelectItem> getClienteMacs() {
        return clienteMacs;
    }

    public void setClienteMacs(List<SelectItem> clienteMacs) {
        this.clienteMacs = clienteMacs;
    }

    public String getUrlCentinela() {
        return urlCentinela;
    }

    public void setUrlCentinela(String urlCentinela) {
        this.urlCentinela = urlCentinela;
    }

    public boolean isClearpass() {
        return clearpass;
    }

    public void setClearpass(boolean clearpass) {
        this.clearpass = clearpass;
    }

    public ClearPassBean getClearPassBean() {
        return clearPassBean;
    }

    public void setClearPassBean(ClearPassBean clearPassBean) {
        this.clearPassBean = clearPassBean;
    }

    public Boolean getMostrarAvisoEliminarRefSepa() {
        return mostrarAvisoEliminarRefSepa;
    }

    public void setMostrarAvisoEliminarRefSepa(Boolean mostrarAvisoEliminarRefSepa) {
        this.mostrarAvisoEliminarRefSepa = mostrarAvisoEliminarRefSepa;
    }

    public boolean isMostrarArticulos() {
        return mostrarArticulos;
    }

    public void setMostrarArticulos(boolean mostrarArticulos) {
        this.mostrarArticulos = mostrarArticulos;
    }

    public List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> getListArticulos() {
        return listArticulos;
    }

    public void setListArticulos(List<WrapperDTO<AbonadoArticuloCCDTO, Boolean>> listArticulos) {
        this.listArticulos = listArticulos;
    }

    public boolean isShowObs() {
        return showObs;
    }

    public void setShowObs(boolean showObs) {
        this.showObs = showObs;
    }

    public final List<ClienteCCDTO> getClientesHijos() {
        return clientesHijos;
    }

    public final void setClientesHijos(List<ClienteCCDTO> clientesHijos) {
        this.clientesHijos = clientesHijos;
    }

    public final boolean getMostrarCampoGrpImpresion() {
        return mostrarCampoGrpImpresion;
    }

    public final void setMostrarCampoGrpImpresion(boolean mostrarCampoGrpImpresion) {
        this.mostrarCampoGrpImpresion = mostrarCampoGrpImpresion;
    }

    public final List<AbonadosSClientesDTO> getServicios() {
        return servicios;
    }

    public final void setServicios(List<AbonadosSClientesDTO> servicios) {
        this.servicios = servicios;
    }

    public final List<AbonadosSClientesDTO> getList() {
        return list;
    }

    public final void setList(List<AbonadosSClientesDTO> list) {
        this.list = list;
    }

    public final String getAjaxMessage() {
        return ajaxMessage;
    }

    public final void setAjaxMessage(String ajaxMessage) {
        this.ajaxMessage = ajaxMessage;
    }

    public final String getDataConnSafeView() {
        return dataConnSafeView;
    }

    public final void setDataConnSafeView(String dataConnSafeView) {
        this.dataConnSafeView = dataConnSafeView;
    }

    public final boolean isMostrarSFW() {
        return mostrarSFW;
    }

    public final void setMostrarSFW(boolean mostrarSFW) {
        this.mostrarSFW = mostrarSFW;
    }

    public final void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public final boolean isLlamarServiciosSegundoPlano() {
        return llamarServiciosSegundoPlano;
    }

    public final void setLlamarServiciosSegundoPlano(boolean llamarServiciosSegundoPlano) {
        this.llamarServiciosSegundoPlano = llamarServiciosSegundoPlano;
    }

    public final String getTxtAnularBaja() {
        return txtAnularBaja;
    }

    public final void setTxtAnularBaja(String txtAnularBaja) {
        this.txtAnularBaja = txtAnularBaja;
    }

    public final void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public final String getShowStyleObsCliente() {
        return showStyleObsCliente;
    }

    public final void setShowStyleObsCliente(String showStyleObsCliente) {
        this.showStyleObsCliente = showStyleObsCliente;
    }

    public final Date getFecDesInstalarArticulo() {
        return fecDesInstalarArticulo;
    }

    public final void setFecDesInstalarArticulo(Date fecDesInstalarArticulo) {
        this.fecDesInstalarArticulo = fecDesInstalarArticulo;
    }

    public final AbonadoArticuloCCDTO getArticuloADesinstalar() {
        return articuloADesinstalar;
    }

    public final void setArticuloADesinstalar(AbonadoArticuloCCDTO articuloADesinstalar) {
        this.articuloADesinstalar = articuloADesinstalar;
    }

    public final void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public final boolean isIptvActivo() {
        return iptvActivo;
    }

    public final void setIptvActivo(boolean iptvActivo) {
        this.iptvActivo = iptvActivo;
    }

    public final void setIptvIntegrationBusiness(IIPTVIntegrationBusiness iptvIntegrationBusiness) {
        this.iptvIntegrationBusiness = iptvIntegrationBusiness;
    }

    public final void setIptvPRBusiness(IIPTVPRBusiness iptvPRBusiness) {
        this.iptvPRBusiness = iptvPRBusiness;
    }

    public final boolean isSageActivo() {
        return sageActivo;
    }

    public final void setSageActivo(boolean sageActivo) {
        this.sageActivo = sageActivo;
    }

    public final boolean isConfirmarBajaSage() {
        return confirmarBajaSage;
    }

    public final void setConfirmarBajaSage(boolean confirmarBajaSage) {
        this.confirmarBajaSage = confirmarBajaSage;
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

    public void setRestCalixBusiness(IRESTCalixBusiness restCalixBusiness) {
        this.restCalixBusiness = restCalixBusiness;
    }

    public boolean isCalixActivo() {
        return calixActivo;
    }

    public void setCalixActivo(boolean calixActivo) {
        this.calixActivo = calixActivo;
    }

    public void setCalixPRBusiness(ICalixPRBusiness calixPRBusiness) {
        this.calixPRBusiness = calixPRBusiness;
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

    public void setTvPlusBusiness(ITVPlusBusiness tvPlusBusiness) {
        this.tvPlusBusiness = tvPlusBusiness;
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
