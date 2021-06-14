package es.gossan.gosbilling.integracion.calix.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;
import org.codehaus.jackson.type.TypeReference;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.RestUtils.HTTP_METHOD;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.integracion.calix.business.IRESTCalixBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.provision.pr.business.ICalixPRBusiness;
import es.gossan.pr.dto.CalixPRDTO;
import es.gossan.services.dto.calix.cms.CalixObjectEnum;
import es.gossan.services.dto.calix.cms.DataServiceDTO;
import es.gossan.services.dto.calix.cms.GPONONTDTO;
import es.gossan.services.dto.calix.cms.VoIpDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;

public class AltaCalixBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5948972818852228363L;
    private static final Logger logger = Logger.getLogger(AltaCalixBean.class);

    private List<CodDescDTO> ontprofiles;
    private List<CodDescDTO> tagAction;
    private List<CodDescDTO> bwprofile;
    private List<CodDescDTO> sipServices;
    private List<CodDescDTO> sipProfiles;
    private List<CodDescDTO> sipGWProfiles;
    private List<CodDescDTO> dialPlan;
    private List<CodDescDTO> tr069Profiles;
    private List<CodDescDTO> mcastprofile;

    private List<CodDescDTO> modo; // Router Bridge

    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IRESTCalixBusiness restCalixBusiness;
    private ICalixPRBusiness calixPRBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;

    private GPONONTDTO dto;
    private DataServiceDTO data;
    private ClienteCCDTO cliente;
    private Boolean tr069;
    private String idCalix = null;
    private List<DataServiceDTO> data2Del = null;
    private String callService = "";
    private String codAbonado;
    private String serialNum;

    // modo vista ont
    private Integer selectedOnt;
    private List<GPONONTDTO> onts;

    private boolean modoEdicion;

    @Override
    public void init() {
        dto = null;
        modoEdicion = false;
        try {
            String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            codAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
            serialNum = JSFUtils.instance.getParameter(AttributeEnum.SN.name().toLowerCase());

            if (!StringUtils.isBlank(codCliente)) {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(codCliente)));
                if (cliente != null) {

                    Long codLocalidad = null;
                    if (cliente.getDirecciones() != null) {
                        for (DireccionClienteCCDTO dir : cliente.getDirecciones()) {
                            if (dir.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.INSTALACION.getValor()) {
                                codLocalidad = dir.getDireccion().getLocalidad().getId();
                            }
                        }
                    }
                    List<CalixPRDTO> calist = calixPRBusiness.findByLocalidad(codLocalidad);
                    if (calist != null && !calist.isEmpty()) {
                        idCalix = String.valueOf(calist.get(0).getId());
                    }

                    onts = null;
                    if (!StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.TIPO.name().toLowerCase()))) {
                        onts = restCalixBusiness.obtenerONT(idCalix, codCliente);
                        if (onts == null || onts.isEmpty())
                            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY));
                        serialNum = onts.get(0).getSerial();
                    }

                    if (!StringUtils.isBlank(serialNum)) {
                        recuperarONT();
                        if (StringUtils.isBlank(codAbonado)) {
                            if (Boolean.TRUE.equals(dto.getLineaUnoActive())) {
                                List<AbonadosCCDTO> abonados = abonadosCCBusiness.obtenerAbonadosCombo(
                                        new AbonadosCCDTO().setClienteObject(cliente).setTxtTerminalObject(dto.getLineaUno().getPhone()));
                                if (abonados != null && !abonados.isEmpty())
                                    codAbonado = String.valueOf(abonados.get(0));
                            }

                            if (Boolean.TRUE.equals(dto.getLineaDosActive())) {
                                List<AbonadosCCDTO> abonados = abonadosCCBusiness.obtenerAbonadosCombo(
                                        new AbonadosCCDTO().setClienteObject(cliente).setTxtTerminalObject(dto.getLineaDos().getPhone()));
                                if (abonados != null && !abonados.isEmpty())
                                    codAbonado = String.valueOf(abonados.get(0));
                            }
                        }

                    }

                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ALMANSA_REST_SERVICE_TELEFONIA);
                    if (param != null)
                        callService = param.getValor();

                    if (dto == null) {
                        dto = new GPONONTDTO();
                        dto.setDataServiceActive(Boolean.TRUE);
                        dto.setLineaUnoActive(Boolean.FALSE);
                        dto.setLineaDosActive(Boolean.FALSE);
                        dto.setVideoService(Boolean.FALSE);
                        dto.setDescription(cliente.getName());
                        dto.setSubscrId(codCliente);
                        dto.setSerial(JSFUtils.instance.getParameter(AttributeEnum.SN.name().toLowerCase()));
                        dto.setDataServiceDTO(new DataServiceDTO());
                        dto.getDataServiceDTO().setPort(1);
                        dto.getDataServiceDTO().setTagAction(4);
                        dto.getDataServiceDTO().setSlot(8);
                        dto.setLineaUno(new VoIpDTO());
                        dto.setLineaDos(new VoIpDTO());
                        dto.getLineaDos().setPort(2);
                        dto.setProfileName(CalixObjectEnum.OntProf.name());
                    }

                    ontprofiles = restCalixBusiness.recuperarOntProf(idCalix);
                    tagAction = restCalixBusiness.recuperarSvcTagAction(idCalix);
                    bwprofile = restCalixBusiness.recuperarBwProf(idCalix);
                    sipGWProfiles = restCalixBusiness.recuperarSipGWProfile(idCalix);
                    tr069Profiles = restCalixBusiness.recuperarOntRgMgmtProf(idCalix);
                    mcastprofile = restCalixBusiness.recuperarMCastProf(idCalix);

                    // sipServices= restCalixBusiness.recuperar
                    sipProfiles = restCalixBusiness.recuperarSipProfile(idCalix);
                    dialPlan = restCalixBusiness.recuperarDialPlan(idCalix);
                }
            }
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        } catch (RuleException e) {
            dto = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    private void recuperarONT() throws BusinessException {
        dto = restCalixBusiness.obtenerONTSerialNumber(idCalix, serialNum);
        if (dto != null) {
            dto.setProfileName(CalixObjectEnum.OntProf.name());
            modoEdicion = true;
            if (dto.getDataServiceDTO() == null) {
                dto.setDataServiceDTO(new DataServiceDTO());
            }

            if (dto.getLineaUno() == null) {
                dto.setLineaUno(new VoIpDTO());
            } else {
                if (Boolean.TRUE.equals(dto.getLineaUnoActive()))
                    dto.getLineaUno().setPhone(StringUtils.substring(dto.getLineaUno().getUri(), 2));
            }
            if (dto.getLineaDos() == null) {
                dto.setLineaDos(new VoIpDTO());
            } else {
                if (Boolean.TRUE.equals(dto.getLineaDosActive()))
                    dto.getLineaDos().setPhone(StringUtils.substring(dto.getLineaDos().getUri(), 2));
            }
            tr069 = !StringUtils.isBlank(dto.getTr069Profile());
        }
    }

    public String createDevice() {
        String outcome = null;
        try {
            if (valido()) {

                for (CodDescDTO item : bwprofile) {
                    if (item.getId().equals(String.valueOf(dto.getDataServiceDTO().getBwProfile()))) {
                        dto.getDataServiceDTO().setBwProfileName(item.getDesc());
                    }
                }

                if (Boolean.TRUE.equals(dto.getLineaUnoActive())) {
                    dto.getLineaUno().setUser("AB" + dto.getLineaUno().getPhone());

                    if (!StringUtils.isBlank(callService)) {
                        try {
                            StringBuilder sbuild = new StringBuilder("[{\"telefono\":\"");
                            sbuild.append(dto.getLineaUno().getPhone()).append("\",\"webpassword\":\"").append(cliente.getTxtPasswordWeb())
                                    .append("\",\"cod_abonado\":\"").append(codAbonado).append("\"}]");
                            String response = RestUtils.instance.doRequest(HTTP_METHOD.POST, this.callService + "/" + String.valueOf(cliente.getId()),
                                    null, sbuild.toString());
                            if (!StringUtils.containsIgnoreCase(response, "ok")) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, response));
                                throw new BusinessException(UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode()), response);
                            }
                            response = RestUtils.instance.doRequest(HTTP_METHOD.GET, this.callService + "/" + String.valueOf(cliente.getId()), null,
                                    null);
                            Map<String, String> map = new ObjectMapper().readValue(response, new TypeReference<Map<String, String>>() {
                            });
                            dto.getLineaUno().setPasswd(map.get("password"));
                            dto.getLineaUno().setUri("AB" + dto.getLineaUno().getPhone());
                        } catch (Exception ex) {
                            throw new BusinessException(UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode()), ex);
                        }
                    } else {
                        dto.getLineaUno().setPasswd(String.valueOf(cliente.getId()));
                        dto.getLineaUno().setUri("AB" + dto.getLineaUno().getPhone());
                    }
                }

                if (Boolean.TRUE.equals(dto.getLineaDosActive())) {
                    dto.getLineaUno().setUser("AB" + dto.getLineaUno().getPhone());

                    if (!StringUtils.isBlank(callService)) {
                        try {
                            StringBuilder sbuild = new StringBuilder("[{\"telefono\":\"");
                            sbuild.append(dto.getLineaDos().getPhone()).append("\",\"webpassword\":\"").append(cliente.getTxtPasswordWeb())
                                    .append("\",\"cod_abonado\":\"").append(codAbonado).append("\"}]");
                            String response = RestUtils.instance.doRequest(HTTP_METHOD.POST, this.callService + "/" + String.valueOf(cliente.getId()),
                                    null, sbuild.toString());
                            if (!StringUtils.containsIgnoreCase(response, "ok")) {
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, response));
                                throw new BusinessException(UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode()), response);
                            }
                            response = RestUtils.instance.doRequest(HTTP_METHOD.GET, this.callService + "/" + String.valueOf(cliente.getId()), null,
                                    null);
                            Map<String, String> map = new ObjectMapper().readValue(response, new TypeReference<Map<String, String>>() {
                            });
                            dto.getLineaDos().setPasswd(map.get("password"));
                            dto.getLineaDos().setUri("AB" + dto.getLineaDos().getPhone());
                        } catch (Exception ex) {
                            throw new BusinessException(UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode()), ex);
                        }
                    } else {
                        dto.getLineaDos().setPasswd(String.valueOf(cliente.getId()));
                        dto.getLineaDos().setUri("AB" + dto.getLineaDos().getPhone());
                    }
                }

                ErrorDTO err = null;
                if (!modoEdicion) {
                    err = restCalixBusiness.altaGPON(idCalix, dto);
                } else {
                    err = restCalixBusiness.actualizarGPON(idCalix, dto);
                }

                if (Boolean.TRUE.equals(err.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
                } else {
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + cliente.getId();
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }

        return outcome;
    }

    private boolean valido() {
        boolean valido = true;
        if (StringUtils.isBlank(dto.getSerial())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_CALIX_VALID_SN)));
            // El campo numero de serie es obligatorio.
        }

        if (Boolean.TRUE.equals(dto.getLineaUnoActive())) {
            if (StringUtils.isBlank(dto.getLineaUno().getPhone())) {
                valido = false;
                // Linea 1: El numero de telefono es obligatorio
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_CALIX_VALID_L1_TELEF)));
            }
        }

        if (Boolean.TRUE.equals(dto.getLineaDosActive())) {
            if (StringUtils.isBlank(dto.getLineaDos().getPhone())) {
                // Linea 1: El numero de telefono es obligatorio
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_CALIX_VALID_L2_TELEF)));
            }
        }

        return valido;
    }

    public String deleteDevicePortabilidad() {
        return deleteDevice(true);
    }

    public String deleteDeviceSINPortabilidad() {
        return deleteDevice(false);
    }

    public String deleteDevice(boolean portabilidad) {
        String outcome = null;
        if (dto.getId() != null) {
            try {
                ErrorDTO err = restCalixBusiness.eliminarGPON(idCalix, String.valueOf(dto.getId()));
                if (Boolean.TRUE.equals(err.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
                } else {
                    if (dto.getLineaUnoActive() || dto.getLineaDosActive()) {
                        try {
                            /*
                             * curl http:// 192.168.10.21/gossan/13339 -X DELETE --header "Content-Type: application/json;charset=UTF-8" BODY REQUEST:
                             * [{"telefono":"967666666","portabilidad_inversa":"0"},{"telefono":"967222222","portabilidad_inversa":"0"}]
                             */
                            StringBuilder sbuild = new StringBuilder("[");
                            int contador = 0;
                            if (dto.getLineaUnoActive()) {
                                contador++;
                                sbuild.append("{").append("\"telefono\":\"").append(dto.getLineaUno().getPhone())
                                        .append("\",\"portabilidad_inversa\":\"").append(portabilidad ? "1" : "0").append("\"}");
                            }
                            if (dto.getLineaDosActive()) {
                                if (contador > 0)
                                    sbuild.append(",");
                                sbuild.append("{").append("\"telefono\":\"").append(dto.getLineaDos().getPhone())
                                        .append("\",\"portabilidad_inversa\":\"").append(portabilidad ? "1" : "0").append("\"}");
                                contador++;
                            }
                            if (contador > 0) {
                                sbuild.append("]");

                                String response = RestUtils.instance.doRequest(HTTP_METHOD.DELETE,
                                        this.callService + "/" + String.valueOf(cliente.getId()), null, sbuild.toString());
                                if (!StringUtils.containsIgnoreCase(response, "ok")) {
                                    logger.error("Error al dar la baja en el servicio rest",
                                            new BusinessException("Error al dar la baja en el servicio rest", sbuild.toString()));
                                }
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + cliente.getId();
                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
        return outcome;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public String wifiSetting() {
        try {
            restCalixBusiness.infoTR069(serialNum);
        } catch (BusinessException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return "";
    }

    public void handleOnt() {
        try {
            if (selectedOnt != null) {
                for (GPONONTDTO o : onts) {
                    if (o.getId().equals(selectedOnt)) {
                        serialNum = o.getSerial();
                        recuperarONT();
                        if (Boolean.TRUE.equals(dto.getLineaUnoActive())) {
                            List<AbonadosCCDTO> abonados = abonadosCCBusiness.obtenerAbonadosCombo(
                                    new AbonadosCCDTO().setClienteObject(cliente).setTxtTerminalObject(dto.getLineaUno().getPhone()));
                            if (abonados != null && !abonados.isEmpty())
                                codAbonado = String.valueOf(abonados.get(0));
                        }

                        if (Boolean.TRUE.equals(dto.getLineaDosActive())) {
                            List<AbonadosCCDTO> abonados = abonadosCCBusiness.obtenerAbonadosCombo(
                                    new AbonadosCCDTO().setClienteObject(cliente).setTxtTerminalObject(dto.getLineaDos().getPhone()));
                            if (abonados != null && !abonados.isEmpty())
                                codAbonado = String.valueOf(abonados.get(0));
                        }
                        break;
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public void rebootDevice() {
        try {
            ErrorDTO errorDTO = restCalixBusiness.reiniciar(serialNum);
            if (errorDTO != null && !Boolean.TRUE.equals(errorDTO.getError())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
                if (errorDTO != null)
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, errorDTO.sumary()));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public void deleteItem(ActionEvent e) {
        DataServiceDTO data = (DataServiceDTO) e.getComponent().getAttributes().get("ele");
        if (data != null) {
            dto.getDataServiceDTO().getConfiguracionesEspecificas().remove(data);
            if (data.getEthService() != 1) {
                data.setStatus(0);
                if (data2Del == null)
                    data2Del = new ArrayList<>();
                data2Del.add(data);
            }
        }
    }

    public void addItem() {
        data = new DataServiceDTO();
        data.setPort(2);
        data.setSlot(8);
        data.setEthService(1);
    }

    public void saveItem() {
        if (data.getPort() == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, FinalKeyPropertiesEnum.MESSAGE_BUSINESS_CALIX_VALID_PORT));
        } else {
            data.setStatus(1);
            if (dto.getDataServiceDTO().getConfiguracionesEspecificas() == null)
                dto.getDataServiceDTO().setConfiguracionesEspecificas(new ArrayList<>());
            dto.getDataServiceDTO().getConfiguracionesEspecificas().add(data);

            if (bwprofile != null && !bwprofile.isEmpty()) {
                for (CodDescDTO item : bwprofile) {
                    if (item.getId().equals(String.valueOf(data.getBwProfile()))) {
                        data.setBwProfileName(item.getDesc());
                        break;
                    }
                }
            }

            if (data.getBwProfile().intValue() == 5) {
                if (mcastprofile != null && !mcastprofile.isEmpty()) {
                    for (CodDescDTO item : mcastprofile) {
                        if (item.getId().equals(String.valueOf(data.getMcastProf()))) {
                            data.setMcastProfName(item.getDesc());
                            break;
                        }
                    }
                }
            } else {
                data.setMcastProf(null);
                data.setMcastProfName(null);
            }
            data = null;
        }
    }

    public void cancelSaveItem() {
        data = null;
    }

    public List<CodDescDTO> getOntprofiles() {
        return ontprofiles;
    }

    public void setOntprofiles(List<CodDescDTO> ontprofiles) {
        this.ontprofiles = ontprofiles;
    }

    public GPONONTDTO getDto() {
        return dto;
    }

    public void setDto(GPONONTDTO dto) {
        this.dto = dto;
    }

    public List<CodDescDTO> getTagAction() {
        return tagAction;
    }

    public void setTagAction(List<CodDescDTO> tagAction) {
        this.tagAction = tagAction;
    }

    public List<CodDescDTO> getBwprofile() {
        return bwprofile;
    }

    public void setBwprofile(List<CodDescDTO> bwprofile) {
        this.bwprofile = bwprofile;
    }

    public List<CodDescDTO> getSipServices() {
        return sipServices;
    }

    public void setSipServices(List<CodDescDTO> sipServices) {
        this.sipServices = sipServices;
    }

    public List<CodDescDTO> getSipProfiles() {
        return sipProfiles;
    }

    public void setSipProfiles(List<CodDescDTO> sipProfiles) {
        this.sipProfiles = sipProfiles;
    }

    public List<CodDescDTO> getDialPlan() {
        return dialPlan;
    }

    public void setDialPlan(List<CodDescDTO> dialPlan) {
        this.dialPlan = dialPlan;
    }

    public List<CodDescDTO> getModo() {
        return modo;
    }

    public void setModo(List<CodDescDTO> modo) {
        this.modo = modo;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IRESTCalixBusiness getRestCalixBusiness() {
        return restCalixBusiness;
    }

    public void setRestCalixBusiness(IRESTCalixBusiness restCalixBusiness) {
        this.restCalixBusiness = restCalixBusiness;
    }

    public ICalixPRBusiness getCalixPRBusiness() {
        return calixPRBusiness;
    }

    public void setCalixPRBusiness(ICalixPRBusiness calixPRBusiness) {
        this.calixPRBusiness = calixPRBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public DataServiceDTO getData() {
        return data;
    }

    public void setData(DataServiceDTO data) {
        this.data = data;
    }

    public String getCodAbonado() {
        return codAbonado;
    }

    public void setCodAbonado(String codAbonado) {
        this.codAbonado = codAbonado;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public List<CodDescDTO> getSipGWProfiles() {
        return sipGWProfiles;
    }

    public void setSipGWProfiles(List<CodDescDTO> sipGWProfiles) {
        this.sipGWProfiles = sipGWProfiles;
    }

    public Boolean getTr069() {
        return tr069;
    }

    public void setTr069(Boolean tr069) {
        this.tr069 = tr069;
    }

    public List<CodDescDTO> getTr069Profiles() {
        return tr069Profiles;
    }

    public void setTr069Profiles(List<CodDescDTO> tr069Profiles) {
        this.tr069Profiles = tr069Profiles;
    }

    public List<CodDescDTO> getMcastprofile() {
        return mcastprofile;
    }

    public void setMcastprofile(List<CodDescDTO> mcastprofile) {
        this.mcastprofile = mcastprofile;
    }

    public boolean isModoEdicion() {
        return modoEdicion;
    }

    public void setModoEdicion(boolean modoEdicion) {
        this.modoEdicion = modoEdicion;
    }

    public Integer getSelectedOnt() {
        return selectedOnt;
    }

    public void setSelectedOnt(Integer selectedOnt) {
        this.selectedOnt = selectedOnt;
    }

    public List<GPONONTDTO> getOnts() {
        return onts;
    }

    public void setOnts(List<GPONONTDTO> onts) {
        this.onts = onts;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

}
