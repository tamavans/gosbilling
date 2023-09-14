package es.gossan.gosbilling.clientes.cc.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.faces.validator.ValidatorException;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.core.utils.validate.ValidateCIFNIF;
import es.gossan.gosbilling.callcenter.cl.business.IBlackListCLBusiness;
import es.gossan.gosbilling.callcenter.cl.dto.BlackListCLDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IDireccionClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.ITipoIdentificadorCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAttributoComparator;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.TipoIdentificadorCCDTO;
import es.gossan.gosbilling.co.bean.FormaPagoEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.comercial.mk.bean.TipoAgrupacionesEnum;
import es.gossan.gosbilling.comercial.mk.business.IAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.direccion.cc.bean.ListenerDireccionCC;
import es.gossan.gosbilling.direccion.cc.bean.ManagerDireccionCCBean;
import es.gossan.gosbilling.direccion.cc.business.ITipoDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.facturas.bi.business.ICatImpositivaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.ICiclosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.ge.business.ITipoImpresionGEBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;
import es.gossan.gosbilling.param.cc.dto.TiposAtributoCCEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.business.ISistemasProvisionPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.SistemasProvisionPRDTO;

/**
 * Backing bean gestiona la pantalla de edicíon de clientes.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class EditarClienteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7266373763456819546L;

    public static final Logger logger = Logger.getLogger(EditarClienteBean.class);

    public static final String CADENA_OFUSCAR_PASS_CLIENTE = "********";

    /**
     * acceso a negocio
     */
    private IClienteCCBusiness clienteCCBusiness;
    private ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness;
    private ICATClienteBusiness catClienteBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ICatImpositivaBIBusiness catImpositivaBIBusiness;
    private ICiclosBIBusiness ciclosBIBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private ITipoImpresionGEBusiness tipoImpresionGEBusiness;
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;
    private ITipoDireccionCCBusiness tipoDireccionCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IAtributosBusiness atributosCCBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IBlackListCLBusiness blackListCLBusiness;
    private ISistemasProvisionPRBusiness sistemasProvisionPRBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;
    private GossanUserDetailsManager userDetailsManager;

    private ClienteCCDTO dto;

    private ClienteCCDTO padre = null;
    private String activeTab = "0,2,4";

    private String fieldNameCalsificacion = "";
    private String fieldNameNDVencimiento = "";

    // Combos
    private List<SelectItem> tipoIdentificador;
    private List<SelectItem> catCliente;
    private List<SelectItem> formaPago;
    private List<SelectItem> catImpositiva;
    private List<SelectItem> ciclos;
    private List<SelectItem> grupoImpresion;
    private List<SelectItem> tipoImpresion;
    private List<SelectItem> agrupaciones;
    private List<SelectItem> tipoClienteList = null;
    private List<PaisGEDTO> nacionalidades;
    private List<DomainDTO> dominios = null;
    private List<SelectItem> series; // series de facturacion;
    private Map<Long, TipoDireccionCCDTO> cacheDir = null;

    private ManagerDireccionCCBean managerDireccionCC;

    private boolean visibleAtributos;
    private List<AtributosDTO> listAtrib;
    private AtributosDTO[] selectedAtrib;
    private boolean alta = false;
    private List<AtributosDTO> filteredAtribValue; // lista de atributos filtrados
    private boolean codCuenta; // indica si mostramos el código de cuenta (true)
    private List<FormaPagoCODTO> listFormaPago; // contiene la forma de pago con los datos de bbdd
    private List<NumSerieBIDTO> listNumSerie; // contiene las series con los datos de bbdd
    private boolean formaPagoPorEmpresa = false;
    private String messageValidarCodCliente = "";
    private Long oldCodCiclo = null;

    private List<ClienteAtributoCCDTO> atributosHistoricos;

    private String aviso = null;

    private boolean validarTelefono = true;
    private boolean disableButtonCodigoCliente = false;

    private boolean catImpositivaVisible = true;
    private boolean agrDescVisible = true;
    private boolean imprGrpTipoVisible = true;
    private boolean selectcicloVisible = true;
    private boolean txtEmailVisible = true;
    private boolean txtObsFacturaVisible = true;
    private boolean categoriaClienteVisible = true;
    private boolean categoriaClienteChangeVisible = false;
    private boolean vencimientoDisable = false;
    private boolean repeatTxtPasswordWebVisible = true;

    // Utilizado por la función handleFormaPago para controlar el valor de la forma de pago
    private Integer formaPagoIndTipoOriginal = null;
    private String txtNumformatopagoOriginal = null;
    private Date fecHastaNumFormatoPagoOriginal = null;

    private List<ClienteAtributoCCDTO> zona0 = null;
    private List<ClienteAtributoCCDTO> zona1 = null;
    private List<ClienteAtributoCCDTO> zona2 = null;
    private List<ClienteAtributoCCDTO> zona3 = null;
    private List<ClienteAtributoCCDTO> zonaDefault = null;

    @Override
    public void init() {
        codCuenta = false;
        aviso = null;

        SimpleDateFormat sdf_DDMMYYYY = new SimpleDateFormat("dd/MM/yyyy");

        try {
            fieldNameCalsificacion = UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_CLASIFICACION));
            fieldNameNDVencimiento = UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_NDVENC));
        } catch (Exception e) {
            logger.error(e.getMessage(), new BusinessException(e.getMessage(), e));
        }

        try {

            dto = createCustomer();

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_NO_VALIDAR_TELEFONO);
            validarTelefono = !(param != null && !StringUtils.isBlank(param.getValor()) && param.getValor().equals("1"));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EDITAR_CLIENTE_MOSTRAR_SECCIONES);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                activeTab = StringUtils.trim(param.getValor());
            } else {

                activeTab = GosSystemEnum.instance.value(GosSystemEnum.CLI_EDIT_ACTIVE_TAB);
                if (StringUtils.isBlank(activeTab)) {
                    activeTab = "0,2,4";
                }
            }
            param = null;

            dominios = userDetailsManager.obtenerDominios();

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MODO_CODIGO_CLIENTE);

            if (param != null) {
                if (param.getValor().equals("AUTOMATICO")) {
                    disableButtonCodigoCliente = true;
                    dto.setModoCodigoCliente(false);
                } else if (param.getValor().equals("MANUAL")) {
                    disableButtonCodigoCliente = true;
                    dto.setModoCodigoCliente(true);
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REPEAT_PASSWORD_WEB_VISIBLE);
            if (param != null && "0".equals(param.getValor())) {
                repeatTxtPasswordWebVisible = false;
            }

            // Cargar los combos
            tipoIdentificador = UtilsEnum.instance.parser2SelectItem(tipoIdentificadorCCBusiness.findAll(null));
            catImpositiva = UtilsEnum.instance.parser2SelectItem(catImpositivaBIBusiness.findAll(null));
            ciclos = UtilsEnum.instance.parser2SelectItem(ciclosBIBusiness.findAll(null));
            grupoImpresion = UtilsEnum.instance.parser2SelectItem(grpImpresionBusiness.findAll(null));
            tipoImpresion = UtilsEnum.instance.parser2SelectItem(tipoImpresionGEBusiness.findAll(null));
            agrupaciones = UtilsEnum.instance
                    .parser2SelectItem(agrupacionesMKBusiness.find(new AgrupacionesMKDTO(null, null, TipoAgrupacionesEnum.CLIENTES.getValue())));
            tipoClienteList = new ArrayList<>();
            tipoClienteList.add(new SelectItem(TipoCliente.SIN_HIJOS.getValue(), "normal"));
            tipoClienteList.add(new SelectItem(TipoCliente.CON_HIJOS.getValue(), "padre"));
            Map<Long, ClienteAtributoCCDTO> clienteAtributos = new HashMap<>();

            dto.setAtributos(new ArrayList<>());
            zona0 = new ArrayList<>();
            zona1 = new ArrayList<>();
            zona2 = new ArrayList<>();
            zona3 = new ArrayList<>();
            zonaDefault = new ArrayList<>();

            // Crear / buscar la entidad
            if (!alta) {
                dto = clienteCCBusiness.findById(dto);

                cargarSeries();

                ClienteAtributoCCDTO filtro = new ClienteAtributoCCDTO();
                filtro.setCliente(dto);
                // Añadir los atributos asociados al cliente.
                List<ClienteAtributoCCDTO> calist = clienteAtributoCCBusiness.obtenerAtributosCliente(filtro);
                for (ClienteAtributoCCDTO ca : calist) {
                    addAtribute(ca);
                    clienteAtributos.put(ca.getAtributo().getId(), ca);
                }

                if (dto.getCiclo() != null) {
                    oldCodCiclo = dto.getCiclo().getId();
                }

                dto.setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(dto.getId())) >= 1);

                // por seguridad, no queremos cargar las contraseñas
                dto.setPasswordActual(dto.getTxtPasswordWeb());
                dto.setTxtPasswordWeb(StringUtils.isNoneBlank(dto.getTxtPasswordWeb()) && repeatTxtPasswordWebVisible ? CADENA_OFUSCAR_PASS_CLIENTE
                        : dto.getTxtPasswordWeb());
                dto.setRepeatTxtPasswordWeb(null);

            } else {
                dto.setNumDiasvenc("1");
                dto.setIndFacturable(1);
                dto.setAtributos(new ArrayList<ClienteAtributoCCDTO>());
                dto.setDirecciones(new ArrayList<DireccionClienteCCDTO>());
                dto.setFormapago(new FormaPagoCODTO());
                dto.setCensado(true);
                dto.setNumSerie(new NumSerieBIDTO());

                cargarSeries();

                if (dto.getCodClienteP() != null) {
                    padre = new ClienteCCDTO();
                    padre.setId(dto.getCodClienteP());
                    padre = clienteCCBusiness.findById(padre);
                }

                dto.setTipoIdentificador(
                        new TipoIdentificadorCCDTO(Long.parseLong(GosSystemEnum.instance.value(GosSystemEnum.DEF_CREATE_CLIENTE_IND_FIS)), null));
                if (TipoIdentificacionEnum.CIF.getValue() == dto.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.DNI.getValue() == dto.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == dto.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.NIF.getValue() == dto.getTipoIdentificador().getId().longValue()) {
                    dto.setNacionalidad(paisPorDefecto());
                }
                dto.setCodTipcliente(TipoCliente.SIN_HIJOS.getValue());
            }

            cargarCatCliente();

            if (dto.getNacionalidad() == null) {
                if (TipoIdentificacionEnum.CIF.getValue() == dto.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.DNI.getValue() == dto.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == dto.getTipoIdentificador().getId().longValue()
                        || TipoIdentificacionEnum.NIF.getValue() == dto.getTipoIdentificador().getId().longValue()) {
                    dto.setNacionalidad(paisPorDefecto());
                } else {
                    dto.setNacionalidad(new PaisGEDTO());
                }
            }

            if (!Boolean.TRUE.equals(dto.getBloqueado()) || GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)) {
                List<AtributosDTO> visibles = atributosCCBusiness
                        .find(new AtributosDTO().setIndVisibleObject(1).setTipoObject(TiposAtributoCCEnum.CLIENTES.getValue()));
                if (visibles != null) {
                    ClienteAtributoCCDTO clienteAtributo;
                    for (AtributosDTO a : visibles) {
                        if (!clienteAtributos.containsKey(a.getId())) {
                            clienteAtributo = new ClienteAtributoCCDTO(dto, a);

                            if (!StringUtils.isBlank(a.getDefecto())) {
                                switch (a.getIndTipoCampo()) {
                                    case 0:
                                    case 1:
                                        clienteAtributo.setName(a.getDefecto());
                                        break;
                                    case 2:
                                        if (StringUtils.equalsIgnoreCase(a.getDefecto(), "SYSDATE")) {
                                            clienteAtributo.setName(sdf_DDMMYYYY.format(new Date()));
                                        } else {
                                            clienteAtributo.setName(a.getDefecto());
                                        }
                                        break;
                                }
                            }

                            addAtribute(clienteAtributo);
                        }
                    }
                }
                visibles = null;
            }

            visibleAtributos = false;

            /**
             * Personalización de la pantalla para Granollers
             */
            if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.GRANOLLERS)
                    || StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.ESTABANELL)) {
                catImpositivaVisible = false;
                agrDescVisible = false;
                imprGrpTipoVisible = false;
                selectcicloVisible = false;
                txtEmailVisible = false;
                txtObsFacturaVisible = false;
                categoriaClienteVisible = false;
                categoriaClienteChangeVisible = true;

                if (dto.getCatCliente() != null && dto.getCatCliente().getId() == null) {
                    dto.getCatCliente().setId(
                            Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_COD_CATCLIENTE_RESIDENCIAL).getValor()));
                    vencimientoDisable = true;
                    dto.setNumDiasvenc("1");
                } else if (dto.getCatCliente() != null && dto.getCatCliente().getId() != null
                        && StringUtils.equalsIgnoreCase(dto.getCatCliente().getId().toString(),
                                paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_COD_CATCLIENTE_RESIDENCIAL).getValor())) {
                    vencimientoDisable = true;
                    dto.setNumDiasvenc("1");
                } else {
                    vencimientoDisable = false;
                }

                dto.setCatImpositiva(new CatImpositivaBIDTO(
                        Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_COD_CAT_IMPOSITIVA_DEFAULT).getValor())));
                dto.setGrpImpresion(new GRPImpresionDTO(
                        Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_COD_GRP_IMPRESION_DEFAULT).getValor())));
                dto.setCiclo(
                        new CiclosBIDTO(Long.parseLong(paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_COD_CICLO_DEFAULT).getValor())));
            }

            if (zona0 != null)
                Collections.sort(zona0, ClienteAttributoComparator.instance);
            if (zona1 != null)
                Collections.sort(zona1, ClienteAttributoComparator.instance);
            if (zona2 != null)
                Collections.sort(zona2, ClienteAttributoComparator.instance);
            if (zona3 != null)
                Collections.sort(zona3, ClienteAttributoComparator.instance);
            if (zonaDefault != null)
                Collections.sort(zonaDefault, ClienteAttributoComparator.instance);

            loadTipoDireccion();

            nacionalidades = paisGEBusiness.findAll(null);

            listFormaPago = obtenerFormasPagoPermisos();

            configFormaPagoPorEmpresa();
            cargarFormaPago();
            handleFormaPago(true);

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

    private List<FormaPagoCODTO> obtenerFormasPagoPermisos() throws BusinessException, RuleException {
        List<FormaPagoCODTO> entityList = formaPagoCOBusiness.findAll(null);
        if (entityList != null) {
            List<FormaPagoCODTO> listAuthFormaPago = new ArrayList<>(entityList.size());
            for (FormaPagoCODTO item : entityList) {
                if (StringUtils.isBlank(item.getTxtPermiso())
                        || (dto.getFormapago() != null && dto.getFormapago().getId() != null && dto.getFormapago().getId().equals(item.getId()))
                        || GosPermisosEnum.tienePermiso(item.getTxtPermiso())) {
                    listAuthFormaPago.add(item);
                }
            }
            return listAuthFormaPago;
        }
        return Collections.emptyList();
    }

    private void cargarSeries() throws BusinessException, RuleException {
        listNumSerie = numSerieBIBusiness.findAll(null);
        List<NumSerieBIDTO> nserieVisibles = new ArrayList<>(listNumSerie.size());
        if (dto.getNumSerie() == null) {
            dto.setNumSerie(new NumSerieBIDTO());
        }

        for (NumSerieBIDTO item : listNumSerie) {
            if (item.getIndVisible() != null && item.getIndVisible().intValue() == Constantes.ACTIVE
                    || dto.getNumSerie().getId() != null && item.getId().equals(dto.getNumSerie().getId())) {
                if (dto.getNumSerie().getId() != null && item.getId().equals(dto.getNumSerie().getId())) {
                    dto.getNumSerie().setName(item.getName());
                }
                nserieVisibles.add(item);
            }
        }

        if (alta && nserieVisibles.size() == 1) {
            dto.setNumSerie(nserieVisibles.get(0));
        }

        series = UtilsEnum.instance.parser2SelectItem(nserieVisibles);
    }

    /*
     * Si al menos hay una forma de pago asociada a una empresa, se establece que las forma de pago disponible dependeran la la empresa asociada a la
     * serie
     */
    private void configFormaPagoPorEmpresa() {
        for (FormaPagoCODTO iFormaPago : listFormaPago) {
            if (iFormaPago.getEmpresa() != null && iFormaPago.getEmpresa().getId() != null) {
                formaPagoPorEmpresa = true;
            }
        }
    }

    private void cargarFormaPago() {
        List<FormaPagoCODTO> localListFormaPago = new ArrayList<>();
        formaPago = new ArrayList<>();

        // Filtro las formas de pago si las formas de pago a mostrar depende de la empresa
        if (formaPagoPorEmpresa) {
            if (dto.getNumSerie() != null && dto.getNumSerie().getId() != null) {

                EmpresaBIDTO empresa = null;

                for (NumSerieBIDTO iSerie : listNumSerie) {
                    if (iSerie.getId().equals(dto.getNumSerie().getId())) {
                        empresa = iSerie.getEmpresa();
                        break;
                    }
                }

                if (empresa != null) {
                    for (FormaPagoCODTO iFormaPago : listFormaPago) {
                        if (iFormaPago.getEmpresa() != null && iFormaPago.getEmpresa().getId() != null
                                && iFormaPago.getEmpresa().getId().equals(empresa.getId())) {
                            localListFormaPago.add(iFormaPago);
                        }
                    }
                }
            }
        } else {
            localListFormaPago = listFormaPago;
        }

        if (localListFormaPago != null && !localListFormaPago.isEmpty()) {
            if (dto.getFormapago() != null && dto.getFormapago().getId() != null) {
                FormaPagoCODTO newFormaPago = null;

                for (FormaPagoCODTO item : localListFormaPago) {
                    if (item.getId().equals(dto.getFormapago().getId())) {
                        newFormaPago = UtilsEnum.instance.clone(item);
                        break;
                    }
                }

                if (newFormaPago != null) {
                    dto.setFormapago(newFormaPago);
                } else {
                    dto.setFormapago(new FormaPagoCODTO());
                }
            } else {
                dto.setFormapago(new FormaPagoCODTO());

                // Establecemos por defecto la primera forma de pago visible, pero sólo si no trabajamos por empresas
                if (!formaPagoPorEmpresa) {
                    for (FormaPagoCODTO itemPago : localListFormaPago) {
                        if (Boolean.TRUE.equals(itemPago.getBindVisible())) {
                            dto.setFormapago(UtilsEnum.instance.clone(itemPago));
                            break;
                        }
                    }
                }
            }

            for (FormaPagoCODTO ele : localListFormaPago) {
                if (ele.getBindVisible() || (dto.getFormapago() != null && ele.getId().equals(dto.getFormapago().getId()))) {
                    formaPago.add(new SelectItem(ele.getId(), ele.getName()));
                }
            }
        } else {
            dto.setFormapago(new FormaPagoCODTO());
        }
    }

    public void handleNumSerie() {
        cargarFormaPago();
    }

    public PaisGEDTO paisPorDefecto() {
        return new PaisGEDTO(Constantes.PAIS_ESP, "España", 1);
    }

    private void addAtribute(ClienteAtributoCCDTO item) {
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
                            zonaDefault.add(item);
                        }
                    }
                }
            }
        } else {
            zonaDefault.add(item);
        }
    }

    private void removeAtribute(ClienteAtributoCCDTO item) {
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
                            zonaDefault.remove(item);
                        }
                    }
                }
            }
        } else {
            zonaDefault.remove(item);
        }
    }

    public void categoriaClienteChange(ValueChangeEvent event) {
        /**
         * Personalización de la pantalla para Granollers
         */
        if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.GRANOLLERS)
                || StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.ESTABANELL)) {
            try {
                if (StringUtils.equalsIgnoreCase(event.getNewValue().toString(),
                        paramGSBusiness.obtenerParametro(FinalParamGSEnum.GRANOLLERS_COD_CATCLIENTE_RESIDENCIAL).getValor())) {
                    vencimientoDisable = true;
                    dto.setNumDiasvenc("1");
                } else {
                    vencimientoDisable = false;
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    /**
     * 
     */
    private ClienteCCDTO createCustomer() {
        ClienteCCDTO customer = new ClienteCCDTO();
        this.alta = true;

        String sId = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());

        if (StringUtils.isNotBlank(sId)) {
            try {
                customer.setId(Long.parseLong(sId));
                this.alta = false;
            } catch (Exception ex) {
                logger.warn(ex);
            }
        } else {
            String parentCustomer = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            if (StringUtils.isNotBlank(parentCustomer)) {
                try {
                    customer.setCodClienteP(Long.parseLong(parentCustomer));
                } catch (Exception ex) {
                    logger.warn(ex);
                }
            }
        }
        return customer;
    }

    public void handleDNI() {
        dto.setCensado(TipoIdentificacionEnum.CIF.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.DNI.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.NIE.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.NIF.getValue() == dto.getTipoIdentificador().getId().longValue());

        if (TipoIdentificacionEnum.CIF.getValue() == dto.getTipoIdentificador().getId().longValue()) {
            dto.setTxtLastApellido("");
            dto.setTxtApellido("");
            dto.setNacionalidad(paisPorDefecto());
        }

        if (TipoIdentificacionEnum.DNI.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.NIF.getValue() == dto.getTipoIdentificador().getId().longValue()) {
            dto.setNacionalidad(paisPorDefecto());
        }

        if (TipoIdentificacionEnum.NIE.getValue() == dto.getTipoIdentificador().getId().longValue()
                || TipoIdentificacionEnum.PASAPORTE.getValue() == dto.getTipoIdentificador().getId().longValue()) {
            dto.setNacionalidad(new PaisGEDTO());
        }

    }

    public void handleFormaPago(boolean init) {
        this.codCuenta = false;
        if (dto.getFormapago().getId() != null && listFormaPago != null) {
            for (FormaPagoCODTO item : listFormaPago) {
                if (item.getId().longValue() == dto.getFormapago().getId().longValue()) {
                    this.codCuenta = item.getCodN19() != null && item.getCodN19() > 0;
                    dto.getFormapago().setCodN19(item.getCodN19());
                    dto.getFormapago().setIndTipo(item.getIndTipo());
                    if (!init) {
                        Integer indTipo = item.getIndTipo();

                        if (indTipo == 0 && item.getCodN19() != null && item.getCodN19() > 0) {
                            indTipo = FormaPagoEnum.DOMICILIACION.getId();
                        }

                        if (indTipo.equals(this.formaPagoIndTipoOriginal)) {
                            dto.setTxtNumformatopago(this.txtNumformatopagoOriginal);
                            dto.setFecHastaNumFormatoPago(this.fecHastaNumFormatoPagoOriginal);
                        } else {
                            dto.setTxtNumformatopago(null);
                            dto.setFecHastaNumFormatoPago(null);
                        }
                    } else {
                        this.formaPagoIndTipoOriginal = item.getIndTipo();

                        if (this.formaPagoIndTipoOriginal == 0) {
                            if (item.getCodN19() != null && item.getCodN19() > 0) {
                                this.formaPagoIndTipoOriginal = FormaPagoEnum.DOMICILIACION.getId();
                                this.txtNumformatopagoOriginal = dto.getTxtNumformatopago();
                                this.fecHastaNumFormatoPagoOriginal = null;
                            }
                        } else {
                            this.txtNumformatopagoOriginal = dto.getTxtNumformatopago();
                            this.fecHastaNumFormatoPagoOriginal = dto.getFecHastaNumFormatoPago();
                        }
                    }
                    break;
                }
            }
        }
    }

    public void cargarHistoricoAtributo(ActionEvent evt) {
        ClienteAtributoCCDTO atributo = (ClienteAtributoCCDTO) evt.getComponent().getAttributes().get("ele");
        atributosHistoricos = new ArrayList<>();
        if (dto.getId() != null && atributo != null) {
            try {
                atributo.setCliente(dto);
                atributosHistoricos = clienteAtributoCCBusiness.obtenerHistoricoAtributosCliente(atributo);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
        }
    }

    public void eliminarAtributo(ActionEvent evt) {
        ClienteAtributoCCDTO atributo = (ClienteAtributoCCDTO) evt.getComponent().getAttributes().get("ele");
        if (atributo != null) {
            if (!alta) {
                if (dto.getAtributosEliminar() == null) {
                    dto.setAtributosEliminar(new ArrayList<>());
                }
                dto.getAtributosEliminar().add(atributo);
            }
            removeAtribute(atributo);
            // dto.getAtributos().remove(atributo);
        }
    }

    // public void calcularIBAN(ActionEvent event) {
    // String iban = ValidateCCCIBAN.instance.getIBAN(StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", ""));
    // if (!StringUtils.isBlank(iban)) {
    // dto.setTxtNumformatopago(iban);
    // FacesContext.getCurrentInstance().addMessage(
    // null,
    // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
    // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_TO_IBAN)));
    // } else {
    // FacesContext.getCurrentInstance().addMessage(
    // null,
    // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
    // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID)));
    // }
    // }

    public String guardarSinValidarRepetidos() {
        String outcome = null;
        try {
            Long token = clienteCCBusiness.obtenerCodPassToken(dto);
            if (token == dto.getCodPassToken() || (token != null && token.equals(dto.getCodPassToken()))) {
                dto.setAtributos(new ArrayList<>());
                if (zona0 != null && !zona0.isEmpty()) {
                    dto.getAtributos().addAll(zona0);
                }
                if (zona1 != null && !zona1.isEmpty()) {
                    dto.getAtributos().addAll(zona1);
                }
                if (zona2 != null && !zona2.isEmpty()) {
                    dto.getAtributos().addAll(zona2);
                }
                if (zona3 != null && !zona3.isEmpty()) {
                    dto.getAtributos().addAll(zona3);
                }
                if (zonaDefault != null && !zonaDefault.isEmpty()) {
                    dto.getAtributos().addAll(zonaDefault);
                }
                if (valid()) {
                    if (listFormaPago != null && !listFormaPago.isEmpty() && dto.getFormapago() != null && dto.getFormapago().getId() != null) {
                        for (FormaPagoCODTO item : listFormaPago) {
                            if (item.getId().equals(dto.getFormapago().getId())) {
                                dto.setFormapago(UtilsEnum.instance.clone(item));
                                break;
                            }
                        }
                    }
                    if (alta) {
                        clienteCCBusiness.create(dto);
                    } else {
                        dto.setCicloModificado(!dto.getCiclo().getId().equals(oldCodCiclo));
                        clienteCCBusiness.modify(dto);
                    }

                    if (alta && (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.GRANOLLERS)
                            || StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID),
                                    Constantes.ClienteId.ESTABANELL))) {
                        outcome = StaticRed.CONFIRMAR_ACCION + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                                + dto.getId() + StaticRed.AND + AttributeEnum.TIPO.name().toLowerCase() + "=" + ConfirmarAccionBean.ALTA_SAGE;
                    } else {
                        List<SistemasProvisionPRDTO> list = sistemasProvisionPRBusiness.find(new SistemasProvisionPRDTO().setIndVisibleAltaObject(1));

                        if (list != null && !list.isEmpty()) {
                            boolean tienePermiso = false;

                            for (SistemasProvisionPRDTO item : list) {
                                switch (ProvisionEnum.inverse(item.getId().intValue())) {
                                    case AIRENETWORK:
                                        tienePermiso = tienePermiso || GosPermisosEnum.tienePermiso(GosPermisosEnum.AIRENETWORK);
                                        break;
                                    case CALIX:
                                        tienePermiso = tienePermiso || GosPermisosEnum.tienePermiso(GosPermisosEnum.CALIX);
                                        break;
                                    case FELIX:
                                        tienePermiso = tienePermiso || GosPermisosEnum.tienePermiso(GosPermisosEnum.ALEA_FELIX);
                                        break;
                                    case KRILL:
                                        tienePermiso = tienePermiso || GosPermisosEnum.tienePermiso(GosPermisosEnum.KRILL);
                                        break;
                                    case MASMOVIL:
                                        tienePermiso = tienePermiso || GosPermisosEnum.tienePermiso(GosPermisosEnum.MASMOVIL);
                                        break;
                                    case SAGE:
                                        tienePermiso = tienePermiso || GosPermisosEnum.tienePermiso(GosPermisosEnum.SAGE);
                                        break;
                                }
                            }

                            if (tienePermiso)
                                outcome = StaticRed.PROVISION_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                                        + "=" + dto.getId();
                        }
                        if (StringUtils.isBlank(outcome)) {
                            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                                    + "=" + dto.getId();
                        }
                    }
                }
            } else {
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.ERROR_RECURSO_DESACTUALIZADO, true);
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            if (alta) {
                dto.setId(null);
                dto.setCodSec(null);
            }
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            if (alta) {
                dto.setId(null);
                dto.setCodSec(null);
            }
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    /**
     * Acción principal de la pantalla.
     * 
     * @return redirección.
     */
    public String guardar() {
        String outcome = null;

        aviso = "";

        try {
            if (valid()) {

                dto.setTxtPasswordWeb(dto.getPasswordActual());
                dto.setRepeatTxtPasswordWeb(dto.getPasswordActual());

                int maxResults = 5; // cuenta de 0 a 5 más uno q mete por contar despues del if
                int contador = 0;
                // if (true) {
                List<Long> listClientes = null;

                if (!StringUtils.isBlank(dto.getTxtNombre())) {
                    ClienteCCDTO dtoFind = new ClienteCCDTO();
                    dtoFind.setId(dto.getId());
                    dtoFind.setTxtNombre(StringUtils.trim(StringUtils.replace(StringUtils.trim(dto.getName()), "  ", " ")));
                    listClientes = clienteCCBusiness.buscarNombreUnico(dtoFind);
                    dtoFind = null;
                    if (listClientes != null && !listClientes.isEmpty()) {
                        contador = 0;
                        StringBuilder sbuild = new StringBuilder();
                        for (Long ele : listClientes) {
                            sbuild.append(ele).append(", ");

                            if (contador > maxResults) {
                                sbuild.append(".....");
                                break;
                            }
                            contador++;
                        }
                        if (!StringUtils.isBlank(aviso)) {
                            aviso += " <br /> <br />";
                        }
                        aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_NOMBRE, dto.getName(),
                                sbuild.substring(0, sbuild.length() - 2));
                        sbuild = null;
                    }
                    listClientes = null;
                }

                if (!StringUtils.isBlank(dto.getTxtNumtelf1())) {
                    listClientes = clienteCCBusiness.buscarTelefono1Unico(dto);
                    if (listClientes != null && !listClientes.isEmpty()) {
                        contador = 0;
                        StringBuilder sbuild = new StringBuilder();
                        for (Long ele : listClientes) {
                            sbuild.append(ele).append(", ");

                            if (contador > maxResults) {
                                sbuild.append(".....");
                                break;
                            }
                            contador++;
                        }
                        if (!StringUtils.isBlank(aviso)) {
                            aviso += " <br /> <br />";
                        }
                        aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_TELEF1,
                                dto.getTxtNumtelf1(), sbuild.substring(0, sbuild.length() - 2));
                        sbuild = null;
                    }
                    listClientes = null;
                }

                if (!StringUtils.isBlank(dto.getTxtNumtelf2())) {
                    listClientes = clienteCCBusiness.buscarTelefono2Unico(dto);
                    if (listClientes != null && !listClientes.isEmpty()) {
                        contador = 0;
                        StringBuilder sbuild = new StringBuilder();
                        for (Long ele : listClientes) {
                            sbuild.append(ele).append(", ");

                            if (contador > maxResults) {
                                sbuild.append(".....");
                                break;
                            }
                            contador++;
                        }
                        if (!StringUtils.isBlank(aviso)) {
                            aviso += " <br /> <br />";
                        }
                        aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_TELEF2,
                                dto.getTxtNumtelf2(), sbuild.substring(0, sbuild.length() - 2));
                        sbuild = null;
                    }
                    listClientes = null;
                }
                if (!StringUtils.isBlank(dto.getTxtIndfiscal())) {
                    listClientes = clienteCCBusiness.buscarDNIUnico(dto);
                    if (listClientes != null && !listClientes.isEmpty()) {
                        // Existe otro cliente con el mismo indentificador fiscal (asdfasdfasdf)

                        contador = 0;
                        StringBuilder sbuild = new StringBuilder();
                        for (Long ele : listClientes) {
                            sbuild.append(ele).append(", ");

                            if (contador > maxResults) {
                                sbuild.append(".....");
                                break;
                            }
                            contador++;
                        }
                        if (!StringUtils.isBlank(aviso)) {
                            aviso += " <br /> <br />";
                        }
                        aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_IDFISCAL,
                                dto.getTxtIndfiscal(), sbuild.substring(0, sbuild.length() - 2));
                        sbuild = null;
                    }
                    listClientes = null;
                }

                if (this.getDto().getFormapago() != null && this.getDto().getFormapago().getCodN19() != null
                        && this.getDto().getFormapago().getCodN19() > 0) {
                    if (!StringUtils.isBlank(this.getDto().getTxtNumformatopago())) {
                        listClientes = clienteCCBusiness.buscarCCCUnico(dto);
                        if (listClientes != null && !listClientes.isEmpty()) {
                            // Existe otro cliente con el mismo número de cuenta (xxxxxxxxxxx);

                            contador = 0;
                            StringBuilder sbuild = new StringBuilder();
                            for (Long ele : listClientes) {
                                sbuild.append(ele).append(", ");

                                if (contador > maxResults) {
                                    sbuild.append(".....");
                                    break;
                                }
                                contador++;
                            }

                            if (!StringUtils.isBlank(aviso)) {
                                aviso += " <br /> <br />";
                            }
                            aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_CCC,
                                    dto.getTxtNumformatopago(), sbuild.substring(0, sbuild.length() - 2));
                            sbuild = null;
                        }
                        listClientes = null;
                    }
                }

                if (!StringUtils.isBlank(dto.getTxtEmail())) {
                    listClientes = clienteCCBusiness.buscarMAILUnico(dto);
                    if (listClientes != null && !listClientes.isEmpty()) {
                        // Existe otro cliente con el mismo email (xxxxxxxxxxx);

                        contador = 0;
                        StringBuilder sbuild = new StringBuilder();
                        for (Long ele : listClientes) {
                            sbuild.append(ele).append(", ");

                            if (contador > maxResults) {
                                sbuild.append(".....");
                                break;
                            }
                            contador++;
                        }

                        if (!StringUtils.isBlank(aviso)) {
                            aviso += " <br /> <br />";
                        }
                        aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_MAIL, dto.getTxtEmail(),
                                sbuild.substring(0, sbuild.length() - 2));
                        sbuild = null;
                    }
                    listClientes = null;
                }

                if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
                    DireccionCCConverter dc = new DireccionCCConverter();
                    List<String> direstring = new ArrayList<String>();
                    boolean existe = false;
                    String aux = "";
                    for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                        // si existe mostramos el aviso
                        aux = dc.getAsString(FacesContext.getCurrentInstance(), null, item.getDireccion());
                        existe = false;
                        for (String ele : direstring) {
                            if (StringUtils.equalsIgnoreCase(ele, aux)) {
                                existe = true;
                                break;
                            }
                        }
                        if (!existe) {
                            direstring.add(aux);
                            listClientes = direccionClienteCCBusiness.existeDireccion(item);
                            if (listClientes != null && !listClientes.isEmpty()) {
                                // Existe otro cliente con el mismo email (xxxxxxxxxxx);
                                contador = 0;
                                StringBuilder sbuild = new StringBuilder();
                                for (Long ele : listClientes) {
                                    sbuild.append(ele).append(", ");

                                    if (contador > maxResults) {
                                        sbuild.append(".....");
                                        break;
                                    }
                                    contador++;
                                }

                                if (!StringUtils.isBlank(aviso)) {
                                    aviso += " <br /> <br />";
                                }
                                aviso += UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_REPE_DIR,
                                        dc.getAsString(FacesContext.getCurrentInstance(), null, item.getDireccion()),
                                        sbuild.substring(0, sbuild.length() - 2));
                                sbuild = null;
                            }
                            listClientes = null;
                        }
                    }
                }

                if (StringUtils.isBlank(aviso)) {
                    outcome = guardarSinValidarRepetidos();
                } else {
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.ERROR_VALIDACION, true);
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
        }

        return outcome;
    }

    public void validarCodCliente() {

        messageValidarCodCliente = "";
        try {
            clienteCCBusiness.validarCodigo(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            messageValidarCodCliente = e.getMessage();
        }
    }

    public void editarDireccion(ActionEvent event) {
        DireccionCCDTO dir = (DireccionCCDTO) event.getComponent().getAttributes().get("element");
        if (dir != null) {
            managerDireccionCC.inicializarDireccion(dir);
            managerDireccionCC.mostrar(false);
            managerDireccionCC.setBloqueo(true);
        }
    }

    public void eliminarDireccion(ActionEvent event) {
        DireccionClienteCCDTO dir = (DireccionClienteCCDTO) event.getComponent().getAttributes().get("element");
        if (dir != null && dir.getDireccion() != null) {
            if (dir.getDireccion().getId() != null) {
                for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                    if (dir.getDireccion().getId().equals(item.getDireccion().getId())) {
                        item.setBorrar(true);
                        break;
                    }
                }
            } else {
                dto.getDirecciones().remove(dir);
            }
        }
    }

    public void anadirDireccion(ActionEvent event) {
        Map<Long, DireccionCCDTO> direcciones = new HashMap<Long, DireccionCCDTO>();
        if (dto != null) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (!item.isBorrar()) {
                    direcciones.put(item.getDireccion().getTipoDireccion().getId(), item.getDireccion());
                }
            }

            Long preSelectedTDir = null;
            // iteramos para marcar la direccion por defecto que se va dar de alta
            if (direcciones != null && !direcciones.isEmpty()) {
                for (Long idTipoDir : cacheDir.keySet()) {
                    if (idTipoDir.longValue() != TipoDireccionEnum.PROVEEDOR.getValor() && !direcciones.containsKey(idTipoDir)) {
                        preSelectedTDir = idTipoDir;
                    }
                }
            } else {
                preSelectedTDir = TipoDireccionEnum.FACTURACION.getValor();
            }

            if (preSelectedTDir != null) {
                DireccionCCDTO dtoDir = new DireccionCCDTO();
                dtoDir.setTipoDireccion(new TipoDireccionCCDTO());
                dtoDir.getTipoDireccion().setId(preSelectedTDir);
                managerDireccionCC.inicializarDireccion(dtoDir, new ListenerDireccionCC() {
                    @Override
                    public void guardarDireccion(DireccionCCDTO dir) {
                        EditarClienteBean.this.guardarDireccionNueva(dir);
                    }

                    @Override
                    public long getIDBean() {
                        return serialVersionUID;
                    }
                });
                managerDireccionCC.setBloqueo(false);
                managerDireccionCC.mostrar(true);
                // se añade por defeccto la dirección de instalación que es obligatoria, sólo para el caso de alta.
                if (alta && preSelectedTDir == TipoDireccionEnum.FACTURACION.getValor()) {
                    managerDireccionCC.getSelectedTiposDir().remove(2);
                    managerDireccionCC.getSelectedTiposDir().add(2, String.valueOf(TipoDireccionEnum.INSTALACION.getValor()));
                }
            } else {
                managerDireccionCC.setVisible(false);
                // Error ya le ha asignado todas las direcciones posibles al usuario
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DIR_LIMIT)));
            }
        }
    }

    private boolean valid() throws BusinessException, RuleException {
        // Validar DNI
        boolean valido = true;

        if (StringUtils.isBlank(dto.getName())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_NOMBRE)));
        }

        if (StringUtils.isBlank(dto.getTxtIndfiscal())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CIFNIF)));
        }

        switch (TipoIdentificacionEnum.inverse(this.dto.getTipoIdentificador().getId().longValue())) {

            case NIF:
                if (!ValidateCIFNIF.instance.validateNIF(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIF_NVALID)));
                }
                if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId() != Constantes.PAIS_ESP) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL)));
                }
                break;
            case DNI:
                if (!ValidateCIFNIF.instance.validateNIF(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DNI_NVALID)));
                }
                if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId() != Constantes.PAIS_ESP) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL)));
                }
                break;
            case CIF:
                if (!ValidateCIFNIF.instance.validateCIF(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CIF_NVALID)));
                }
                if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId() != Constantes.PAIS_ESP) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL)));
                }
                break;
            case NIE:
                if (!ValidateCIFNIF.instance.validateNIE(dto.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIE_NVALID)));
                }
                if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId() == Constantes.PAIS_ESP) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_NO_ESP_OBL)));
                }
                break;
            case PASAPORTE:
                if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId() == Constantes.PAIS_ESP) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_NO_ESP_OBL)));
                }
                break;
            default:
                // Nada que hacer
                //

        }

        //
        // Valido que la identificación fiscal no esté en la lista negra
        //
        if (!StringUtils.isBlank(dto.getTxtIndfiscal())) {
            List<BlackListCLDTO> blackList = blackListCLBusiness.find(new BlackListCLDTO(dto.getTxtIndfiscal()));
            if (blackList != null && !blackList.isEmpty()) {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_BLACK_LIST)));
            }
        }

        // TODO: Validar q tiene asociada una dirección de facturación.
        if (dto.getDirecciones() == null || dto.getDirecciones().isEmpty()) {
            // La dirección de facturación es obligatoria.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_FACT)));
            valido = false;
        } else {
            boolean encontradoFacturacion = false;
            boolean encontradoInstalacion = false;
            for (DireccionClienteCCDTO dir : dto.getDirecciones()) {
                if (dir.getDireccion() == null || dir.getDireccion().getTipoDireccion() == null
                        || dir.getDireccion().getTipoDireccion().getId() == null || dir.getDireccion().getTipoDireccion().getId().longValue() <= 0
                        || dir.getDireccion().getLocalidad() == null || dir.getDireccion().getLocalidad().getId() == null) {
                    // Error dirreccion incorrecta.
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR)));
                    valido = false;
                    break;
                } else {
                    if (!encontradoFacturacion
                            && TipoDireccionEnum.FACTURACION.getValor() == dir.getDireccion().getTipoDireccion().getId().longValue()) {
                        encontradoFacturacion = true;
                    }
                    if (!encontradoInstalacion
                            && TipoDireccionEnum.INSTALACION.getValor() == dir.getDireccion().getTipoDireccion().getId().longValue()) {
                        encontradoInstalacion = true;
                    }
                }
            }

            if (!encontradoFacturacion) {
                valido = false;
                // La dirección de facturación es obligatoria.
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_FACT)));
            }

            if (!encontradoInstalacion) {
                valido = false;
                // La dirección de facturación es obligatoria.
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_INST)));
            }
        }

        if (dto.getCatCliente() == null || dto.getCatCliente().getId() == null || dto.getCatCliente().getId().longValue() < 0) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CATCLIENTE)));
        }

        if (dto.getFormapago() == null || dto.getFormapago().getId() == null || dto.getFormapago().getId().longValue() < 0) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO)));
        }
        // sólo alta se elimina
        // if (alta) { // Solo validamos el núm de cuenta en modo alta.
        // CCC --> mask="9999-9999-99-9999999999"/>
        if (this.getDto().getFormapago() != null && this.getDto().getFormapago().getCodN19() != null
                && this.getDto().getFormapago().getCodN19() > 0) {
            if (!StringUtils.isBlank(this.getDto().getTxtNumformatopago())) {
                String ccc = StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", "");

                if (!StringUtils.isBlank(ccc) && ccc.length() == 20 && ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                    ccc = ValidateCCCIBAN.instance.getIBAN(ccc);
                }

                // ValidateCCCIBAN.instance.getIBAN(StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", ""))
                if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID)));
                } else {
                    this.getDto().setTxtNumformatopago(ccc);
                }

            } else {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO)));
            }
        }
        // }

        if (catImpositivaVisible
                && (dto.getCatImpositiva() == null || dto.getCatImpositiva().getId() == null || dto.getCatImpositiva().getId().longValue() < 0)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CATIMPOSITIVA)));
        }

        if (StringUtils.isBlank(dto.getNumDiasvenc())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_VENCIMIENTO)));
        }

        if (dto.getTipoImpresion() == null || dto.getTipoImpresion().getId() == null || dto.getTipoImpresion().getId().longValue() < 0) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_TIPOIMPRESO)));
        }

        if (imprGrpTipoVisible
                && (dto.getGrpImpresion() == null || dto.getGrpImpresion().getId() == null || dto.getGrpImpresion().getId().longValue() < 0)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_GRUPOIMPRESION, fieldNameCalsificacion)));
        }
        // no aplica --
        // if (dto.getFacturable() == null) {
        // valido = false;
        // FacesContext.getCurrentInstance().addMessage(
        // null,
        // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
        // .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FACTURABLE)));
        // }

        if (selectcicloVisible && (dto.getCiclo() == null || dto.getCiclo().getId() == null || dto.getCiclo().getId().longValue() < 0)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CICLO)));
        }

        if (!StringUtils.isBlank(dto.getTxtEmail())) {
            EmailValidator ev = new EmailValidator();
            try {
                ev.validate(FacesContext.getCurrentInstance(), null, dto.getTxtEmail());
            } catch (ValidatorException ve) {
                FacesContext.getCurrentInstance().addMessage(null, ve.getFacesMessage());
                valido = false;
            }
        }

        if (validarTelefono) {
            dto.setTxtNumtelf1(StringUtils.trim(dto.getTxtNumtelf1()));
            dto.setTxtNumtelf2(StringUtils.trim(dto.getTxtNumtelf2()));

            if (!StringUtils.isBlank(dto.getTxtNumtelf1())) {
                String[] numtelef = StringUtils.split(StringUtils.replace(dto.getTxtNumtelf1(), ",", ";"), ";");
                for (String phone : numtelef) {
                    if (!StringUtils.isBlank(phone)) {
                        try {
                            Long.parseLong(phone.replaceAll("\\p{Punct}", ""));
                        } catch (Exception ex) {
                            valido = false;
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_TELEF1, phone)));
                        }
                    }
                }
            }

            if (!StringUtils.isBlank(dto.getTxtNumtelf2())) {
                String[] numtelef = StringUtils.split(StringUtils.replace(dto.getTxtNumtelf2(), ",", ";"), ";");
                for (String phone : numtelef) {
                    if (!StringUtils.isBlank(phone)) {
                        try {
                            Long.parseLong(phone.replaceAll("\\p{Punct}", ""));
                        } catch (Exception ex) {
                            valido = false;
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_TELEF2, phone)));
                        }
                    }
                }
            }
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO ca : dto.getAtributos()) {
                if (ca.getAtributo().isBindObligatorio() && StringUtils.isBlank(ca.getName())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_ATRIBUTO, ca.getAtributo().getName())));
                }
            }
        }

        if (!series.isEmpty() && (dto.getNumSerie() == null || dto.getNumSerie().getId() == null)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_NUMSERIE_OBLIGATORIO)));
        }

        // if (codCuenta) {
        // Long val = null;
        // try {
        // val = Long.parseLong(dto.getNumDiasvenc());
        // } catch (Exception ex) {
        // val = null;
        // }
        //
        // if (StringUtils.isBlank(dto.getNumDiasvenc()) || (val != null && val.longValue() < 0)) {
        // valido = false;
        // FacesContext.getCurrentInstance().addMessage(
        // null,
        // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
        // .getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_CLIENTE_NUM_DIAS_VENC)));
        // }
        // }

        return validarPassUsuarioIntranet(dto, valido);
    }

    private boolean validarPassUsuarioIntranet(ClienteCCDTO dto, boolean valido) {
        if (!repeatTxtPasswordWebVisible) {
            dto.setPasswordActual(dto.getTxtPasswordWeb());
            return valido;
        }

        if (StringUtils.isBlank(dto.getTxtPasswordWeb()) && StringUtils.isBlank(dto.getRepeatTxtPasswordWeb())) {
            dto.setPasswordActual(null);
        } else {
            if (StringUtils.equals(dto.getTxtPasswordWeb(), dto.getRepeatTxtPasswordWeb())) {
                if (StringUtils.equals(dto.getTxtPasswordWeb(), CADENA_OFUSCAR_PASS_CLIENTE)) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_PASSWORD_NO_VALIDA)));
                } else {
                    dto.setPasswordActual(dto.getTxtPasswordWeb());
                }
            } else {
                if (!(StringUtils.equals(dto.getTxtPasswordWeb(), CADENA_OFUSCAR_PASS_CLIENTE)
                        && StringUtils.isBlank(dto.getRepeatTxtPasswordWeb()))) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_PASSWORD_NO_IGUALES)));
                }
            }
        }

        return valido;
    }

    public void guardarDireccionNueva(DireccionCCDTO dir) {

        List<DireccionClienteCCDTO> listDir = new ArrayList<DireccionClienteCCDTO>();
        boolean exist = false;
        if (dir.getIdTiposDireccion() != null && !dir.getIdTiposDireccion().isEmpty()) {
            for (Long item : dir.getIdTiposDireccion()) {
                exist = false;
                for (DireccionClienteCCDTO ele : dto.getDirecciones()) {
                    if (!ele.isBorrar() && ele.getDireccion().getTipoDireccion().getId().equals(item)) {
                        exist = true;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DIR_REPETIDA, ele.getDireccion().getTipoDireccion().getName())));
                        break;
                    }
                }
                if (!exist) {
                    listDir.add(copiarDireccion(dir, item));
                }
            }
        }
        dto.getDirecciones().addAll(listDir);
    }

    private DireccionClienteCCDTO copiarDireccion(DireccionCCDTO dir, Long idTipo) {
        DireccionClienteCCDTO dirCliente = new DireccionClienteCCDTO();

        if (dir != null) {
            dirCliente.setBorrar(false);
            dirCliente.setCliente(dto);
            dir.setTipoDireccion(obtenerTipoDireccion(idTipo));
            dirCliente.setDireccion(UtilsEnum.instance.clone(dir));
        }
        return dirCliente;
    }

    private void loadTipoDireccion() throws BusinessException, RuleException {
        List<TipoDireccionCCDTO> list = tipoDireccionCCBusiness.findAll(null);
        if (list != null && !list.isEmpty()) {
            cacheDir = new HashMap<>();
            for (TipoDireccionCCDTO item : list) {
                cacheDir.put(item.getId(), item);
            }
        }

    }

    private TipoDireccionCCDTO obtenerTipoDireccion(Long id) {
        TipoDireccionCCDTO tdir = null;

        if (cacheDir == null) {
            cacheDir = new HashMap<Long, TipoDireccionCCDTO>();
        }

        if (cacheDir.containsKey(id)) {
            tdir = cacheDir.get(id);
        } else {
            try {
                tdir = tipoDireccionCCBusiness.findById(new TipoDireccionCCDTO(id, null));
            } catch (Exception e) {
                logger.error(e.getMessage(), new BusinessException(e.getMessage(), e));
            }
            cacheDir.put(tdir.getId(), tdir);
        }

        return tdir;
    }

    public void abrirAtributos(ActionEvent evt) {
        try {
            AtributosDTO filtro = new AtributosDTO();
            filtro.setTipo(TiposAtributoCCEnum.CLIENTES.getValue());
            filtro.setExcluir(new ArrayList<Long>());

            if (this.zona0 != null) {
                for (ClienteAtributoCCDTO at : this.zona0) {
                    filtro.getExcluir().add(at.getAtributo().getId());
                }
            }
            if (this.zona1 != null) {
                for (ClienteAtributoCCDTO at : this.zona1) {
                    filtro.getExcluir().add(at.getAtributo().getId());
                }
            }
            if (this.zona2 != null) {
                for (ClienteAtributoCCDTO at : this.zona2) {
                    filtro.getExcluir().add(at.getAtributo().getId());
                }
            }
            if (this.zona3 != null) {
                for (ClienteAtributoCCDTO at : this.zona3) {
                    filtro.getExcluir().add(at.getAtributo().getId());
                }
            }
            if (this.zonaDefault != null) {
                for (ClienteAtributoCCDTO at : this.zonaDefault) {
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
        ClienteAtributoCCDTO clienteAtributos = null;
        SimpleDateFormat sdf_DDMMYYYY = new SimpleDateFormat("dd/MM/yyyy");

        if (selectedAtrib != null) {
            for (AtributosDTO item : selectedAtrib) {
                if (alta || !alta && !buscaYModificaAtributoEliminado(item)) {
                    if (!exists(item)) {
                        clienteAtributos = new ClienteAtributoCCDTO();
                        clienteAtributos.setCliente(dto);
                        clienteAtributos.setAtributo(item);

                        if (!StringUtils.isBlank(item.getDefecto())) {
                            switch (item.getIndTipoCampo()) {
                                case 0:
                                case 1:
                                    clienteAtributos.setName(item.getDefecto());
                                    break;
                                case 2:
                                    if (StringUtils.equalsIgnoreCase(item.getDefecto(), "SYSDATE")) {
                                        clienteAtributos.setName(sdf_DDMMYYYY.format(new Date()));
                                    } else {
                                        clienteAtributos.setName(item.getDefecto());
                                    }
                                    break;
                            }
                        }

                        addAtribute(clienteAtributos);
                    }
                }
            }

            Collections.sort(zona0, ClienteAttributoComparator.instance);
            Collections.sort(zona1, ClienteAttributoComparator.instance);
            Collections.sort(zona2, ClienteAttributoComparator.instance);
            Collections.sort(zona3, ClienteAttributoComparator.instance);
            Collections.sort(zonaDefault, ClienteAttributoComparator.instance);

        }

        visibleAtributos = false;
    }

    /*
     * devuelve true si el atributo ya existe, actualiza el dto pasando el atributo al listado de no eliminados devuelve false si el atributo no exite
     * en el listado de eliminados.
     */
    private boolean buscaYModificaAtributoEliminado(AtributosDTO ele) {
        ClienteAtributoCCDTO encontrado = null;
        if (dto.getAtributosEliminar() == null || dto.getAtributosEliminar().isEmpty())
            return false;

        for (ClienteAtributoCCDTO c : dto.getAtributosEliminar()) {
            if (c.getAtributo().getId().equals(ele.getId())) {
                encontrado = c;
                break;
            }
        }

        if (encontrado != null) {
            dto.getAtributosEliminar().remove(encontrado);
            addAtribute(encontrado);
            // dto.getAtributos().add(encontrado);
        }

        return encontrado != null;
    }

    private boolean exists(AtributosDTO ele) {
        boolean result = false;

        if (zona0 != null && !zona0.isEmpty()) {
            for (ClienteAtributoCCDTO item : zona0) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona1 != null && !zona1.isEmpty()) {
            for (ClienteAtributoCCDTO item : zona1) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona2 != null && !zona2.isEmpty()) {
            for (ClienteAtributoCCDTO item : zona2) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zona3 != null && !zona3.isEmpty()) {
            for (ClienteAtributoCCDTO item : zona3) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        if (!result && zonaDefault != null && !zonaDefault.isEmpty()) {
            for (ClienteAtributoCCDTO item : zonaDefault) {
                if (item.getAtributo() != null && item.getAtributo().getId().equals(ele.getId())) {
                    result = true;
                    break;
                }
            }
        }

        return result;
    }

    public String redireccionEditarClientePadre() {
        String view = null;
        if (padre != null && padre.getId() != null && padre.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + padre.getId();
        }
        return view;
    }

    public String volver() {
        String outcome = null;
        if (padre != null && padre.getId() != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + padre.getId();
        } else {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + dto.getId();
        }
        return outcome;
    }

    private void cargarCatCliente() throws BusinessException, RuleException {
        catCliente = new ArrayList<>();

        List<CATClienteDTO> listCatCliente = catClienteBusiness.findAll(null);

        if (listCatCliente != null && !listCatCliente.isEmpty()) {

            CATClienteDTO catClienteDefecto = null;

            /*
             * Cargo la lista para el combo y busco la categoría por defecto
             */
            for (CATClienteDTO catClienteLoop : listCatCliente) {
                catCliente.add(new SelectItem(catClienteLoop.getId(), catClienteLoop.getName()));

                if (catClienteLoop.getOrder() != null && catClienteLoop.getOrder() == 1) {
                    catClienteDefecto = catClienteLoop;
                }
            }

            /*
             * Sólo aplico la categoría si no está ya establecida
             */
            if (dto.getCatCliente() == null || dto.getCatCliente().getId() == null) {
                if (listCatCliente.size() == 1) {
                    dto.setCatCliente(listCatCliente.get(0));
                } else if (catClienteDefecto != null) {
                    dto.setCatCliente(catClienteDefecto);
                }
            }
        }
    }

    /**
     * @return the tipoDireccionCCBusiness
     */
    public ITipoDireccionCCBusiness getTipoDireccionCCBusiness() {
        return tipoDireccionCCBusiness;
    }

    /**
     * @param tipoDireccionCCBusiness
     *            the tipoDireccionCCBusiness to set
     */
    public void setTipoDireccionCCBusiness(ITipoDireccionCCBusiness tipoDireccionCCBusiness) {
        this.tipoDireccionCCBusiness = tipoDireccionCCBusiness;
    }

    /**
     * @return the catClienteBusiness
     */
    public ICATClienteBusiness getCatClienteBusiness() {
        return catClienteBusiness;
    }

    /**
     * @param catClienteBusiness
     *            the catClienteBusiness to set
     */
    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    /**
     * @return the formaPagoCOBusiness
     */
    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    /**
     * @param formaPagoCOBusiness
     *            the formaPagoCOBusiness to set
     */
    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    /**
     * @return the catImpositivaBIBusiness
     */
    public ICatImpositivaBIBusiness getCatImpositivaBIBusiness() {
        return catImpositivaBIBusiness;
    }

    /**
     * @param catImpositivaBIBusiness
     *            the catImpositivaBIBusiness to set
     */
    public void setCatImpositivaBIBusiness(ICatImpositivaBIBusiness catImpositivaBIBusiness) {
        this.catImpositivaBIBusiness = catImpositivaBIBusiness;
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
     * @return the grpImpresionBusiness
     */
    public IGRPImpresionBusiness getGrpImpresionBusiness() {
        return grpImpresionBusiness;
    }

    /**
     * @param grpImpresionBusiness
     *            the grpImpresionBusiness to set
     */
    public void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    /**
     * @return the catCliente
     */
    public List<SelectItem> getCatCliente() {
        return catCliente;
    }

    /**
     * @param catCliente
     *            the catCliente to set
     */
    public void setCatCliente(List<SelectItem> catCliente) {
        this.catCliente = catCliente;
    }

    /**
     * @return the formaPago
     */
    public List<SelectItem> getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public void setFormaPago(List<SelectItem> formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the catImpositiva
     */
    public List<SelectItem> getCatImpositiva() {
        return catImpositiva;
    }

    /**
     * @param catImpositiva
     *            the catImpositiva to set
     */
    public void setCatImpositiva(List<SelectItem> catImpositiva) {
        this.catImpositiva = catImpositiva;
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
     * @return the grupoImpresion
     */
    public List<SelectItem> getGrupoImpresion() {
        return grupoImpresion;
    }

    /**
     * @param grupoImpresion
     *            the grupoImpresion to set
     */
    public void setGrupoImpresion(List<SelectItem> grupoImpresion) {
        this.grupoImpresion = grupoImpresion;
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
     * @return the tipoIdentificadorCCBusiness
     */
    public ITipoIdentificadorCCBusiness getTipoIdentificadorCCBusiness() {
        return tipoIdentificadorCCBusiness;
    }

    /**
     * @param tipoIdentificadorCCBusiness
     *            the tipoIdentificadorCCBusiness to set
     */
    public void setTipoIdentificadorCCBusiness(ITipoIdentificadorCCBusiness tipoIdentificadorCCBusiness) {
        this.tipoIdentificadorCCBusiness = tipoIdentificadorCCBusiness;
    }

    /**
     * @return the dto
     */
    public ClienteCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ClienteCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the tipoIdentificador
     */
    public List<SelectItem> getTipoIdentificador() {
        return tipoIdentificador;
    }

    /**
     * @param tipoIdentificador
     *            the tipoIdentificador to set
     */
    public void setTipoIdentificador(List<SelectItem> tipoIdentificador) {
        this.tipoIdentificador = tipoIdentificador;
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
     * @return the tipoImpresionGEBusiness
     */
    public ITipoImpresionGEBusiness getTipoImpresionGEBusiness() {
        return tipoImpresionGEBusiness;
    }

    /**
     * @param tipoImpresionGEBusiness
     *            the tipoImpresionGEBusiness to set
     */
    public void setTipoImpresionGEBusiness(ITipoImpresionGEBusiness tipoImpresionGEBusiness) {
        this.tipoImpresionGEBusiness = tipoImpresionGEBusiness;
    }

    /**
     * @return the agrupacionesMKBusiness
     */
    public IAgrupacionesMKBusiness getAgrupacionesMKBusiness() {
        return agrupacionesMKBusiness;
    }

    /**
     * @param agrupacionesMKBusiness
     *            the agrupacionesMKBusiness to set
     */
    public void setAgrupacionesMKBusiness(IAgrupacionesMKBusiness agrupacionesMKBusiness) {
        this.agrupacionesMKBusiness = agrupacionesMKBusiness;
    }

    /**
     * @return the fieldNameCalsificacion
     */
    public String getFieldNameCalsificacion() {
        return fieldNameCalsificacion;
    }

    /**
     * @param fieldNameCalsificacion
     *            the fieldNameCalsificacion to set
     */
    public void setFieldNameCalsificacion(String fieldNameCalsificacion) {
        this.fieldNameCalsificacion = fieldNameCalsificacion;
    }

    /**
     * @return the tipoImpresion
     */
    public List<SelectItem> getTipoImpresion() {
        return tipoImpresion;
    }

    /**
     * @param tipoImpresion
     *            the tipoImpresion to set
     */
    public void setTipoImpresion(List<SelectItem> tipoImpresion) {
        this.tipoImpresion = tipoImpresion;
    }

    /**
     * @return the agrupaciones
     */
    public List<SelectItem> getAgrupaciones() {
        return agrupaciones;
    }

    /**
     * @param agrupaciones
     *            the agrupaciones to set
     */
    public void setAgrupaciones(List<SelectItem> agrupaciones) {
        this.agrupaciones = agrupaciones;
    }

    /**
     * @return the clienteAtributoCCBusiness
     */
    public IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    /**
     * @param clienteAtributoCCBusiness
     *            the clienteAtributoCCBusiness to set
     */
    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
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
     * @return the padre
     */
    public ClienteCCDTO getPadre() {
        return padre;
    }

    /**
     * @param padre
     *            the padre to set
     */
    public void setPadre(ClienteCCDTO padre) {
        this.padre = padre;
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
     * @return the filteredAtribValue
     */
    public List<AtributosDTO> getFilteredAtribValue() {
        return filteredAtribValue;
    }

    /**
     * @param filteredAtribValue
     *            the filteredAtribValue to set
     */
    public void setFilteredAtribValue(List<AtributosDTO> filteredAtribValue) {
        this.filteredAtribValue = filteredAtribValue;
    }

    /**
     * @return the codCuenta
     */
    public boolean isCodCuenta() {
        return codCuenta;
    }

    /**
     * @param codCuenta
     *            the codCuenta to set
     */
    public void setCodCuenta(boolean codCuenta) {
        this.codCuenta = codCuenta;
    }

    /**
     * @return the atributosHistoricos
     */
    public List<ClienteAtributoCCDTO> getAtributosHistoricos() {
        return atributosHistoricos;
    }

    /**
     * @param atributosHistoricos
     *            the atributosHistoricos to set
     */
    public void setAtributosHistoricos(List<ClienteAtributoCCDTO> atributosHistoricos) {
        this.atributosHistoricos = atributosHistoricos;
    }

    /**
     * @return the messageValidarCodCliente
     */
    public String getMessageValidarCodCliente() {
        return messageValidarCodCliente;
    }

    /**
     * @param messageValidarCodCliente
     *            the messageValidarCodCliente to set
     */
    public void setMessageValidarCodCliente(String messageValidarCodCliente) {
        this.messageValidarCodCliente = messageValidarCodCliente;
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
     * @return the activeTab
     */
    public String getActiveTab() {
        return activeTab;
    }

    /**
     * @param activeTab
     *            the activeTab to set
     */
    public void setActiveTab(String activeTab) {
        this.activeTab = activeTab;
    }

    /**
     * @return the aviso
     */
    public String getAviso() {
        return aviso;
    }

    /**
     * @param aviso
     *            the aviso to set
     */
    public void setAviso(String aviso) {
        this.aviso = aviso;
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
     * @return the fieldNameNDVencimiento
     */
    public String getFieldNameNDVencimiento() {
        return fieldNameNDVencimiento;
    }

    /**
     * @param fieldNameNDVencimiento
     *            the fieldNameNDVencimiento to set
     */
    public void setFieldNameNDVencimiento(String fieldNameNDVencimiento) {
        this.fieldNameNDVencimiento = fieldNameNDVencimiento;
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
     * @return the validarTelefono
     */
    public final boolean isValidarTelefono() {
        return validarTelefono;
    }

    /**
     * @param validarTelefono
     *            the validarTelefono to set
     */
    public final void setValidarTelefono(boolean validarTelefono) {
        this.validarTelefono = validarTelefono;
    }

    public final IBlackListCLBusiness getBlackListCLBusiness() {
        return blackListCLBusiness;
    }

    public final void setBlackListCLBusiness(IBlackListCLBusiness blackListCLBusiness) {
        this.blackListCLBusiness = blackListCLBusiness;
    }

    public final boolean isDisableButtonCodigoCliente() {
        return disableButtonCodigoCliente;
    }

    public final void setDisableButtonCodigoCliente(boolean disableButtonCodigoCliente) {
        this.disableButtonCodigoCliente = disableButtonCodigoCliente;
    }

    public final boolean isCatImpositivaVisible() {
        return catImpositivaVisible;
    }

    public final void setCatImpositivaVisible(boolean catImpositivaVisible) {
        this.catImpositivaVisible = catImpositivaVisible;
    }

    public final boolean isAgrDescVisible() {
        return agrDescVisible;
    }

    public final boolean isImprGrpTipoVisible() {
        return imprGrpTipoVisible;
    }

    public final boolean isSelectcicloVisible() {
        return selectcicloVisible;
    }

    public final boolean isTxtEmailVisible() {
        return txtEmailVisible;
    }

    public final boolean isTxtObsFacturaVisible() {
        return txtObsFacturaVisible;
    }

    public final void setAgrDescVisible(boolean agrDescVisible) {
        this.agrDescVisible = agrDescVisible;
    }

    public final void setImprGrpTipoVisible(boolean imprGrpTipoVisible) {
        this.imprGrpTipoVisible = imprGrpTipoVisible;
    }

    public final void setSelectcicloVisible(boolean selectcicloVisible) {
        this.selectcicloVisible = selectcicloVisible;
    }

    public final void setTxtEmailVisible(boolean txtEmailVisible) {
        this.txtEmailVisible = txtEmailVisible;
    }

    public final void setTxtObsFacturaVisible(boolean txtObsFacturaVisible) {
        this.txtObsFacturaVisible = txtObsFacturaVisible;
    }

    public final boolean isCategoriaClienteVisible() {
        return categoriaClienteVisible;
    }

    public final boolean isCategoriaClienteChangeVisible() {
        return categoriaClienteChangeVisible;
    }

    public final boolean isVencimientoDisable() {
        return vencimientoDisable;
    }

    public final void setCategoriaClienteVisible(boolean categoriaClienteVisible) {
        this.categoriaClienteVisible = categoriaClienteVisible;
    }

    public final void setCategoriaClienteChangeVisible(boolean categoriaClienteChangeVisible) {
        this.categoriaClienteChangeVisible = categoriaClienteChangeVisible;
    }

    public final void setVencimientoDisable(boolean vencimientoDisable) {
        this.vencimientoDisable = vencimientoDisable;
    }

    public boolean isRepeatTxtPasswordWebVisible() {
        return repeatTxtPasswordWebVisible;
    }

    public void setRepeatTxtPasswordWebVisible(boolean repeatTxtPasswordWebVisible) {
        this.repeatTxtPasswordWebVisible = repeatTxtPasswordWebVisible;
    }

    public ISistemasProvisionPRBusiness getSistemasProvisionPRBusiness() {
        return sistemasProvisionPRBusiness;
    }

    public void setSistemasProvisionPRBusiness(ISistemasProvisionPRBusiness sistemasProvisionPRBusiness) {
        this.sistemasProvisionPRBusiness = sistemasProvisionPRBusiness;
    }

    public List<ClienteAtributoCCDTO> getZona0() {
        return zona0;
    }

    public List<ClienteAtributoCCDTO> getZona1() {
        return zona1;
    }

    public List<ClienteAtributoCCDTO> getZona2() {
        return zona2;
    }

    public List<ClienteAtributoCCDTO> getZona3() {
        return zona3;
    }

    public List<ClienteAtributoCCDTO> getZonaDefault() {
        return zonaDefault;
    }

    public void setZona0(List<ClienteAtributoCCDTO> zona0) {
        this.zona0 = zona0;
    }

    public void setZona1(List<ClienteAtributoCCDTO> zona1) {
        this.zona1 = zona1;
    }

    public void setZona2(List<ClienteAtributoCCDTO> zona2) {
        this.zona2 = zona2;
    }

    public void setZona3(List<ClienteAtributoCCDTO> zona3) {
        this.zona3 = zona3;
    }

    public void setZonaDefault(List<ClienteAtributoCCDTO> zonaDefault) {
        this.zonaDefault = zonaDefault;
    }

    public IPaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public List<PaisGEDTO> getNacionalidades() {
        return nacionalidades;
    }

    public void setNacionalidades(List<PaisGEDTO> nacionalidades) {
        this.nacionalidades = nacionalidades;
    }

    public GossanUserDetailsManager getUserDetailsManager() {
        return userDetailsManager;
    }

    public void setUserDetailsManager(GossanUserDetailsManager userDetailsManager) {
        this.userDetailsManager = userDetailsManager;
    }

    public List<DomainDTO> getDominios() {
        return dominios;
    }

    public void setDominios(List<DomainDTO> dominios) {
        this.dominios = dominios;
    }

    public INumSerieBIBusiness getNumSerieBIBusiness() {
        return numSerieBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public List<SelectItem> getSeries() {
        return series;
    }

    public void setSeries(List<SelectItem> series) {
        this.series = series;
    }

    public List<SelectItem> getTipoClienteList() {
        return tipoClienteList;
    }

    public void setTipoClienteList(List<SelectItem> tipoClienteList) {
        this.tipoClienteList = tipoClienteList;
    }

}
