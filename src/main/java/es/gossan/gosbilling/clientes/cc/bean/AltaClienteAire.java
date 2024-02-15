package es.gossan.gosbilling.clientes.cc.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCIFNIF;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.integracion.telefonia.IAireBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;
import es.gossan.services.dto.telefonia.movil.TipoClienteAire;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class AltaClienteAire extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8572522128513053107L;

    public static final Logger logger = Logger.getLogger(AltaClienteAire.class);

    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAireBusiness aireBusiness;
    private IParamGSBusiness paramGSBusiness;

    private ClienteCCDTO clienteDTO;

    // integracion con aire
    private List<SelectItem> suscriberTypeList = null;
    private List<SelectItem> consentimiento = null;
    private List<GestionDocumentalCCDTO> documentos = null;

    private Date fecBirthAire = null;
    private String suscriberType = null;
    private String consentimientoSelect = null;
    private GestionDocumentalCCDTO selected = null;
    private GestionDocumentalCCDTO docu = null;
    private boolean showDoc = false;

    public AltaClienteAire() {
    }

    @Override
    public void init() {
        try {
            clienteDTO = null;
            String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
            if (UtilsEnum.instance.esNumero(codCliente)) {
                clienteDTO = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(codCliente)));
                validarDNI(true);
                List<CodDescDTO> listAux = aireBusiness.obtenerTipoCliente();
                if (listAux != null && !listAux.isEmpty()) {
                    suscriberTypeList = new ArrayList<>();
                    for (CodDescDTO ele : listAux) {
                        suscriberTypeList.add(new SelectItem(ele.getId(), ele.getDesc()));
                    }
                }

                listAux = aireBusiness.obtenerConsentimientos();
                consentimiento = new ArrayList<SelectItem>();
                if (listAux != null && !listAux.isEmpty()) {
                    consentimiento = new ArrayList<>();
                    for (CodDescDTO ele : listAux) {
                        consentimiento.add(new SelectItem(ele.getId(), ele.getDesc()));
                    }
                }

                ParamGSDTO param = paramGSBusiness
                        .obtenerParametro(FinalParamGSEnum.AIRE_CAT_CLIENTE + "_" + String.valueOf(clienteDTO.getCatCliente().getId()));
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    suscriberType = StringUtils.trim(param.getValor());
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

    public void loadDocumentos(ActionEvent ae) {
        try {
            documentos = gestionDocumentalCCBusiness.find(new GestionDocumentalCCDTO().setCodClienteObject(clienteDTO.getId()));
            showDoc = true;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public void onSelect(SelectEvent event) {
        if (event != null)
            docu = (GestionDocumentalCCDTO) event.getObject();
        showDoc = false;
    }

    public String altaClienteTelefoniaAire() {
        String outcome = null;
        boolean valido = true;

        if (fecBirthAire == null) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_FECHA_NAC)));
        }
        if (!String.valueOf(TipoClienteAire.EMPRESA.getValue()).equals(suscriberType) && StringUtils.isBlank(clienteDTO.getTxtApellido())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_APELLIDO_CLI)));
        }
        if (docu == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_DOCUMENTO)));
            valido = false;
        }

        valido = validarDNI(valido);

        if (valido) {
            try {
                ErrorDTO err = aireBusiness.createUser(clienteDTO, fecBirthAire,
                        Base64.encodeBase64String(gestionDocumentalCCBusiness.getBytesFile(docu)), docu.getName(), suscriberType,
                        consentimientoSelect);
                if (err != null && Boolean.TRUE.equals(err.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, err.getMessage()));
                } else {

                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SERVICE_TELEFONIA_ALTA, "AIRENETWORK")));
                    outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                            + String.valueOf(clienteDTO.getId());
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }

        return outcome;
    }

    private boolean validarDNI(boolean valido) {
        switch (TipoIdentificacionEnum.inverse(this.clienteDTO.getTipoIdentificador().getId().longValue())) {

            case DNI:
            case NIF:
                if (!ValidateCIFNIF.instance.validateNIF(clienteDTO.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIF_NVALID)));
                }
                break;
            case CIF:
                if (!ValidateCIFNIF.instance.validateCIF(clienteDTO.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CIF_NVALID)));
                }
                break;
            case NIE:
                if (!ValidateCIFNIF.instance.validateNIE(clienteDTO.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIE_NVALID)));
                }
                break;
            default:
                if (StringUtils.isBlank(clienteDTO.getTxtIndfiscal())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIF_NVALID)));
                }
        }
        return valido;
    }

    public String cancelar() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(clienteDTO.getId());
    }

    public IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IAireBusiness getAireBusiness() {
        return aireBusiness;
    }

    public void setAireBusiness(IAireBusiness aireBusiness) {
        this.aireBusiness = aireBusiness;
    }

    public ClienteCCDTO getClienteDTO() {
        return clienteDTO;
    }

    public void setClienteDTO(ClienteCCDTO clienteDTO) {
        this.clienteDTO = clienteDTO;
    }

    public List<SelectItem> getSuscriberTypeList() {
        return suscriberTypeList;
    }

    public void setSuscriberTypeList(List<SelectItem> suscriberTypeList) {
        this.suscriberTypeList = suscriberTypeList;
    }

    public List<SelectItem> getConsentimiento() {
        return consentimiento;
    }

    public void setConsentimiento(List<SelectItem> consentimiento) {
        this.consentimiento = consentimiento;
    }

    public List<GestionDocumentalCCDTO> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<GestionDocumentalCCDTO> documentos) {
        this.documentos = documentos;
    }

    public Date getFecBirthAire() {
        return fecBirthAire;
    }

    public void setFecBirthAire(Date fecBirthAire) {
        this.fecBirthAire = fecBirthAire;
    }

    public String getSuscriberType() {
        return suscriberType;
    }

    public void setSuscriberType(String suscriberType) {
        this.suscriberType = suscriberType;
    }

    public GestionDocumentalCCDTO getSelected() {
        return selected;
    }

    public void setSelected(GestionDocumentalCCDTO selected) {
        this.selected = selected;
    }

    public boolean isShowDoc() {
        return showDoc;
    }

    public void setShowDoc(boolean showDoc) {
        this.showDoc = showDoc;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public String getConsentimientoSelect() {
        return consentimientoSelect;
    }

    public void setConsentimientoSelect(String consentimientoSelect) {
        this.consentimientoSelect = consentimientoSelect;
    }

}
