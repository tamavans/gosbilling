package es.gossan.gosbilling.clientes.cc.bean;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.axis.encoding.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.dto.ItemDTO;
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.business.IContratoREBusiness;
import es.gossan.gosbilling.clientes.cc.business.ISignatureREBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.lleidaNet.dto.ConfigDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;

public class ContratoBean extends BasicBean {

    private static final long serialVersionUID = 4414900885546166790L;

    private static final Logger logger = Logger.getLogger(ContratoBean.class);

    private IParamGSBusiness paramGSBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IContratoREBusiness contratoREBusiness;
    private ISignatureREBusiness signatureREBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;

    private String frameSrc;
    private StreamedContent fileDownload;
    private UploadedFile fileUpload;
    private ClienteCCDTO cliente;
    private AbonadosCCDTO abonado;
    private StreamDTO streamContrato;
    private ContratoREDTO contrato;
    private List<AbonadosCCDTO> listAbonados;
    private AbonadosCCDTO[] listAbonadosSelected;

    // Wacom
    private boolean wacomIsActive = false;
    private String motivoFirma = "Firma contrato";
    private boolean almacenarEnGestionDocumental;
    private boolean enviarPorMailAlCliente;

    // LleidaNet
    private boolean lleidaNetIsActive = false;
    private List<SelectItem> lleidaNetConfigListSelectItem;
    private Integer lleidaNetConfigId;
    private static final String STATUS_ENABLED = "enabled";

    private boolean vIDsignerIsActive = false;
    private List<SelectItem> vIDsignerDeviceListSelectItem;
    private String vIDsignerDeviceName;

    @Override
    public void init() {
        try {
            GosUser user = JSFUtils.instance.getUser();

            cliente = new ClienteCCDTO();

            cliente.setId(Long.parseLong(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.COD)));
            cliente.setCodSec(Long.parseLong(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.SEC)));

            clienteCheckDomainBusiness.comprobarDominio(cliente);

            contrato = new ContratoREDTO();

            if (!StringUtils.isBlank(user.getPersonalName())) {
                contrato.setUser(user.getPersonalName());
            }

            contrato.setCodCliente(cliente.getCodCliente());
            contrato.setCodSecCliente(cliente.getCodSec());

