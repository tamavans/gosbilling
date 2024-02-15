package es.gossan.gosbilling.integration.alea.felix.bean;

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
import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.DialContextDTO;
import es.gossan.alea.felix.rest.dto.GPONDTO;
import es.gossan.alea.felix.rest.dto.IPTVDataDTO;
import es.gossan.alea.felix.rest.dto.IPTVResidentialGateway;
import es.gossan.alea.felix.rest.dto.IPTVTemplateDTO;
import es.gossan.alea.felix.rest.dto.LineDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupUPDTO;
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
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoArticuloCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class EditarPPGFelixBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5504202032633462066L;

    private static final Logger logger = Logger.getLogger(EditarPPGFelixBean.class);

    // business
    private IAleaBusiness aleaBusiness;
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    // gui attrs data

    // Voip
    private Map<String, ProductPackageTemplateDTO> mapLineas = null;
    private List<SelectItem> mailBoxLang = null;
    private List<SelectItem> dialcontext = null;
    private Map<String, String> mapDialContext = null;
    private List<SelectItem> bouquets = null;
    private LineDTO voip = null;

    // device type
    private List<SelectItem> listTipoDispositivos = null;

    // templates
    private List<ProductPackageTemplateDTO> templates = null; // uso interno cachear
    private List<SelectItem> deviceTemplates;
    private List<SelectItem> tvTemplates;
    private List<SelectItem> iptvTemplates;
    // listado de servicios de VOIP, puden existir más de un servicio por tipo de linea, 1,2,3 voip_1 ; 1,2,3 voip_pbx ; ..
    private List<String> servicesVoIp;

    // Device config
    private String serial;
    private String wifipass;
    private int tipoDispositivo = DevicesTypes.ONT.ordinal();
    private Integer selectDeviceTemplate;
    private Integer selectTVTemplate;
    private Integer selectIPTVTemplate;
    private String selectServiceVoIp = null;
    private CustomerDTO customer = null; // cliente que estamos editando
    private ProductPackageGroupDTO dto = null; // pppg a crear o editar.

    // Propriedades especificas del cliente
    // se añade para globe
    private Boolean ontExt = null;

    // gui attrs functions

    // modo pantalla
    private boolean alta = false;

    // flags popups
    private boolean mostrarFormularioVoIp = false;
    private String connectionInfo = null;

    @Override
    public void init() {

        // process request
        String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        String codAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        String pack = JSFUtils.instance.getParameter(AttributeEnum.COD_PAQUETE.name().toLowerCase());

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONT_EXT);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                ontExt = "1".equals(param.getValor());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            ontExt = null;
        }

        if (!StringUtils.isBlank(codCliente)) {
            try {
                aleaBusiness.configure(new ClienteCCDTO(Long.parseLong(codCliente)));
                connectionInfo = aleaBusiness.connectionID();

                // 1 find customers
                customer = aleaBusiness.obtenerCliente(codCliente);

                if (customer != null) {
                    // recuperamos la agrupacion de paquetes
                    recuperarPaquete(codCliente, codAbonado, pack);

                    // inicializamos los combos
                    listTipoDispositivos = new ArrayList<SelectItem>();
                    for (DevicesTypes td : FelixUtilsEnum.DevicesTypes.values()) {
                        listTipoDispositivos.add(new SelectItem(td.ordinal(), td.name()));
                    }
                    initTemplates();
                    initVoIpCombos();

                    if (dto == null) {
                        alta = true;
                        dto = new ProductPackageGroupDTO();
                        dto.setActive(Boolean.TRUE);
                        customer.setTechnical_data(new TechnicalDataDTO());
                        customer.getTechnical_data().setHuawei_gpon(new GPONDTO());
                        customer.getTechnical_data().setResidential_gateway(new ResidentialGateway());
                        customer.getTechnical_data().setVoip(new ArrayList<LineDTO>());
                        customer.getTechnical_data().setIptv(new IPTVDataDTO());
                        customer.getTechnical_data().getIptv().setBouquets(new ArrayList<>());
                    }

                }
            } catch (RuleException re) {
                logger.error(re.getMessage(), re);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
            } catch (BusinessException e) {
                customer = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
                // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_ERROR_OBTENER_SERVICIOS, pack)));
            }

        } else {
            customer = null; // controla el renderizad de la pagina a demás de los datos del cliente.
        }
    }

    private void initVoIpCombos() throws BusinessException {
        dialcontext = new ArrayList<SelectItem>();
        mapDialContext = new HashMap<String, String>();
        List<DialContextDTO> aleaDialContext = aleaBusiness.obtenerDialConext();
        if (aleaDialContext != null && !aleaDialContext.isEmpty()) {
            for (DialContextDTO ele : aleaDialContext) {
                mapDialContext.put(ele.getId(), ele.getName());
                dialcontext.add(new SelectItem(ele.getId(), ele.getName()));
            }
        }
        aleaDialContext = null;
        mailBoxLang = new ArrayList<>();
        for (WrapperDTO<String, String> i : aleaBusiness.obtenerMailBoxLanguage()) {
            mailBoxLang.add(new SelectItem(i.getDto(), i.getValue()));
        }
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
                // inicializar VoIp (es comun lo incializamos 1 vez)
                mapLineas = new HashMap<>();
                servicesVoIp = new ArrayList<>();
                for (ProductPackageTemplateDTO pt : templates) {
                    if (FelixUtilsEnum.TAG_VOIP.equalsIgnoreCase(pt.getTechnology())) {
                        mapLineas.put(genKeyMapLineas(pt.getNumber_of_lines(), pt.getService()), pt);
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

    private void recuperarPaquete(String codCliente, String codAbonado, String ppgID) throws BusinessException {
        if (!StringUtils.isBlank(ppgID)) {
            dto = aleaBusiness.obtenerPaquete(ppgID);
        } else {
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALEA_ONT);
            if (!StringUtils.isBlank(codAbonado) && p != null && !StringUtils.isBlank(p.getValor())) {
                AbonadoArticuloCCDTO filtro = new AbonadoArticuloCCDTO();
                filtro.setAbonado(new AbonadosCCDTO(Long.parseLong(codAbonado)));
                filtro.getAbonado().setCliente(new ClienteCCDTO(Long.parseLong(codCliente)));
                filtro.setArticulosAFiltrar(new ArrayList<>());
                for (String s : StringUtils.split(p.getValor(), ",")) {
                    try {
                        filtro.getArticulosAFiltrar().add(Long.parseLong(s));
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
                List<AbonadoArticuloCCDTO> articulos = null;
                if (!filtro.getArticulosAFiltrar().isEmpty())
                    articulos = abonadoArticuloCCBusiness.obtenerArticulosInstalados(filtro);

                if (articulos != null) {
                    if (articulos.size() == 1) {
                        serial = articulos.get(0).getRefArticulo();
                    }
                    ProductPackageGroupDTO paquete = null;
                    for (AbonadoArticuloCCDTO art : articulos) {
                        for (String ppg : customer.getProduct_package_groups()) {
                            paquete = aleaBusiness.obtenerPaquete(ppg);
                            for (ProductPackageDTO prod : paquete.getProduct_packages()) {
                                if (StringUtils.equalsIgnoreCase(prod.getSerial_number(), art.getRefArticulo())) {
                                    dto = paquete;
                                    break;
                                }
                            }
                            if (dto != null)
                                break;
                        }
                        if (dto != null)
                            break;
                    }
                }
            }

        }

        if (dto != null) {
            customer.setTechnical_data(new TechnicalDataDTO());
            for (ProductPackageDTO p : dto.getProduct_packages()) {
                if (StringUtils.equalsIgnoreCase(p.getTechnology(), FelixUtilsEnum.TAG_HUAWEI_GPON)) {
                    customer.getTechnical_data().setHuawei_gpon(new GPONDTO());

                    if (!StringUtils.isBlank(p.getMac_limit())) {
                        try {
                            Long.parseLong(p.getMac_limit());
                            customer.getTechnical_data().getHuawei_gpon().setMac_limit(p.getMac_limit());
                        } catch (Exception e) {
                            customer.getTechnical_data().getHuawei_gpon().setMac_limit(FelixUtilsEnum.DEFAULT_MAC_LIMIT);
                        }
                    } else {
                        customer.getTechnical_data().getHuawei_gpon().setMac_limit(FelixUtilsEnum.DEFAULT_MAC_LIMIT);
                    }

                    customer.getTechnical_data().getHuawei_gpon().setSerial_number(p.getSerial_number());
                    serial = p.getSerial_number();
                    customer.getTechnical_data().getHuawei_gpon().setWifi_password(p.getWifi_password());
                    wifipass = p.getWifi_password();
                    selectDeviceTemplate = p.getTemplate().getId();
                    tipoDispositivo = FelixUtilsEnum.DevicesTypes.ONT.ordinal();
                } else if (StringUtils.equalsIgnoreCase(p.getTechnology(), FelixUtilsEnum.TAG_VOIP)) {
                    customer.getTechnical_data().setVoip(p.getLines());
                    selectServiceVoIp = p.getTemplate().getService();
                } else if (StringUtils.equalsIgnoreCase(p.getTechnology(), FelixUtilsEnum.TAG_IPTV)) {
                    customer.getTechnical_data().setIptv(p.getIptv());
                    selectIPTVTemplate = p.getTemplate().getId();
                } else if (StringUtils.equalsIgnoreCase(p.getTechnology(), FelixUtilsEnum.TAG_TV)) {
                    selectTVTemplate = p.getTemplate().getId();
                } else if (StringUtils.equalsIgnoreCase(p.getTechnology(), FelixUtilsEnum.TAG_RWG)) {
                    customer.getTechnical_data().setResidential_gateway(new ResidentialGateway());
                    customer.getTechnical_data().getResidential_gateway().setPppoe_password(p.getPppoe_password());
                    customer.getTechnical_data().getResidential_gateway().setPppoe_username(p.getPppoe_username());
                    customer.getTechnical_data().getResidential_gateway().setWifi_password(p.getWifi_password());
                    wifipass = p.getWifi_password();
                    customer.getTechnical_data().getResidential_gateway().setSerial_number(p.getSerial_number());
                    serial = p.getSerial_number();
                    if (ontExt != null)
                        ontExt = Boolean.TRUE.equals(p.getAdditional_info().get(FelixUtilsEnum.AdditionalFields.ONT_EXT));

                    selectDeviceTemplate = p.getTemplate().getId();
                    tipoDispositivo = FelixUtilsEnum.DevicesTypes.RGW.ordinal();
                } else if (StringUtils.equalsIgnoreCase(p.getTechnology(), FelixUtilsEnum.TAG_RWG_IPTV)) {
                    selectIPTVTemplate = p.getTemplate().getId();
                }
            }
            if (customer.getTechnical_data().getVoip() == null) {
                customer.getTechnical_data().setVoip(new ArrayList<>());
            }
            if (customer.getTechnical_data().getIptv() == null) {
                customer.getTechnical_data().setIptv(new IPTVDataDTO());
                customer.getTechnical_data().getIptv().setBouquets(new ArrayList<>());
            }
            if (customer.getProduct_package_group_notes() == null) {
                customer.setProduct_package_group_notes(dto.getNotes());
            }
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

            if (customer.getTechnical_data().getVoip() == null) {
                customer.getTechnical_data().setVoip(new ArrayList<LineDTO>());
            }
            if (!customer.getTechnical_data().getVoip().contains(voip)) {
                customer.getTechnical_data().getVoip().add(voip);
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

    public String guardar() {
        // Validar no hay pp's. Tirar de templates..
        String outcome = null;
        boolean valido = false;

        if (selectDeviceTemplate != null) {
            if (tipoDispositivo == FelixUtilsEnum.DevicesTypes.RGW.ordinal() || selectIPTVTemplate == null
                    || !customer.getTechnical_data().getIptv().getBouquets().isEmpty()) {
                if (customer.getTechnical_data().getVoip() == null || customer.getTechnical_data().getVoip().isEmpty()
                        || (customer.getTechnical_data().getVoip() != null && !customer.getTechnical_data().getVoip().isEmpty()
                                && !StringUtils.isBlank(selectServiceVoIp)
                                && mapLineas.containsKey(genKeyMapLineas(customer.getTechnical_data().getVoip().size(), selectServiceVoIp)))) {
                    valido = true;
                } else {
                    Integer max = null;
                    for (Entry<String, ProductPackageTemplateDTO> ele : mapLineas.entrySet()) {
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
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "Bouquets")));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ALEA_FELIX_VALIDA_HGPON)));
        }

        if (valido) {

            ProductPackageGroupUPDTO ppgu = new ProductPackageGroupUPDTO();
            ppgu.setActive(dto.getActive());
            ppgu.setProduct_package_group_notes(customer.getProduct_package_group_notes());
            ppgu.setTechnical_data(new TechnicalDataDTO());
            ppgu.setProduct_package_templates_ids(new ArrayList<Integer>());
            ppgu.getProduct_package_templates_ids().add(selectDeviceTemplate);

            // device config type
            if (tipoDispositivo == FelixUtilsEnum.DevicesTypes.ONT.ordinal()) {
                ppgu.getTechnical_data().setHuawei_gpon(new GPONDTO());
                ppgu.getTechnical_data().getHuawei_gpon().setSerial_number(serial);
                ppgu.getTechnical_data().getHuawei_gpon().setMac_limit(customer.getTechnical_data().getHuawei_gpon().getMac_limit());
                ppgu.getTechnical_data().getHuawei_gpon().setWifi_password_active(!StringUtils.isBlank(wifipass));
                if (!StringUtils.isBlank(wifipass)) {
                    ppgu.getTechnical_data().getHuawei_gpon().setWifi_password(wifipass);
                }

                if (selectIPTVTemplate != null) {
                    ppgu.getProduct_package_templates_ids().add(selectIPTVTemplate);
                    ppgu.getTechnical_data().setIptv(customer.getTechnical_data().getIptv());
                    ppgu.getTechnical_data().getIptv().setAdditional_info(new HashMap<>());
                }
                if (selectTVTemplate != null) {
                    ppgu.getProduct_package_templates_ids().add(selectTVTemplate);
                    ppgu.getTechnical_data().setTv(new TVDTO());
                    ppgu.getTechnical_data().getTv().setAdditional_info(new HashMap<>());
                }
            } else if (tipoDispositivo == FelixUtilsEnum.DevicesTypes.RGW.ordinal()) {
                ppgu.getTechnical_data().setResidential_gateway(new ResidentialGateway());
                ppgu.getTechnical_data().getResidential_gateway().setSerial_number(serial);
                ppgu.getTechnical_data().getResidential_gateway().setWifi_password_active(!StringUtils.isBlank(wifipass));
                if (!StringUtils.isBlank(wifipass)) {
                    ppgu.getTechnical_data().getResidential_gateway().setWifi_password(wifipass);
                }
                ppgu.getTechnical_data().getResidential_gateway()
                        .setPppoe_active(!StringUtils.isBlank(customer.getTechnical_data().getResidential_gateway().getPppoe_username()));
                ppgu.getTechnical_data().getResidential_gateway()
                        .setPppoe_username(customer.getTechnical_data().getResidential_gateway().getPppoe_username());
                ppgu.getTechnical_data().getResidential_gateway()
                        .setPppoe_password(customer.getTechnical_data().getResidential_gateway().getPppoe_password());

                if (ontExt != null) {
                    ppgu.getTechnical_data().getResidential_gateway().getAdditional_info().put(FelixUtilsEnum.AdditionalFields.ONT_EXT, ontExt);
                }

                if (selectIPTVTemplate != null) {
                    ppgu.getProduct_package_templates_ids().add(selectIPTVTemplate);
                    ppgu.getTechnical_data().setIptv_residential_gateway(new IPTVResidentialGateway());
                    ppgu.getTechnical_data().getIptv_residential_gateway().setAdditional_info(new HashMap<>());
                    ppgu.getTechnical_data().getIptv_residential_gateway().setTemplate(selectIPTVTemplate);
                }
            }

            if (customer.getTechnical_data().getVoip() != null && !customer.getTechnical_data().getVoip().isEmpty()) {
                ppgu.getProduct_package_templates_ids()
                        .add(mapLineas.get(genKeyMapLineas(customer.getTechnical_data().getVoip().size(), selectServiceVoIp)).getId());
                ppgu.getTechnical_data().setVoip(customer.getTechnical_data().getVoip());
            }
            try {
                if (!alta) {
                    aleaBusiness.actualizarProductPackages(dto, ppgu);
                } else {
                    aleaBusiness.addProductPackages(customer.getId(), ppgu);
                }
                outcome = StaticRed.PERFIL_USUARIO_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + customer.getExternal_id();
            } catch (RuleException re) {
                logger.debug(re.getMessage(), re);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
            }
        }

        return outcome;
    }

    public void noIPTV() {
        selectIPTVTemplate = null;
        customer.getTechnical_data().setIptv(new IPTVDataDTO());
        customer.getTechnical_data().getIptv().setBouquets(new ArrayList<>());
    }

    public void noTV() {
        selectTVTemplate = null;
    }

    public String volver() {
        return StaticRed.PERFIL_USUARIO_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + customer.getExternal_id();
    }

    public int getONTDeviceID() {
        return FelixUtilsEnum.DevicesTypes.ONT.ordinal();
    }

    public int getRWGDeviceID() {
        return FelixUtilsEnum.DevicesTypes.RGW.ordinal();
    }

    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    public IAbonadoArticuloCCBusiness getAbonadoArticuloCCBusiness() {
        return abonadoArticuloCCBusiness;
    }

    public void setAbonadoArticuloCCBusiness(IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness) {
        this.abonadoArticuloCCBusiness = abonadoArticuloCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public List<SelectItem> getMailBoxLang() {
        return mailBoxLang;
    }

    public void setMailBoxLang(List<SelectItem> mailBoxLang) {
        this.mailBoxLang = mailBoxLang;
    }

    public List<SelectItem> getDialcontext() {
        return dialcontext;
    }

    public void setDialcontext(List<SelectItem> dialcontext) {
        this.dialcontext = dialcontext;
    }

    public List<SelectItem> getBouquets() {
        return bouquets;
    }

    public void setBouquets(List<SelectItem> bouquets) {
        this.bouquets = bouquets;
    }

    public LineDTO getVoip() {
        return voip;
    }

    public void setVoip(LineDTO voip) {
        this.voip = voip;
    }

    public List<SelectItem> getListTipoDispositivos() {
        return listTipoDispositivos;
    }

    public void setListTipoDispositivos(List<SelectItem> listTipoDispositivos) {
        this.listTipoDispositivos = listTipoDispositivos;
    }

    public List<ProductPackageTemplateDTO> getTemplates() {
        return templates;
    }

    public void setTemplates(List<ProductPackageTemplateDTO> templates) {
        this.templates = templates;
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

    public int getTipoDispositivo() {
        return tipoDispositivo;
    }

    public void setTipoDispositivo(int tipoDispositivo) {
        this.tipoDispositivo = tipoDispositivo;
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

    public CustomerDTO getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerDTO customer) {
        this.customer = customer;
    }

    public ProductPackageGroupDTO getDto() {
        return dto;
    }

    public void setDto(ProductPackageGroupDTO dto) {
        this.dto = dto;
    }

    public boolean isAlta() {
        return alta;
    }

    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    public boolean isMostrarFormularioVoIp() {
        return mostrarFormularioVoIp;
    }

    public void setMostrarFormularioVoIp(boolean mostrarFormularioVoIp) {
        this.mostrarFormularioVoIp = mostrarFormularioVoIp;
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
