package es.gossan.gosbilling.integration.alea.felix.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.alea.felix.rest.FelixUtilsEnum;
import es.gossan.alea.felix.rest.FelixUtilsEnum.DevicesTypes;
import es.gossan.alea.felix.rest.dto.CustomerNewDTO;
import es.gossan.alea.felix.rest.dto.DialContextDTO;
import es.gossan.alea.felix.rest.dto.GPONDTO;
import es.gossan.alea.felix.rest.dto.IPTVDataDTO;
import es.gossan.alea.felix.rest.dto.IPTVResidentialGateway;
import es.gossan.alea.felix.rest.dto.IPTVTemplateDTO;
import es.gossan.alea.felix.rest.dto.LineDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageTemplateDTO;
import es.gossan.alea.felix.rest.dto.ResidentialGateway;
import es.gossan.alea.felix.rest.dto.TVDTO;
import es.gossan.alea.felix.rest.dto.TechnicalDataDTO;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;
import es.gossan.gosbilling.integration.alea.felix.dto.ClienteFelixDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.business.IFelixTemplatePRBusiness;
import es.gossan.gosbilling.provision.pr.dto.FelixTemplatePRDTO;

public class FelixClienteNoRegistradoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1213274528481935022L;
    private static Logger logger = Logger.getLogger(FelixClienteNoRegistradoBean.class);

    private IAleaBusiness aleaBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    // emagina dejará de usar la app.
    @Deprecated
    private IFelixTemplatePRBusiness felixTemplatePRBusiness;

    private Map<String, ProductPackageTemplateDTO> maplineas = null;
    private List<ProductPackageTemplateDTO> templates = null; // cache tempalte
    private List<SelectItem> listTipoDispositivos = null;
    private List<SelectItem> dialcontext = null;
    private List<SelectItem> serialNumber = null;
    private List<SelectItem> telefono = null;
    private List<SelectItem> mailBoxLang = null;
    // templates por tecnologia
    private List<SelectItem> deviceTemplates;
    private List<SelectItem> tvTemplates;
    private List<SelectItem> iptvTemplates;

    // listado de servicios de VOIP, puden existir más de un servicio por tipo de linea, 1,2,3 voip_1 ; 1,2,3 voip_pbx ; ..
    private List<String> servicesVoIp;

    private ClienteFelixDTO clienteFelix;
    private String idCliente;
    private String idGossanSearch;
    private String idFelixSearch;
    private String outcome;
    private Map<String, String> mapDialContect;

    // device config commons
    private String serial;
    private String wifipass;
    private int tipoDispositivo = DevicesTypes.ONT.ordinal();
    private Integer selectDeviceTemplate;
    private Integer selectTVTemplate;
    private Integer selectIPTVTemplate;
    private String selectServiceVoIp = null;

    // campos especificos red ajena
    private Boolean ontExt = null;

    private CustomerNewDTO customer = null;
    private boolean mostrarAsociar = false;
    private boolean mostrarFormularioVoIp = false;
    private LineDTO voip = null;
    private boolean generarSerial = false;
    private boolean iptvEnable = false;
    private List<SelectItem> bouquets = null;
    private boolean activoAliasFelix = false;
    private String connectionInfo = null;

    @Override
    public void init() {
        idCliente = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(idCliente)) {
            try {
                idCliente = idCliente.trim();
                Long.parseLong(idCliente);
                clienteFelix = new ClienteFelixDTO();

                try {
                    aleaBusiness.configure(new ClienteCCDTO(Long.parseLong(idCliente)));
                    connectionInfo = aleaBusiness.connectionID();
                } catch (RuleException | BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                }

                try {
                    ParamGSDTO param = null;
                    // inicializamos paraemtros
                    if (GosPermisosEnum.tienePermiso(GosPermisosEnum.ASISTENTE_CALL_CENTER)) {
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_ALIAS);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            activoAliasFelix = true;
                        }
                    }

                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONT_EXT);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        ontExt = "1".equals(param.getValor());
                    }

                    // combos
                    listTipoDispositivos = new ArrayList<SelectItem>();
                    for (DevicesTypes td : FelixUtilsEnum.DevicesTypes.values()) {
                        listTipoDispositivos.add(new SelectItem(td.ordinal(), td.name()));
                    }
                    initTemplates();

                    dialcontext = new ArrayList<SelectItem>();
                    mapDialContect = new java.util.HashMap<String, String>();
                    List<DialContextDTO> items = aleaBusiness.obtenerDialConext();
                    if (items != null && !items.isEmpty()) {
                        for (DialContextDTO ele : items) {
                            dialcontext.add(new SelectItem(ele.getId(), ele.getName()));
                            mapDialContect.put(ele.getId(), ele.getName());
                        }
                    }
                    items = null;

                    mailBoxLang = new ArrayList<>();
                    for (WrapperDTO<String, String> i : aleaBusiness.obtenerMailBoxLanguage()) {
                        mailBoxLang.add(new SelectItem(i.getDto(), i.getValue()));
                    }

                    // datos del cliente
                    ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(idCliente)));
                    customer = new CustomerNewDTO();

                    customer.setName(cliente.getTxtNombre());
                    customer.setSurname((StringUtils.isBlank(cliente.getTxtApellido()) ? "" : cliente.getTxtApellido() + " ")
                            + (StringUtils.isBlank(cliente.getTxtLastApellido()) ? "" : cliente.getTxtLastApellido()));

                    if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
                        for (DireccionClienteCCDTO dir : cliente.getDirecciones()) {
                            if (dir.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.INSTALACION.getValor()) {
                                customer.setAddress(
                                        new DireccionCCConverter().getAsString(FacesContext.getCurrentInstance(), null, dir.getDireccion()));
                            }
                        }
                    }
                    customer.setContact_phone(StringUtils.isBlank(cliente.getTxtNumtelf1())
                            ? StringUtils.isBlank(cliente.getTxtNumtelf2()) ? "" : cliente.getTxtNumtelf2()
                            : cliente.getTxtNumtelf1());
                    customer.setCustomer_notes(cliente.getTxtObservaciones());
                    customer.setProduct_package_templates_ids(new ArrayList<Integer>());
                    customer.setTechnical_data(new TechnicalDataDTO());
                    customer.getTechnical_data().setHuawei_gpon(new GPONDTO());
                    customer.getTechnical_data().setResidential_gateway(new ResidentialGateway());
                    customer.getTechnical_data().setVoip(new ArrayList<LineDTO>());
                    customer.getTechnical_data().setIptv(new IPTVDataDTO());
                    customer.getTechnical_data().getIptv().setBouquets(new ArrayList<>());
                    customer.getTechnical_data().setIptv_residential_gateway(new IPTVResidentialGateway());
                    // customer.getTechnical_data().getIptv_residential_gateway().setTemplate(new FelixClienteNoRegistradoBean());
                    customer.getTechnical_data().setTv(new TVDTO());

                    inicializarNumerosSerie();
                    inicializarTelefonos();

                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
                }
            } catch (Exception ex) {
                // error parseo id...
                logger.error(ex.getMessage(), ex);
                idCliente = null;
            }
        } else {
            idCliente = null;
        }
    }

    private void inicializarTelefonos() throws BusinessException {
        telefono = new ArrayList<SelectItem>();
        AbonadosCCDTO f = new AbonadosCCDTO();
        f.setCliente(new ClienteCCDTO(Long.parseLong(idCliente)));
        List<AbonadosCCDTO> phones = abonadosCCBusiness.obtenerAbonadosPlantarifario(f);
        f = null;
        if (phones != null && !phones.isEmpty()) {
            for (AbonadosCCDTO dto : phones) {
                telefono.add(new SelectItem(dto.getTxtTerminal(), dto.getTxtTerminal()));
            }
        }
        phones = null;
    }

    private void inicializarNumerosSerie() throws BusinessException {
        serialNumber = new ArrayList<SelectItem>();
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONT);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                AbonadoArticuloCCDTO filtro = new AbonadoArticuloCCDTO();
                filtro.setAbonado(new AbonadosCCDTO());
                filtro.getAbonado().setCliente(new ClienteCCDTO(Long.parseLong(StringUtils.trim(idCliente))));

                // filtro.setArticulo(new IVArticulosCCDTO(Long.parseLong(StringUtils.trim(param.getValor())), ""));
                filtro.setArticulosAFiltrar(new ArrayList<>());
                for (String s : StringUtils.split(param.getValor(), ",")) {
                    try {
                        filtro.getArticulosAFiltrar().add(Long.parseLong(s));
                    } catch (Exception ex) {
                    }
                }
                List<AbonadoArticuloCCDTO> articulos = null;
                if (!filtro.getArticulosAFiltrar().isEmpty())
                    articulos = abonadoArticuloCCBusiness.obtenerArticulosInstalados(filtro);
                filtro = null;
                if (articulos != null) {
                    for (AbonadoArticuloCCDTO ele : articulos) {
                        serialNumber.add(new SelectItem(ele.getRefArticulo(), ele.getRefArticulo()));
                    }

                    if (articulos.size() == 1) {
                        serial = articulos.get(0).getRefArticulo();
                        customer.getTechnical_data().getHuawei_gpon().setSerial_number(articulos.get(0).getRefArticulo());
                    }
                }
            } catch (NumberFormatException nfe) {
                logger.error(nfe.getMessage(), nfe);
            }
        }
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_FELIX_GEN_SERIAL);
        generarSerial = (param != null && !StringUtils.isBlank(param.getValor()));
        param = null;
    }

    private void initTemplates() {

        if (templates == null) {
            try {
                templates = aleaBusiness.obtenerProductPackageTemplate();
            } catch (Exception ex) {
                templates = null;
                logger.error(ex.getMessage(), ex);
            }
            if (templates != null) {

                // @DEPRECATED Exclusivo Granollers - cuando dejen de utilizarlo lo quitamos. Filtra las templates y cambia los nombres de los
                // paquetes.
                if (activoAliasFelix) {
                    try {
                        Map<Long, FelixTemplatePRDTO> map = UtilsEnum.instance.list2Map(felixTemplatePRBusiness.findAll(null));
                        List<ProductPackageTemplateDTO> aux = new ArrayList<>();

                        if (!map.isEmpty() && !templates.isEmpty()) {
                            FelixTemplatePRDTO tdto = null;
                            for (ProductPackageTemplateDTO p : templates) {
                                tdto = map.get(p.getId().longValue());
                                if (tdto != null) {
                                    p.setLabel(tdto.getGossanName());
                                    aux.add(p);
                                }
                            }
                            templates = aux;
                        }
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
                // Fin exclusivo granollers @DEPRECATED

                // inicializar VoIp (es comun lo incializamos 1 vez)
                maplineas = new HashMap<>();
                servicesVoIp = new ArrayList<>();
                for (ProductPackageTemplateDTO pt : templates) {
                    if (FelixUtilsEnum.TAG_VOIP.equalsIgnoreCase(pt.getTechnology())) {
                        maplineas.put(genKeyMapLineas(pt.getNumber_of_lines(), pt.getService()), pt);
                        if (!servicesVoIp.contains(pt.getService())) {
                            servicesVoIp.add(pt.getService());
                            if (StringUtils.isBlank(selectServiceVoIp))
                                selectServiceVoIp = pt.getService();
                        }
                    }
                }

                loadTemplate4Device();
            }
        }
    }

    private String genKeyMapLineas(int nlinea, String service) {
        return new StringBuilder().append(nlinea).append("#").append(service).toString();
    }

    private void loadTemplate4Device() {
        deviceTemplates = null;
        bouquets = null;
        iptvTemplates = null;
        tvTemplates = null;

        if (templates != null && !templates.isEmpty()) {
            for (ProductPackageTemplateDTO pt : templates) {

                if (tipoDispositivo == FelixUtilsEnum.DevicesTypes.ONT.ordinal()) {
                    if (FelixUtilsEnum.TAG_HUAWEI_GPON.equalsIgnoreCase(pt.getTechnology())) {
                        if (deviceTemplates == null)
                            deviceTemplates = new ArrayList<>();
                        deviceTemplates.add(new SelectItem(pt.getId(), pt.getLabel()));
                    } else if (FelixUtilsEnum.TAG_IPTV.equalsIgnoreCase(pt.getTechnology())) {
                        if (iptvTemplates == null)
                            iptvTemplates = new ArrayList<>();
                        iptvTemplates.add(new SelectItem(pt.getId(), pt.getLabel()));
                        for (IPTVTemplateDTO iptv : pt.getBouquets()) {
                            if (bouquets == null)
                                bouquets = new ArrayList<>();
                            bouquets.add(new SelectItem(iptv.getName(), iptv.getLabel()));
                        }
                    } else if (FelixUtilsEnum.TAG_TV.equalsIgnoreCase(pt.getTechnology())) {
                        if (tvTemplates == null)
                            tvTemplates = new ArrayList<>();
                        tvTemplates.add(new SelectItem(pt.getId(), pt.getLabel()));
                    }

                } else {
                    if (FelixUtilsEnum.TAG_RWG.equalsIgnoreCase(pt.getTechnology())) {
                        if (deviceTemplates == null)
                            deviceTemplates = new ArrayList<>();
                        deviceTemplates.add(new SelectItem(pt.getId(), pt.getLabel()));
                    } else if (FelixUtilsEnum.TAG_RWG_IPTV.equalsIgnoreCase(pt.getTechnology())) {
                        if (iptvTemplates == null)
                            iptvTemplates = new ArrayList<>();
                        iptvTemplates.add(new SelectItem(pt.getId(), pt.getLabel()));
                        if (pt.getBouquets() != null)
                            for (IPTVTemplateDTO iptv : pt.getBouquets()) {
                                if (bouquets == null)
                                    bouquets = new ArrayList<>();
                                bouquets.add(new SelectItem(iptv.getName(), iptv.getLabel()));
                            }
                    }
                }
            }
        }
    }

    public void refreshDeviceConfig() {
        loadTemplate4Device();
    }

    public void buscarEnFelix(ActionEvent evt) {
        clienteFelix.setCliente(null);

        try {
            if (!StringUtils.isBlank(idFelixSearch)) {
                clienteFelix.setCliente(aleaBusiness.obtenerClienteIDFelix(idFelixSearch));
                // clienteFelix.setCliente(aleaBusiness.obtenerCliente(idFelixSearch));
            }

            if (clienteFelix.getCliente() == null && !StringUtils.isBlank(idGossanSearch)) {
                try {
                    Long.parseLong(idGossanSearch);
                    clienteFelix.setCliente(aleaBusiness.obtenerCliente(idGossanSearch));
                } catch (NumberFormatException ex) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_VAL_IDGOSSAN)));
                }
            }

            if (clienteFelix.getCliente() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_NO_ENCONTRADO)));
            } else {
                mostrarAsociar = true;
                if (clienteFelix.getCliente().getProduct_package_groups() != null
                        && !clienteFelix.getCliente().getProduct_package_groups().isEmpty()) {
                    clienteFelix.setPaquete(new ArrayList<ProductPackageGroupDTO>());
                    ProductPackageGroupDTO pgroup;
                    for (String pgid : clienteFelix.getCliente().getProduct_package_groups()) {
                        pgroup = aleaBusiness.obtenerPaquete(pgid);
                        clienteFelix.getPaquete().add(pgroup);
                        if (pgroup.getProduct_packages() != null && !pgroup.getProduct_packages().isEmpty()) {
                            for (ProductPackageDTO prod : pgroup.getProduct_packages()) {
                                if (prod.getLines() != null && !prod.getLines().isEmpty()) {
                                    for (LineDTO l : prod.getLines()) {
                                        if (mapDialContect.containsKey(l.getDial_context())) {
                                            l.setDial_context(mapDialContect.get(l.getDial_context()));
                                        }
                                    }
                                }
                            }
                        }

                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
        }
    }

    public void asociarCliente(ActionEvent evt) {
        outcome = null;
        if (clienteFelix != null && clienteFelix.getCliente() != null) {
            try {
                if (!aleaBusiness.asociarCliente(clienteFelix.getCliente(), idCliente)) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_NO_REGISTRADO_ASOCIAR)));
                } else {
                    outcome = StaticRed.PERFIL_USUARIO_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                            + "=" + idCliente;
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
            }
        }
    }

    public void cerrarAsociar(ActionEvent evt) {
        mostrarAsociar = false;
    }

    public void crearCliente(ActionEvent evt) {
        outcome = null;
        try {
            boolean valido = false;
            if (selectDeviceTemplate != null) {
                if (customer.getTechnical_data().getVoip() == null || customer.getTechnical_data().getVoip().isEmpty()
                        || (customer.getTechnical_data().getVoip() != null && !customer.getTechnical_data().getVoip().isEmpty()
                                && !StringUtils.isBlank(selectServiceVoIp)
                                && maplineas.containsKey(genKeyMapLineas(customer.getTechnical_data().getVoip().size(), selectServiceVoIp)))) {
                    valido = true;
                } else {
                    Integer max = null;
                    for (Entry<String, ProductPackageTemplateDTO> ele : maplineas.entrySet()) {
                        if (max == null)
                            max = ele.getValue().getNumber_of_lines();
                        else if (ele.getValue().getNumber_of_lines().intValue() > max.intValue()) {
                            max = ele.getValue().getNumber_of_lines();
                        }
                    }
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_VALIDA_VOIP, max != null ? String.valueOf(max.intValue()) : "0")));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_VALIDA_HGPON)));
            }

            if (valido) {
                String serialDevice = serial;
                if (generarSerial && StringUtils.isBlank(serial)) {
                    serialDevice = new DecimalFormat("FFFFFFFFFFF00000").format(Long.parseLong(this.idCliente));
                }

                CustomerNewDTO createDTO = new CustomerNewDTO();
                createDTO.setAddress(customer.getAddress());
                createDTO.setContact_phone(customer.getContact_phone());
                createDTO.setCustomer_notes(customer.getCustomer_notes());
                createDTO.setExternal_id(null);
                createDTO.setName(customer.getName());
                createDTO.setSurname(customer.getSurname());
                createDTO.setProduct_package_group_notes(customer.getProduct_package_group_notes());

                createDTO.setExternal_id(idCliente);
                createDTO.setProduct_package_templates_ids(new ArrayList<Integer>());
                createDTO.getProduct_package_templates_ids().add(selectDeviceTemplate);
                createDTO.setTechnical_data(new TechnicalDataDTO());

                // device config type
                if (tipoDispositivo == FelixUtilsEnum.DevicesTypes.ONT.ordinal()) {
                    createDTO.getTechnical_data().setHuawei_gpon(new GPONDTO());
                    createDTO.getTechnical_data().getHuawei_gpon().setSerial_number(serialDevice);
                    createDTO.getTechnical_data().getHuawei_gpon().setMac_limit(customer.getTechnical_data().getHuawei_gpon().getMac_limit());
                    createDTO.getTechnical_data().getHuawei_gpon().setWifi_password_active(!StringUtils.isBlank(wifipass));
                    if (!StringUtils.isBlank(wifipass)) {
                        createDTO.getTechnical_data().getHuawei_gpon().setWifi_password(wifipass);
                    }

                    if (selectIPTVTemplate != null) {
                        createDTO.getProduct_package_templates_ids().add(selectIPTVTemplate);
                        createDTO.getTechnical_data().setIptv(customer.getTechnical_data().getIptv());
                        createDTO.getTechnical_data().getIptv().setAdditional_info(new HashMap<>());
                        // TODO seleección bouquest
                    }
                    if (selectTVTemplate != null) {
                        createDTO.getProduct_package_templates_ids().add(selectTVTemplate);
                        createDTO.getTechnical_data().setTv(new TVDTO());
                        createDTO.getTechnical_data().getTv().setAdditional_info(new HashMap<>());
                    }
                } else

                if (tipoDispositivo == FelixUtilsEnum.DevicesTypes.RGW.ordinal()) {
                    createDTO.getTechnical_data().setResidential_gateway(new ResidentialGateway());
                    createDTO.getTechnical_data().getResidential_gateway().setSerial_number(serialDevice);
                    createDTO.getTechnical_data().getResidential_gateway().setWifi_password_active(!StringUtils.isBlank(wifipass));
                    if (!StringUtils.isBlank(wifipass)) {
                        createDTO.getTechnical_data().getResidential_gateway().setWifi_password(wifipass);
                    }
                    createDTO.getTechnical_data().getResidential_gateway()
                            .setPppoe_active(!StringUtils.isBlank(customer.getTechnical_data().getResidential_gateway().getPppoe_username()));
                    createDTO.getTechnical_data().getResidential_gateway()
                            .setPppoe_username(customer.getTechnical_data().getResidential_gateway().getPppoe_username());
                    createDTO.getTechnical_data().getResidential_gateway()
                            .setPppoe_password(customer.getTechnical_data().getResidential_gateway().getPppoe_password());
                    if (ontExt != null)
                        createDTO.getTechnical_data().getResidential_gateway().getAdditional_info().put(FelixUtilsEnum.AdditionalFields.ONT_EXT,
                                ontExt);

                    if (selectIPTVTemplate != null) {
                        createDTO.getProduct_package_templates_ids().add(selectIPTVTemplate);
                        createDTO.getTechnical_data().setIptv_residential_gateway(new IPTVResidentialGateway());
                        createDTO.getTechnical_data().getIptv_residential_gateway().setAdditional_info(new HashMap<>());
                        createDTO.getTechnical_data().getIptv_residential_gateway().setTemplate(selectIPTVTemplate);
                    }
                }

                // voip
                if (customer.getTechnical_data().getVoip() != null && !customer.getTechnical_data().getVoip().isEmpty()) {
                    createDTO.getProduct_package_templates_ids()
                            .add(maplineas.get(genKeyMapLineas(customer.getTechnical_data().getVoip().size(), selectServiceVoIp)).getId());
                    createDTO.getTechnical_data().setVoip(customer.getTechnical_data().getVoip());
                }

                // customer.set
                aleaBusiness.crearClienteFelix(createDTO);
                outcome = StaticRed.PERFIL_USUARIO_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + idCliente;
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrirVoIp(ActionEvent evt) {
        mostrarFormularioVoIp = true;
        voip = new LineDTO();
        voip.setAdditional_info(new HashMap<>());
    }

    public void cerrarVoIp(ActionEvent evt) {
        mostrarFormularioVoIp = false;
        voip = null;
    }

    public void guardarVoIp(ActionEvent evt) {
        boolean valido = true;
        if (Boolean.TRUE.equals(voip.getMailbox_active()) && StringUtils.isBlank(voip.getMailbox_password())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_VALIDA_CONTESTADOR)));
        }
        if (valido) {
            mostrarFormularioVoIp = false;
            voip.setHide_caller(Boolean.TRUE.equals(voip.getHide_caller()));
            voip.setMailbox_active(Boolean.TRUE.equals(voip.getMailbox_active()));
            voip.setPbx_extension(Boolean.TRUE.equals(voip.getPbx_extension()));
            if (this.customer.getTechnical_data().getVoip() == null) {
                this.customer.getTechnical_data().setVoip(new ArrayList<LineDTO>());
            }
            if (!this.customer.getTechnical_data().getVoip().contains(voip)) {
                this.customer.getTechnical_data().getVoip().add(voip);
            }
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        }
    }

    public void editarVoIp(ActionEvent evt) {
        voip = (LineDTO) evt.getComponent().getAttributes().get("ele");
        if (voip != null) {
            mostrarFormularioVoIp = true;
        }
    }

    public void prepareDeleteVoIp(ActionEvent evt) {
        voip = (LineDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void eliminarVoIp(ActionEvent evt) {
        if (voip != null) {
            customer.getTechnical_data().getVoip().remove(voip);
        }
    }

    public String action() {
        return outcome;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + idCliente;
    }

    public int getONTDeviceID() {
        return FelixUtilsEnum.DevicesTypes.ONT.ordinal();
    }

    public int getRWGDeviceID() {
        return FelixUtilsEnum.DevicesTypes.RGW.ordinal();
    }

    /**
     * @return the clienteFelix
     */
    public ClienteFelixDTO getClienteFelix() {
        return clienteFelix;
    }

    /**
     * @param clienteFelix
     *            the clienteFelix to set
     */
    public void setClienteFelix(ClienteFelixDTO clienteFelix) {
        this.clienteFelix = clienteFelix;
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
     * @return the dialcontext
     */
    public List<SelectItem> getDialcontext() {
        return dialcontext;
    }

    /**
     * @param dialcontext
     *            the dialcontext to set
     */
    public void setDialcontext(List<SelectItem> dialcontext) {
        this.dialcontext = dialcontext;
    }

    /**
     * @return the idGossanSearch
     */
    public String getIdGossanSearch() {
        return idGossanSearch;
    }

    /**
     * @param idGossanSearch
     *            the idGossanSearch to set
     */
    public void setIdGossanSearch(String idGossanSearch) {
        this.idGossanSearch = idGossanSearch;
    }

    /**
     * @return the idFelixSearch
     */
    public String getIdFelixSearch() {
        return idFelixSearch;
    }

    /**
     * @param idFelixSearch
     *            the idFelixSearch to set
     */
    public void setIdFelixSearch(String idFelixSearch) {
        this.idFelixSearch = idFelixSearch;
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
     * @return the idCliente
     */
    public String getIdCliente() {
        return idCliente;
    }

    /**
     * @param idCliente
     *            the idCliente to set
     */
    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }

    /**
     * @return the mostrarAsociar
     */
    public boolean isMostrarAsociar() {
        return mostrarAsociar;
    }

    /**
     * @param mostrarAsociar
     *            the mostrarAsociar to set
     */
    public void setMostrarAsociar(boolean mostrarAsociar) {
        this.mostrarAsociar = mostrarAsociar;
    }

    /**
     * @return the customer
     */
    public CustomerNewDTO getCustomer() {
        return customer;
    }

    /**
     * @param customer
     *            the customer to set
     */
    public void setCustomer(CustomerNewDTO customer) {
        this.customer = customer;
    }

    /**
     * @return the mostrarFormularioVoIp
     */
    public boolean isMostrarFormularioVoIp() {
        return mostrarFormularioVoIp;
    }

    /**
     * @param mostrarFormularioVoIp
     *            the mostrarFormularioVoIp to set
     */
    public void setMostrarFormularioVoIp(boolean mostrarFormularioVoIp) {
        this.mostrarFormularioVoIp = mostrarFormularioVoIp;
    }

    /**
     * @return the voip
     */
    public LineDTO getVoip() {
        return voip;
    }

    /**
     * @param voip
     *            the voip to set
     */
    public void setVoip(LineDTO voip) {
        this.voip = voip;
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
     * @return the serialNumber
     */
    public final List<SelectItem> getSerialNumber() {
        return serialNumber;
    }

    /**
     * @param serialNumber
     *            the serialNumber to set
     */
    public final void setSerialNumber(List<SelectItem> serialNumber) {
        this.serialNumber = serialNumber;
    }

    /**
     * @return the abonadoArticuloCCBusiness
     */
    public final IAbonadoArticuloCCBusiness getAbonadoArticuloCCBusiness() {
        return abonadoArticuloCCBusiness;
    }

    /**
     * @param abonadoArticuloCCBusiness
     *            the abonadoArticuloCCBusiness to set
     */
    public final void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    /**
     * @return the abonadosCCBusiness
     */
    public final IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    /**
     * @return the telefono
     */
    public final List<SelectItem> getTelefono() {
        return telefono;
    }

    /**
     * @param telefono
     *            the telefono to set
     */
    public final void setTelefono(List<SelectItem> telefono) {
        this.telefono = telefono;
    }

    /**
     * @param abonadosCCBusiness
     *            the abonadosCCBusiness to set
     */
    public final void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public boolean isIptvEnable() {
        return iptvEnable;
    }

    public void setIptvEnable(boolean iptvEnable) {
        this.iptvEnable = iptvEnable;
    }

    public List<SelectItem> getBouquets() {
        return bouquets;
    }

    public void setBouquets(List<SelectItem> bouquets) {
        this.bouquets = bouquets;
    }

    public List<SelectItem> getMailBoxLang() {
        return mailBoxLang;
    }

    public void setMailBoxLang(List<SelectItem> mailBoxLang) {
        this.mailBoxLang = mailBoxLang;
    }

    public IFelixTemplatePRBusiness getFelixTemplatePRBusiness() {
        return felixTemplatePRBusiness;
    }

    public void setFelixTemplatePRBusiness(IFelixTemplatePRBusiness felixTemplatePRBusiness) {
        this.felixTemplatePRBusiness = felixTemplatePRBusiness;
    }

    public boolean isActivoAliasFelix() {
        return activoAliasFelix;
    }

    public void setActivoAliasFelix(boolean activoAliasFelix) {
        this.activoAliasFelix = activoAliasFelix;
    }

    public List<SelectItem> getListTipoDispositivos() {
        return listTipoDispositivos;
    }

    public void setListTipoDispositivos(List<SelectItem> listTipoDispositivos) {
        this.listTipoDispositivos = listTipoDispositivos;
    }

    public int getTipoDispositivo() {
        return tipoDispositivo;
    }

    public void setTipoDispositivo(int tipoDispositivo) {
        this.tipoDispositivo = tipoDispositivo;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getWifipass() {
        return wifipass;
    }

    public void setWifipass(String wifipass) {
        this.wifipass = wifipass;
    }

    public List<SelectItem> getDeviceTemplates() {
        return deviceTemplates;
    }

    public void setDeviceTemplates(List<SelectItem> deviceTemplates) {
        this.deviceTemplates = deviceTemplates;
    }

    public List<SelectItem> getTvTemplates() {
        return tvTemplates;
    }

    public void setTvTemplates(List<SelectItem> tvTemplates) {
        this.tvTemplates = tvTemplates;
    }

    public List<SelectItem> getIptvTemplates() {
        return iptvTemplates;
    }

    public void setIptvTemplates(List<SelectItem> iptvTemplates) {
        this.iptvTemplates = iptvTemplates;
    }

    public Integer getSelectDeviceTemplate() {
        return selectDeviceTemplate;
    }

    public void setSelectDeviceTemplate(Integer selectDeviceTemplate) {
        this.selectDeviceTemplate = selectDeviceTemplate;
    }

    public Integer getSelectTVTemplate() {
        return selectTVTemplate;
    }

    public void setSelectTVTemplate(Integer selectTVTemplate) {
        this.selectTVTemplate = selectTVTemplate;
    }

    public Integer getSelectIPTVTemplate() {
        return selectIPTVTemplate;
    }

    public void setSelectIPTVTemplate(Integer selectIPTVTemplate) {
        this.selectIPTVTemplate = selectIPTVTemplate;
    }

    public List<String> getServicesVoIp() {
        return servicesVoIp;
    }

    public void setServicesVoIp(List<String> servicesVoIp) {
        this.servicesVoIp = servicesVoIp;
    }

    public String getSelectServiceVoIp() {
        return selectServiceVoIp;
    }

    public void setSelectServiceVoIp(String selectServiceVoIp) {
        this.selectServiceVoIp = selectServiceVoIp;
    }

    public Boolean getOntExt() {
        return ontExt;
    }

    public void setOntExt(Boolean ontExt) {
        this.ontExt = ontExt;
    }

    public String getConnectionInfo() {
        return connectionInfo;
    }

    public void setConnectionInfo(String connectionInfo) {
        this.connectionInfo = connectionInfo;
    }

}