            if (!StringUtils.isBlank(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.ABID))
                    && !StringUtils.isBlank(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.ABSEQ))) {

                abonado = new AbonadosCCDTO();
                abonado.setId(Long.parseLong(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.ABID)));
                abonado.setCodSec(Long.parseLong(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.ABSEQ)));

                contrato.setCodAbonado(abonado.getId());
                contrato.setCodSecAbonado(abonado.getCodSec());

                abonado = abonadosCCBusiness.findById(abonado);
            }

            contrato.setContrato(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.KEY));
            contrato.setName(JSFUtils.instance.getParameter(Constantes.ImpresionContratoParam.NAME));

            if (StringUtils.isBlank(contrato.getName())) {
                contrato.setName("contrato.pdf");
            }

            wacomIsActive = (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_WACOM) != null);

            lleidaNetIsActive = signatureREBusiness.lleidaNetIsActive();

            if (lleidaNetIsActive) {
                List<ConfigDTO> listConfig = signatureREBusiness.lleidaNetGetConfigList();

                lleidaNetConfigListSelectItem = new ArrayList<>();

                for (ConfigDTO it : listConfig) {
                    if (it.getStatus().equals(STATUS_ENABLED)) {
                        lleidaNetConfigListSelectItem.add(new SelectItem(it.getConfigId(), it.getName()));
                    }
                }

                if (lleidaNetConfigListSelectItem.size() == 1) {
                    lleidaNetConfigId = Integer.parseInt(lleidaNetConfigListSelectItem.get(0).getValue().toString());
                }
            }

            vIDsignerIsActive = signatureREBusiness.vidSignerIsActive();

            if (vIDsignerIsActive) {
                List<ItemDTO<String>> listDevice = signatureREBusiness.vIDsignerDevices();

                vIDsignerDeviceListSelectItem = new ArrayList<>();

                for (ItemDTO<String> deviceLoop : listDevice) {
                    vIDsignerDeviceListSelectItem.add(new SelectItem(deviceLoop.getValue(), deviceLoop.getLabel()));
                }

                if (vIDsignerDeviceListSelectItem.size() == 1) {
                    vIDsignerDeviceName = vIDsignerDeviceListSelectItem.get(0).getValue().toString();
                }
            }

            cliente = clienteCCBusiness.findById(cliente);

            // Se permite filtrar por abonados cuando se solicita el contrato a nivel de cliente
            if (abonado == null && paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_SELECCIONAR_ABONADOS) != null) {
                // Busco los abonados del cliente para mostrarlos
                AbonadosCCDTO abonadoFind = new AbonadosCCDTO();
                abonadoFind.setCliente(cliente);
                listAbonados = abonadosCCBusiness.find(abonadoFind);

                // Por defecto todos los abonados están seleccionados
                listAbonadosSelected = new AbonadosCCDTO[listAbonados.size()];
                listAbonadosSelected = listAbonados.toArray(listAbonadosSelected);
            }

            enviarPorMailAlCliente = (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_ENVIAR_POR_MAIL_POR_DEFECTO) != null);
            almacenarEnGestionDocumental = (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_ALMACENAR_POR_DEFECTO) != null);

            contrato.setCodAbonados(listAbonadosSelectedToArrayId());

            streamContrato = contratoREBusiness.imprimeContrato(contrato);

            fileDownload = new DefaultStreamedContent(new ByteArrayInputStream(streamContrato.getStream()), streamContrato.getContentType(),
                    streamContrato.getName());

            frameSrc = streamContratoToDataURLs();

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void firmarLleidaNet() {
        try {
            if (lleidaNetConfigId == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));
            }

            if (contrato.getCodAbonado() == null) {
                signatureREBusiness.lleidaNetSign(lleidaNetConfigId, streamContrato, contrato.getCodCliente());
            } else {
                signatureREBusiness.lleidaNetSign(lleidaNetConfigId, streamContrato, contrato.getCodCliente(), contrato.getCodAbonado());
            }

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void firmarWacom() {
        try {
            SignatureDTO signature = new SignatureDTO();
            Map<String, String> params = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();

            signature.setBase64(params.get("signatureBase64"));
            signature.setContentType(params.get("contentType"));
            signature.setText(params.get("signatureText"));

            contrato.setSignature(signature);
            contrato.setAlmacenar(almacenarEnGestionDocumental);

            if (enviarPorMailAlCliente) {
                contrato.setEmail(cliente.getTxtEmail());
            } else {
                contrato.setEmail(null);
            }

            if (fileUpload == null) {
                contrato.setCodAbonados(listAbonadosSelectedToArrayId());

                streamContrato = contratoREBusiness.imprimeContrato(contrato);
            } else {
                streamContrato = contratoREBusiness.firmarContratoDisco(fileUpload, contrato);
            }

            fileDownload = new DefaultStreamedContent(new ByteArrayInputStream(streamContrato.getStream()), streamContrato.getContentType(),
                    streamContrato.getName());

            frameSrc = streamContratoToDataURLs();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void handleFileUpload(FileUploadEvent event) {
        fileUpload = event.getFile();

        if (!almacenarEnGestionDocumental) {
            enviarPorMailAlCliente = false;
        }

        if (fileUpload.getContentType().equalsIgnoreCase("application/pdf")) {
            streamContrato = new StreamDTO(fileUpload.getContent(), fileUpload.getContentType(), fileUpload.getFileName());

            fileDownload = new DefaultStreamedContent(new ByteArrayInputStream(streamContrato.getStream()), streamContrato.getContentType(),
                    streamContrato.getName());

            frameSrc = "data:" + fileUpload.getContentType() + ";base64," + Base64.encode(fileUpload.getContent());
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
        }
    }

    public void almacenarCheckboxChange() {
        if (fileUpload != null && !almacenarEnGestionDocumental) {
            enviarPorMailAlCliente = false;
        }
    }

    public void enviarCheckboxChange() {
        if (fileUpload != null && !almacenarEnGestionDocumental && enviarPorMailAlCliente) {
            almacenarEnGestionDocumental = true;
        }
    }

    private String streamContratoToDataURLs() {
        return "data:" + streamContrato.getContentType() + ";base64," + Base64.encode(streamContrato.getStream());
    }

    public void imprimeContrato() {
        try {
            contrato.setCodAbonados(listAbonadosSelectedToArrayId());

            streamContrato = contratoREBusiness.imprimeContrato(contrato);

            fileDownload = new DefaultStreamedContent(new ByteArrayInputStream(streamContrato.getStream()), streamContrato.getContentType(),
                    streamContrato.getName());

            frameSrc = streamContratoToDataURLs();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private List<Long> listAbonadosSelectedToArrayId() {
        List<Long> list = new ArrayList<>();

        if (listAbonadosSelected != null) {
            for (AbonadosCCDTO abonadoLoop : listAbonadosSelected) {
                list.add(abonadoLoop.getId());
            }
        }

        return list;
    }

    public String redireccionEditarCliente() {
        String view = null;
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
        return view;
    }

    public String redireccionEditarAbonado() {
        String view = null;
        if (abonado != null && abonado.getId() != null) {
            view = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + abonado.getId();
        }
        return view;
    }

    public void firmarVidsigner() {
        try {
            if (StringUtils.isBlank(vIDsignerDeviceName)) {
                if (contrato.getCodAbonado() == null) {
                    signatureREBusiness.vIDsignerEmailAndSmsSign(streamContrato, contrato.getCodCliente());
                } else {
                    signatureREBusiness.vIDsignerEmailAndSmsSign(streamContrato, contrato.getCodCliente(), contrato.getCodAbonado());
                }
            } else {
                if (contrato.getCodAbonado() == null) {
                    signatureREBusiness.vIDsignerBioSign(vIDsignerDeviceName, streamContrato, contrato.getCodCliente());
                } else {
                    signatureREBusiness.vIDsignerBioSign(vIDsignerDeviceName, streamContrato, contrato.getCodCliente(), contrato.getCodAbonado());
                }
            }

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (Exception e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public String getFrameSrc() {
        return frameSrc;
    }

    public void setFrameSrc(String frameSrc) {
        this.frameSrc = frameSrc;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public String getMotivoFirma() {
        return motivoFirma;
    }

    public void setMotivoFirma(String motivoFirma) {
        this.motivoFirma = motivoFirma;
    }

    public ContratoREDTO getContrato() {
        return contrato;
    }

    public void setContrato(ContratoREDTO contrato) {
        this.contrato = contrato;
    }

    public Boolean getAlmacenarEnGestionDocumental() {
        return almacenarEnGestionDocumental;
    }

    public void setAlmacenarEnGestionDocumental(Boolean almacenarEnGestionDocumental) {
        this.almacenarEnGestionDocumental = almacenarEnGestionDocumental;
    }

    public Boolean getEnviarPorMailAlCliente() {
        return enviarPorMailAlCliente;
    }

    public void setEnviarPorMailAlCliente(Boolean enviarPorMailAlCliente) {
        this.enviarPorMailAlCliente = enviarPorMailAlCliente;
    }

    public StreamedContent getFileDownload() {
        try {
            fileDownload.getStream().reset();
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        }
        return fileDownload;
    }

    public void setFileDownload(StreamedContent fileDownload) {
        this.fileDownload = fileDownload;
    }

    public UploadedFile getFileUpload() {
        return fileUpload;
    }

    public void setFileUpload(UploadedFile fileUpload) {
        this.fileUpload = fileUpload;
    }

    public IContratoREBusiness getContratoREBusiness() {
        return contratoREBusiness;
    }

    public void setContratoREBusiness(IContratoREBusiness contratoREBusiness) {
        this.contratoREBusiness = contratoREBusiness;
    }

    public Boolean getLleidaNetIsActive() {
        return lleidaNetIsActive;
    }

    public void setLleidaNetIsActive(Boolean lleidaNetConfigIsActive) {
        this.lleidaNetIsActive = lleidaNetConfigIsActive;
    }

    public List<SelectItem> getLleidaNetConfigListSelectItem() {
        return lleidaNetConfigListSelectItem;
    }

    public void setLleidaNetConfigListSelectItem(List<SelectItem> lleidaNetConfigListSelectItem) {
        this.lleidaNetConfigListSelectItem = lleidaNetConfigListSelectItem;
    }

    public Integer getLleidaNetConfigId() {
        return lleidaNetConfigId;
    }

    public void setLleidaNetConfigId(Integer lleidaNetConfigId) {
        this.lleidaNetConfigId = lleidaNetConfigId;
    }

    public ISignatureREBusiness getSignatureREBusiness() {
        return signatureREBusiness;
    }

    public void setSignatureREBusiness(ISignatureREBusiness signatureREBusiness) {
        this.signatureREBusiness = signatureREBusiness;
    }

    public Boolean getWacomIsActive() {
        return wacomIsActive;
    }

    public void setWacomIsActive(Boolean wacomIsActive) {
        this.wacomIsActive = wacomIsActive;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

    public List<AbonadosCCDTO> getListAbonados() {
        return listAbonados;
    }

    public void setListAbonados(List<AbonadosCCDTO> listAbonados) {
        this.listAbonados = listAbonados;
    }

    public AbonadosCCDTO[] getListAbonadosSelected() {
        return listAbonadosSelected;
    }

    public void setListAbonadosSelected(AbonadosCCDTO[] listAbonadosSelected) {
        this.listAbonadosSelected = listAbonadosSelected;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public String getvIDsignerDeviceName() {
        return vIDsignerDeviceName;
    }

    public void setvIDsignerDeviceName(String vIDsignerDeviceName) {
        this.vIDsignerDeviceName = vIDsignerDeviceName;
    }

    public boolean isvIDsignerIsActive() {
        return vIDsignerIsActive;
    }

    public List<SelectItem> getvIDsignerDeviceListSelectItem() {
        return vIDsignerDeviceListSelectItem;
    }

}
