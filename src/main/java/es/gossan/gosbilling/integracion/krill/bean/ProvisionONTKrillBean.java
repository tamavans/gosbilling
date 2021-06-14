package es.gossan.gosbilling.integracion.krill.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.integracion.krill.business.IRESTKrillBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.krillws.AddressProfileDTO;
import es.gossan.services.dto.krillws.CPEDTO;
import es.gossan.services.dto.krillws.CPEModelDTO;
import es.gossan.services.dto.krillws.CPEProfileDTO;
import es.gossan.services.dto.krillws.ContextDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;
import es.gossan.services.dto.krillws.KrillCustomerDTO;
import es.gossan.services.dto.krillws.LineaProfileDTO;
import es.gossan.services.dto.krillws.PBXDTO;
import es.gossan.services.dto.krillws.PotsDTO;
import es.gossan.services.dto.krillws.TVProfileDTO;

public class ProvisionONTKrillBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5077328031874385722L;
    private static Logger logger = Logger.getLogger(ProvisionONTKrillBean.class);

    private IRESTKrillBusiness restKrillBusiness;
    private IDireccionCCBusiness direccionCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private KrillCPEDTO dto;
    private String codCliente;
    private List<CPEModelDTO> models;
    private List<CPEProfileDTO> profiles;
    private List<ContextDTO> contexts;
    private List<PBXDTO> pbxs;
    private List<TVProfileDTO> tvProfiles;
    private List<LineaProfileDTO> lineaProfiles;
    private List<AddressProfileDTO> addressProfiles;

    private List<WrapperDTO<PotsDTO, Boolean>> lineas = null;
    private String pppoeUser = null;
    private String pppoePass = null;
    private boolean pppoeUserBloqueado = false;
    private CPEModelDTO modelSelected;
    private boolean alta;

    public ProvisionONTKrillBean() {
    }

    @Override
    public void init() {
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        dto = null;
        codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        alta = true;
        String tech = JSFUtils.instance.getParameter(AttributeEnum.TECH.name().toLowerCase());

        try {

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_KWS_GEN_USER_PASS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                pppoeUser = param.getValor();
                pppoeUserBloqueado = true;
            }
            param = null;

            if (!StringUtils.isBlank(sid)) {
                dto = restKrillBusiness.readCPE(sid);
            }
            if (dto == null) {
                int numCPEs = 0;
                String customer = JSFUtils.instance.getParameter(AttributeEnum.COD_PROVISION.name().toLowerCase());
                if (StringUtils.isBlank(customer) && !StringUtils.isBlank(codCliente)) {
                    KrillCustomerDTO c = restKrillBusiness.readCustomer(codCliente);
                    customer = String.valueOf(c.getCustomer().getId());
                    if (c.getCpes() != null && !c.getCpes().isEmpty()) {
                        String usrid = null;
                        for (KrillCPEDTO item : c.getCpes()) {
                            usrid = item.getCpe().getPppoe_username();
                            int longidUsr = 0;
                            if (!StringUtils.isBlank(usrid)) {
                                if (StringUtils.equals(usrid, codCliente + pppoeUser) && numCPEs < 3) {
                                    numCPEs = 2;
                                } else {
                                    usrid = StringUtils.substringBetween(usrid, "-", pppoeUser);
                                    if (!StringUtils.isBlank(usrid)) {
                                        longidUsr = Integer.parseInt(usrid);
                                        if (longidUsr >= numCPEs) {
                                            numCPEs = longidUsr + 1;
                                        }
                                    }
                                }
                            }
                        }

                        // numCPEs = c.getCpes().size();
                    }
                }
                if (!StringUtils.isBlank(customer)) {
                    String referencia = JSFUtils.instance.getParameter(AttributeEnum.ELEMENT.name().toLowerCase());
                    if (!StringUtils.isBlank(referencia)) {
                        dto = restKrillBusiness.readCPERef(referencia);
                    }
                    if (dto == null) {
                        dto = new KrillCPEDTO();
                        dto.setCpe(new CPEDTO());
                        if (StringUtils.equalsIgnoreCase("gpon", tech)) {
                            dto.getCpe().setSn(referencia);
                        } else {
                            dto.getCpe().setMac(referencia);
                        }
                        dto.getCpe().setCustomerid(Long.parseLong(customer));
                        dto.getCpe().setCustomer(dto.getCpe().getCustomerid());
                        dto.getCpe().setLine_profile("residential");
                        dto.getCpe().setAddress_profile("public");
                        dto.getCpe().setActive(Boolean.TRUE);
                        dto.getCpe().setAccess(Boolean.TRUE);
                        String codDireccion = JSFUtils.instance.getParameter(AttributeEnum.COD_DIRECCION.name().toLowerCase());
                        DireccionCCDTO dc = null;
                        if (StringUtils.isBlank(codDireccion)) {
                            dc = direccionCCBusiness.obtenerDireccionCliente(
                                    new ClienteCCDTO(Long.parseLong(codCliente)).setTipoDireccionObject(TipoDireccionEnum.INSTALACION.getValor()));
                        } else {
                            dc = direccionCCBusiness.findById(new DireccionCCDTO(Long.parseLong(codDireccion)));
                        }
                        //
                        if (dc != null) {
                            dto.getCpe().setCountry(dc.getLocalidad().getPaisGEDTO().getName());
                            dto.getCpe().setCity(dc.getLocalidad().getName());
                            dto.getCpe().setPostalcode(dc.getCodPostal());
                            dto.getCpe().setAddress(DireccionCCConverter.generarCalle(dc));
                            dto.getCpe().setLongitude(dc.getTxtCoordenadasY());
                            dto.getCpe().setLatitude(dc.getTxtCoordenadasX());
                        }

                        if (pppoeUserBloqueado) {
                            if (numCPEs == 0)
                                pppoeUser = codCliente + pppoeUser;
                            else
                                pppoeUser = new StringBuilder(codCliente).append("-").append(numCPEs).append(pppoeUser).toString();
                            pppoePass = UtilsEnum.instance.generarCadenaAleatoria(10);
                        }
                    } else {
                        alta = false;
                    }
                }
            } else {
                alta = false;
            }

            models = restKrillBusiness.readCPEModels();

            contexts = restKrillBusiness.readContexts();
            pbxs = restKrillBusiness.readPBXs();
            tvProfiles = restKrillBusiness.readTVProfiles();
            lineaProfiles = restKrillBusiness.readLineaProfiles();
            addressProfiles = restKrillBusiness.readAddressProfile();

            if (alta && models != null && !StringUtils.isBlank(tech)) {
                // filtro tec
                List<CPEModelDTO> listModel = new ArrayList<>();
                for (CPEModelDTO cpe : models) {
                    if (StringUtils.equalsIgnoreCase(tech, cpe.getTech()))
                        listModel.add(cpe);
                }
                models = listModel;
            }

            if (tvProfiles != null) {
                for (TVProfileDTO i : tvProfiles) {
                    if (StringUtils.isBlank(i.getString())) {
                        i.setString("");
                    }
                }
            }

            if (lineaProfiles != null) {
                for (LineaProfileDTO i : lineaProfiles) {
                    if (StringUtils.isBlank(i.getString())) {
                        i.setString("");
                    }
                }
            }

            if (addressProfiles != null) {
                for (AddressProfileDTO i : addressProfiles) {
                    if (StringUtils.isBlank(i.getString())) {
                        i.setString("");
                    }
                }
            }

            modelSelected = null;
            // inicializar pots en caso de edicion
            if (!alta && dto != null) {
                profiles = restKrillBusiness.readCPEProfile(dto.getCpe().getTech());
                if (!StringUtils.isBlank(dto.getCpe().getModel())) {
                    lineas = new ArrayList<>();
                    for (CPEModelDTO m : models) {
                        if (StringUtils.equalsIgnoreCase(m.getId(), dto.getCpe().getModelid())
                                || StringUtils.equalsIgnoreCase(m.getId(), dto.getCpe().getModel())) {
                            modelSelected = m;
                            break;
                        }
                    }

                    List<Long> hits = new ArrayList<>();
                    if (dto.getPotses() != null) {
                        for (PotsDTO p : dto.getPotses()) {
                            lineas.add(new WrapperDTO<>(p, Boolean.TRUE));
                            hits.add(p.getOrder());
                        }
                    }
                    if (dto.getPotses().size() != modelSelected.getPots().intValue()) {
                        PotsDTO p = null;
                        for (int i = 0; i < modelSelected.getPots().intValue(); i++) {
                            if (!hits.contains(i + 1l)) {
                                p = new PotsDTO();
                                p.setOrder(i + 1l);
                                p.setActive(Boolean.FALSE);
                                lineas.add(new WrapperDTO<>(p, Boolean.FALSE));
                            }
                        }
                    }
                    hits = null;
                }
            } else {
                if (dto != null) {
                    dto.getCpe().setModel(models.get(0).getId());
                    handleModel();
                    if (lineas != null && !lineas.isEmpty()) {
                        String telef = JSFUtils.instance.getParameter(AttributeEnum.TELEFONO.name().toLowerCase());
                        if (!StringUtils.isBlank(telef)) {
                            lineas.get(0).getDto().setCli(telef);
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    public void handleModel() {
        modelSelected = null;
        profiles = null;
        if (!StringUtils.isBlank(dto.getCpe().getModel())) {
            for (CPEModelDTO m : models) {
                if (StringUtils.equalsIgnoreCase(m.getId(), dto.getCpe().getModel())) {
                    modelSelected = m;
                    break;
                }
            }
        }

        this.lineas = new ArrayList<>();
        if (modelSelected != null && modelSelected.getPots() != null && modelSelected.getPots().intValue() > 0) {
            dto.getCpe().setTech(modelSelected.getTech());
            PotsDTO p = null;
            for (int i = 0; i < modelSelected.getPots(); i++) {
                p = new PotsDTO();
                p.setOrder(i + 1l);
                p.setActive(Boolean.TRUE);
                lineas.add(new WrapperDTO<>(p, Boolean.FALSE));
            }
        }

        if (modelSelected != null) {
            dto.getCpe().setTech(modelSelected.getTech());
            try {
                profiles = restKrillBusiness.readCPEProfile(modelSelected.getTech());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
            }

            if (modelSelected.isIs_router() && !StringUtils.isBlank(modelSelected.getTech())
                    && !StringUtils.equalsIgnoreCase(modelSelected.getTech(), "docsis")
                    && !StringUtils.equalsIgnoreCase(modelSelected.getTech(), "gpon")) {
                dto.getCpe().setPppoe_username(pppoeUser);
                dto.getCpe().setPppoe_password(pppoePass);
            }
        }

    }

    public String guardar() {
        String outcome = null;
        if (valido()) {
            dto.setPotses(new ArrayList<>());
            // antes de enviar...
            if (!lineas.isEmpty()) {
                for (WrapperDTO<PotsDTO, Boolean> wdto : lineas)
                    if (Boolean.TRUE.equals(wdto.getValue()))
                        dto.getPotses().add(wdto.getDto());
            }

            try {
                ErrorDTO err = null;
                if (alta) {
                    err = restKrillBusiness.createCPE(dto);
                } else {
                    err = restKrillBusiness.updateCPE(dto);
                }
                if (err != null && Boolean.TRUE.equals(err.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
                } else {
                    outcome = StaticRed.PROVISION_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + codCliente;
                }

            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
        return outcome;
    }

    public String deleteCPE() {
        String outcome = null;
        try {
            ErrorDTO err = restKrillBusiness.deleteCPE(String.valueOf(dto.getCpe().getId()));
            if (err != null && Boolean.TRUE.equals(err.getError())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
            } else {
                outcome = StaticRed.PROVISION_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + codCliente;
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        return outcome;
    }

    private boolean valido() {
        boolean result = true;
        FacesContext fc = FacesContext.getCurrentInstance();

        if (StringUtils.isBlank(dto.getCpe().getProfile())) {
            result = false;
            // el Perfil CPE es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_KRILL_REQ_PROFILE)));
        }

        if (StringUtils.isBlank(dto.getCpe().getModel())) {
            result = false;
            // el Modelo CPE es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_KRILL_REQ_MODEL)));
        }

        if (StringUtils.equalsIgnoreCase("gpon", modelSelected.getTech())) {
            if (!StringUtils.isBlank(dto.getCpe().getSn())) {
                Pattern p = Pattern.compile("[a-fA-F0-9]+|[a-zA-Z]{4}[a-fA-F0-9]+");
                if (!p.matcher(dto.getCpe().getSn()).matches()) {
                    result = false;
                    // sn no valido
                    fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_KRILL_VALID_SN)));
                }
            }
        } else {
            if (StringUtils.isBlank(dto.getCpe().getMac())) {
                result = false;
                // la mac obligatorio
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_KRILL_REQ_MAC)));
            } else {
                dto.getCpe().setMac(StringUtils.replace(dto.getCpe().getMac(), ":", ""));
                if (!Pattern.compile("[a-fA-F0-9]{12}").matcher(dto.getCpe().getMac()).matches()) {
                    result = false;
                    // mac no valida
                    fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_KRILL_VALID_MAC)));
                }
            }
        }

        return result;
    }

    public String volver() {
        return StaticRed.PROVISION_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    public IRESTKrillBusiness getRestKrillBusiness() {
        return restKrillBusiness;
    }

    public void setRestKrillBusiness(IRESTKrillBusiness restKrillBusiness) {
        this.restKrillBusiness = restKrillBusiness;
    }

    public KrillCPEDTO getDto() {
        return dto;
    }

    public void setDto(KrillCPEDTO dto) {
        this.dto = dto;
    }

    public String getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
    }

    public List<CPEModelDTO> getModels() {
        return models;
    }

    public void setModels(List<CPEModelDTO> models) {
        this.models = models;
    }

    public List<CPEProfileDTO> getProfiles() {
        return profiles;
    }

    public void setProfiles(List<CPEProfileDTO> profiles) {
        this.profiles = profiles;
    }

    public List<ContextDTO> getContexts() {
        return contexts;
    }

    public void setContexts(List<ContextDTO> contexts) {
        this.contexts = contexts;
    }

    public List<PBXDTO> getPbxs() {
        return pbxs;
    }

    public void setPbxs(List<PBXDTO> pbxs) {
        this.pbxs = pbxs;
    }

    public List<TVProfileDTO> getTvProfiles() {
        return tvProfiles;
    }

    public void setTvProfiles(List<TVProfileDTO> tvProfiles) {
        this.tvProfiles = tvProfiles;
    }

    public List<LineaProfileDTO> getLineaProfiles() {
        return lineaProfiles;
    }

    public void setLineaProfiles(List<LineaProfileDTO> lineaProfiles) {
        this.lineaProfiles = lineaProfiles;
    }

    public List<AddressProfileDTO> getAddressProfiles() {
        return addressProfiles;
    }

    public void setAddressProfiles(List<AddressProfileDTO> addressProfiles) {
        this.addressProfiles = addressProfiles;
    }

    public List<WrapperDTO<PotsDTO, Boolean>> getLineas() {
        return lineas;
    }

    public void setLineas(List<WrapperDTO<PotsDTO, Boolean>> lineas) {
        this.lineas = lineas;
    }

    public CPEModelDTO getModelSelected() {
        return modelSelected;
    }

    public void setModelSelected(CPEModelDTO modelSelected) {
        this.modelSelected = modelSelected;
    }

    public boolean isAlta() {
        return alta;
    }

    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isPppoeUserBloqueado() {
        return pppoeUserBloqueado;
    }

    public void setPppoeUserBloqueado(boolean pppoeUserBloqueado) {
        this.pppoeUserBloqueado = pppoeUserBloqueado;
    }

}
