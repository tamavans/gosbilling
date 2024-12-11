package es.gossan.gosbilling.integracion.krill.bean;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.integracion.krill.business.IKrillBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.krillws.CPEModelDTO;
import es.gossan.services.dto.krillws.CPEProfileDTO;
import es.gossan.services.dto.krillws.ContextDTO;
import es.gossan.services.dto.krillws.KrillCPEDTO;
import es.gossan.services.dto.krillws.KrillCustomerDTO;
import es.gossan.services.dto.krillws.LineaProfileDTO;
import es.gossan.services.dto.krillws.PBXDTO;
import es.gossan.services.dto.krillws.PotsDTO;

public class ProvisionKrillBean extends BasicBean {

    /**
     * serial uid;
     */
    private static final long serialVersionUID = 791594098392014472L;
    private static final Logger logger = Logger.getLogger(ProvisionKrillBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IKrillBusiness krillBusiness;
    private IParamGSBusiness paramGSBusiness;

    private boolean infoCli = false;
    private KrillCustomerDTO dto = null;
    private ClienteCCDTO cliente = null;
    private KrillCPEDTO cpe = null;
    private String urlExternalKrill = null;
    private Map<String, LineaProfileDTO> mapLineaProfile; // Mapa para almacenar las LineaProfile idexadas por el identificador que corresponde a la
                                                          // propiedad "string".

    @Override
    public void init() {
        dto = null;
        cliente = null;
        infoCli = false;
        String scliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

        if (!StringUtils.isBlank(scliente)) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.KRILL_EXTERNAL_URL);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    this.urlExternalKrill = param.getValor();
                }
                cliente = new ClienteCCDTO(Long.parseLong(scliente));
                cliente = clienteCCBusiness.findById(cliente);
                if (cliente != null) {

                    if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
                        for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                            if (d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())
                                cliente.setDireccion(d.getDireccion());
                        }
                    }

                    dto = krillBusiness.readCustomerFull(scliente);
                    if (dto != null && dto.getCpes() != null && !dto.getCpes().isEmpty()) {
                        List<CPEModelDTO> models = null;
                        Map<String, CPEModelDTO> mapModels = new HashMap<>();
                        List<CPEProfileDTO> profiles = null;
                        Map<Long, CPEProfileDTO> mapProfiles = new HashMap<>();
                        List<ContextDTO> contexts = null;
                        Map<Long, ContextDTO> mapContexts = new HashMap<>();
                        List<PBXDTO> pbxs = null;
                        Map<Long, PBXDTO> mapPBXS = new HashMap<>();

                        models = krillBusiness.readCPEModels();
                        if (models != null) {
                            for (CPEModelDTO i : models) {
                                mapModels.put(i.getId(), i);
                            }
                        }
                        models = null;
                        profiles = krillBusiness.readCPEProfile(null);
                        if (profiles != null) {
                            for (CPEProfileDTO i : profiles) {
                                mapProfiles.put(i.getId(), i);
                            }
                        }
                        profiles = null;

                        DecimalFormat df = new DecimalFormat("0000");
                        for (KrillCPEDTO item : dto.getCpes()) {
                            if (mapModels.containsKey(item.getCpe().getModelid())) {
                                item.getCpe().setModel(mapModels.get(item.getCpe().getModelid()).getLabel());
                            }
                            item = updateProfileNameFromCPEProfile(mapProfiles, item);

                            item.getCpe().setUpdated(df.format(item.getCpe().getId()));
                            if (item.getPotses() != null && !item.getPotses().isEmpty()) {
                                // recuperamos info...
                                if (pbxs == null) {
                                    pbxs = krillBusiness.readPBXs();
                                    if (pbxs != null) {
                                        for (PBXDTO i : pbxs) {
                                            mapPBXS.put(i.getId(), i);
                                        }
                                    } else {
                                        pbxs = new ArrayList<>(); // lo marcamos con inializado para no volver a entrar
                                    }
                                    contexts = krillBusiness.readContexts();
                                    if (contexts != null) {
                                        for (ContextDTO i : contexts) {
                                            mapContexts.put(i.getId(), i);
                                        }
                                    }
                                }

                                for (PotsDTO p : item.getPotses()) {
                                    if (mapContexts.containsKey(p.getContextid())) {
                                        p.setContext(mapContexts.get(p.getContextid()).getName());
                                    }
                                    if (mapPBXS.containsKey(p.getPbxid())) {
                                        p.setPbx(mapPBXS.get(p.getPbxid()).getName());
                                    }
                                }
                            }

                        }
                        df = null;
                    }

                    loadMapLineProfile();
                }

            } catch (BusinessException e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                dto = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (Exception e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }

    }

    /**
     * Carga en un mapa las LineaProfile indexadas por la propiedad "string" de LineaProfileDTO.
     */
    private void loadMapLineProfile() throws BusinessException {
        mapLineaProfile = new TreeMap<>();

        List<LineaProfileDTO> lineaProfiles = krillBusiness.readLineaProfiles();

        if (lineaProfiles != null && !lineaProfiles.isEmpty()) {
            for (LineaProfileDTO lineaProfile : lineaProfiles) {
                mapLineaProfile.put(lineaProfile.getString(), lineaProfile);
            }
        }
    }

    private KrillCPEDTO updateProfileNameFromCPEProfile(Map<Long, CPEProfileDTO> mapProfiles, KrillCPEDTO item) {
        String profileStr = item.getCpe().getProfile();
        if (isValidLong(profileStr)) {
            Long profileId = Long.parseLong(profileStr);
            if (mapProfiles.containsKey(profileId)) {
                item.getCpe().setProfile(mapProfiles.get(profileId).getName());
                return item;
            }
        }
        return updateProfileNameFromCPEProfileId(mapProfiles, item);
    }

    private KrillCPEDTO updateProfileNameFromCPEProfileId(Map<Long, CPEProfileDTO> mapProfiles, KrillCPEDTO item) {
        String profileIdStr = item.getCpe().getProfileid();
        if (isValidLong(profileIdStr)) {
            Long profileId = Long.parseLong(profileIdStr);
            if (mapProfiles.containsKey(profileId)) {
                item.getCpe().setProfile(mapProfiles.get(profileId).getName());
            }
        }
        return item;
    }

    private boolean isValidLong(String str) {
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public String altaOnt() {
        String outcome = StaticRed.PROVISION_ONT_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(cliente.getId());
        return outcome;
    }

    public void showInfoCli() {
        infoCli = true;
    }

    public void hideInfoCli() {
        infoCli = false;
    }

    public void updateCustomer() {
        if (cliente.getDirecciones() != null && !cliente.getDirecciones().isEmpty()) {
            DireccionCCDTO dir = null;
            for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                if (d.getDireccion().getTipoDireccion().getId().equals(TipoDireccionEnum.INSTALACION.getValor())) {
                    dir = d.getDireccion();
                    break;
                }
            }
            if (dir != null) {
                dto.getCustomer().setAddress(DireccionCCConverter.generarCalle(dir));
                dto.getCustomer().setCity(dir.getLocalidad().getName());
                dto.getCustomer().setCountry(dir.getLocalidad().getPaisGEDTO().getName());
                dto.getCustomer().setPostalcode(dir.getCodPostal());

                dto.getCustomer().setLongitude(dir.getTxtCoordenadasY());
                dto.getCustomer().setLatitude(dir.getTxtCoordenadasX());
            }
        }
        dto.getCustomer().setName(cliente.getTxtNombre());
        String surname = cliente.getTxtApellido();
        if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
            if (!StringUtils.isBlank(surname)) {
                surname += " " + cliente.getTxtLastApellido();
            } else {
                surname = cliente.getTxtLastApellido();
            }
        }
        dto.getCustomer().setSurname(surname);
        try {
            ErrorDTO err = krillBusiness.updateCustomer(dto.getCustomer());
            if (Boolean.TRUE.equals(err.getError())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                infoCli = false;
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public String deleteCustomer() {
        String outcome = null;
        try {
            ErrorDTO err = krillBusiness.deleteCustomer(String.valueOf(dto.getCustomer().getId()));
            if (Boolean.TRUE.equals(err.getError())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.sumary()));
            } else {
                outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                        + cliente.getId();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
        return outcome;
    }

    public void perparedEditCPE(ActionEvent e) {
        cpe = (KrillCPEDTO) e.getComponent().getAttributes().get("ele");
    }

    public String editCPE() {
        return StaticRed.PROVISION_ONT_KRILL + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                + String.valueOf(cpe.getCpe().getId()) + StaticRed.AND + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(cliente.getCodCliente());
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(cliente.getId());
    }

    /**
     * Dado la propiedad "string" de una LineaProfile obtiene el "label" asociado.
     */
    public String getLabelLineaProfile(String lineaProfileString) {
        return mapLineaProfile.get(lineaProfileString).getLabel();
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IKrillBusiness getKrillBusiness() {
        return krillBusiness;
    }

    public void setKrillBusiness(IKrillBusiness krillBusiness) {
        this.krillBusiness = krillBusiness;
    }

    public boolean isInfoCli() {
        return infoCli;
    }

    public void setInfoCli(boolean infoCli) {
        this.infoCli = infoCli;
    }

    public KrillCustomerDTO getDto() {
        return dto;
    }

    public void setDto(KrillCustomerDTO dto) {
        this.dto = dto;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public String getUrlExternalKrill() {
        return urlExternalKrill;
    }

    public void setUrlExternalKrill(String urlExternalKrill) {
        this.urlExternalKrill = urlExternalKrill;
    }

}
