package es.gossan.gosbilling.clientes.cc.bean;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.ClienteMailBusiness;
import es.gossan.core.mail.business.ConfigMailDTO;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.business.IConfigMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.StringComparator;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.bean.CambiarAbonadoClienteBean;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GestionDocumentalBean extends BasicBean {

    private static final int MAX_NOMBRE_FICHERO = 90;
    /**
     * serial uid
     */
    private static final long serialVersionUID = -2122532649711091293L;
    private static final Logger logger = Logger.getLogger(GestionDocumentalBean.class);

    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IConfigMailBusiness configMailBusiness;
    private IClienteCCBusiness clienteCCBusiness;

    private CambiarAbonadoClienteBean cambiarAbonadoClienteBean;

    private List<GestionDocumentalCCDTO> list;
    private GestionDocumentalCCDTO dto;
    private GestionDocumentalCCDTO selected;
    private ClienteCCDTO cliente;
    private Long codAbonado;

    private GestionDocumentalCCDTO filtro = null;
    private List<String> comboTipos;
    private UploadedFile file;
    private StreamedContent fileDownload;
    private boolean bloqueado = false;

    private boolean envioCorreo = false;
    private String asunto = null;
    private String body = null;
    private String correo = null;

    public GestionDocumentalBean() {
    }

    @Override
    public void init() {
        cliente = processRequest();
        if (cliente != null && cliente.getId() != null && cliente.getId().longValue() >= 0) {
            try {
                bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cliente.getId())) >= 1;

                // lanza una excepción si el usuario está fuera del dominio
                clienteCheckDomainBusiness.comprobarDominio(cliente);
                filtro = new GestionDocumentalCCDTO();
                filtro.setCodCliente(cliente.getId());
                filtro.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValor());
                filtro.setCodAbonado(codAbonado);
                list = this.gestionDocumentalCCBusiness.find(filtro);
                dto = new GestionDocumentalCCDTO();
                dto.setCodCliente(cliente.getId());
                comboTipos = gestionDocumentalCCBusiness.obtenerComboTipos(null);
            } catch (BusinessException e) {
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                cliente = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void handleFilter() {
        try {
            filtro.setCodCliente(cliente.getId());
            if (StringUtils.isBlank(dto.getTipo())) {
                filtro.setTipo(null);
            } else {
                filtro.setTipo(dto.getTipo());
            }
            filtro.setCodAbonado(codAbonado);
            list = this.gestionDocumentalCCBusiness.find(filtro);
        } catch (BusinessException e) {
            cliente = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            cliente = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void anadir(ActionEvent evt) {
        if (file != null) {
            try {
                String filename = "";
                if (file.getFileName().length() > MAX_NOMBRE_FICHERO) {
                    filename = StringUtils.substring(file.getFileName(), file.getFileName().length() - MAX_NOMBRE_FICHERO);
                } else {
                    filename = file.getFileName();
                }
                dto.setName(filename);
                dto.setBinFichero(file.getContents());

                GosUser user = JSFUtils.instance.getUser();
                if (user != null) {
                    dto.setUsuario(user.getUsername());
                }

                try {
                    if (!StringUtils.isBlank(dto.getDescription())) {
                        dto.setDescription(new String(dto.getDescription().getBytes("iso-8859-1"), "UTF-8"));
                    }
                    if (!StringUtils.isBlank(dto.getTipo())) {
                        dto.setTipo(new String(dto.getTipo().getBytes("iso-8859-1"), "UTF-8"));
                    }
                } catch (UnsupportedEncodingException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametro");
                }

                if (!StringUtils.isBlank(dto.getTipo())) {
                    if (comboTipos != null && !comboTipos.isEmpty()) {
                        boolean encontrado = false;
                        for (String item : comboTipos) {
                            if (StringUtils.equalsIgnoreCase(StringUtils.trim(item), StringUtils.trim(dto.getTipo()))) {
                                dto.setTipo(item);
                                encontrado = true;
                                break;
                            }
                        }
                        if (!encontrado) {
                            comboTipos.add(dto.getTipo());
                            ordernarCombo();
                        }
                    } else {
                        if (comboTipos == null) {
                            comboTipos = new ArrayList<String>();
                        }
                        comboTipos.add(dto.getTipo());
                        ordernarCombo();
                    }

                } else {
                    dto.setTipo(null);
                }

                dto.setCodAbonado(codAbonado);
                gestionDocumentalCCBusiness.create(dto);
                list.add(dto);
                dto = new GestionDocumentalCCDTO();
                dto.setCodCliente(cliente.getId());
                file = null;
            } catch (BusinessException e) {
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                cliente = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_DOCUMENTAL_VAL_DOCUMENTO)));
        }
    }

    /**
     * 
     */
    private void ordernarCombo() {
        Collections.sort(comboTipos, StringComparator.instance.DEFAULT);
    }

    public void eliminar(ActionEvent evt) {
        if (selected != null) {
            try {
                selected.setIndEstado(EstadosDocumentoEnum.ELIMINADO.getValor());
                gestionDocumentalCCBusiness.modificarEstado(selected);
                list.remove(selected);
            } catch (BusinessException e) {
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void preparaEliminar(ActionEvent evt) {
        selected = (GestionDocumentalCCDTO) evt.getComponent().getAttributes().get("ele");
    }

    public void preparEnvioMail(ActionEvent evt) {
        selected = (GestionDocumentalCCDTO) evt.getComponent().getAttributes().get("ele");
        this.envioCorreo = true;
        correo = cliente.getTxtEmail();
        asunto = "";
        body = "";

        //
        // if (!StringUtils.isBlank(cliente.getTxtEmail())) {
        // String[] listMail = StringUtils.split(StringUtils.replace(cliente.getTxtEmail(), ",", ";"), ";");
        // if (listMail != null && listMail.length > 0) {
        // correo = listMail[0];
        // }
        // }
    }

    public void enviarDocumento(ActionEvent evt) {
        boolean valido = true;

        if (StringUtils.isBlank(correo)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.GESTOR_DOCUMENTAL_VALIDAR_CORREO)));
        }
        if (StringUtils.isBlank(asunto)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.GESTOR_DOCUMENTAL_VALIDAR_ASUNTO)));
        }
        if (StringUtils.isBlank(body)) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.GESTOR_DOCUMENTAL_VALIDAR_CUERPO)));
        }

        if (valido) {
            try {
                Map<String, String> param = new HashMap<>();
                param.put("body", body);

                MailDTO mdto = new MailDTO();
                ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_GESTOR_DOCUMENTAL);
                if (p != null && !StringUtils.isBlank(p.getValor())) {
                    mdto.setTemplate(p.getValor());
                } else {
                    mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_GESTOR_DOCUMENTAL);
                }
                mdto.setSubject(asunto);

                ConfigMailDTO configMail = configMailBusiness.ofCliente(clienteCCBusiness.findById(cliente));

                if (configMail != null) {
                    clienteMailBusiness.inicializarJavaMail(configMail.getConfig(), configMail.getProperties());
                }

                String[] listMail = StringUtils.split(StringUtils.replace(correo, ",", ";"), ";");
                if (listMail != null && listMail.length > 0) {
                    mdto.setMails(new ArrayList<>());
                    EmailValidator emv = EmailValidator.getInstance();
                    for (String sm : listMail) {
                        if (emv.validarMail(sm)) {
                            mdto.getMails().add(sm);
                        }
                    }
                }
                AttachementDTO adjunto = new AttachementDTO();
                adjunto.setName(selected.getName());
                adjunto.setStream(gestionDocumentalCCBusiness.getFile(selected).getStream());
                clienteMailBusiness.sendMail(mdto, param, adjunto);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.GESTOR_DOCUMENTAL_CORREO_ENVIADO)));
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            } catch (BusinessException | RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (MailBusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_SEND_MAIL)));

            }
        }
    }

    public void preparaCambioCliente(ActionEvent evt) {
        selected = (GestionDocumentalCCDTO) evt.getComponent().getAttributes().get("ele");
        if (selected != null) {
            cambiarAbonadoClienteBean.abrir(cliente, null, new CallBackAction() {
                @Override
                public void action() {
                    GestionDocumentalBean.this.cambiarDocumento();
                }
            });
        }
    }

    private void cambiarDocumento() {
        if (cambiarAbonadoClienteBean.getSelected() != null && cambiarAbonadoClienteBean.getSelected().getCliente() != null
                && cambiarAbonadoClienteBean.getSelected().getCliente().getId() != null
                && !cambiarAbonadoClienteBean.getSelected().getCliente().getId().equals(cliente.getId())) {
            try {
                GestionDocumentalCCDTO update = new GestionDocumentalCCDTO();
                update.setId(selected.getId());
                update.setCodCliente(cambiarAbonadoClienteBean.getSelected().getCliente().getId());
                gestionDocumentalCCBusiness.cambioCliente(update);
                list.remove(selected);
            } catch (BusinessException e) {
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    private ClienteCCDTO processRequest() {
        String sid = null;
        ClienteCCDTO cliente = null;

        codAbonado = null;

        sid = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                codAbonado = Long.parseLong(sid);
            } catch (Exception ex) {
                codAbonado = null;
            }
        }

        sid = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            try {
                cliente = new ClienteCCDTO();
                cliente.setId(Long.parseLong(sid));
            } catch (Exception ex) {
                cliente = null;
            }
        }

        return cliente;
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public void handleFileUpload(FileUploadEvent event) {
        file = event.getFile();
    }

    public void handleDownload(ActionEvent e) {
        fileDownload = gestionDocumentalCCBusiness.getFile((GestionDocumentalCCDTO) e.getComponent().getAttributes().get("dto"));
    }

    /**
     * @return the gestionDocumentalCCBusiness
     */
    public IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    /**
     * @param gestionDocumentalCCBusiness
     *            the gestionDocumentalCCBusiness to set
     */
    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    /**
     * @return the list
     */
    public List<GestionDocumentalCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<GestionDocumentalCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the dto
     */
    public GestionDocumentalCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(GestionDocumentalCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the selected
     */
    public GestionDocumentalCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(GestionDocumentalCCDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    /**
     * @return the comboTipos
     */
    public List<String> getComboTipos() {
        return comboTipos;
    }

    /**
     * @param comboTipos
     *            the comboTipos to set
     */
    public void setComboTipos(List<String> comboTipos) {
        this.comboTipos = comboTipos;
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
     * @return the bloqueado
     */
    public boolean isBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

    /**
     * @return the cambiarAbonadoClienteBean
     */
    public final CambiarAbonadoClienteBean getCambiarAbonadoClienteBean() {
        return cambiarAbonadoClienteBean;
    }

    /**
     * @param cambiarAbonadoClienteBean
     *            the cambiarAbonadoClienteBean to set
     */
    public final void setCambiarAbonadoClienteBean(CambiarAbonadoClienteBean cambiarAbonadoClienteBean) {
        this.cambiarAbonadoClienteBean = cambiarAbonadoClienteBean;
    }

    public boolean isEnvioCorreo() {
        return envioCorreo;
    }

    public void setEnvioCorreo(boolean envioCorreo) {
        this.envioCorreo = envioCorreo;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    public StreamedContent getFileDownload() {
        return fileDownload;
    }

    public void setFileDownload(StreamedContent fileDownload) {
        this.fileDownload = fileDownload;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setConfigMailBusiness(IConfigMailBusiness configMailBusiness) {
        this.configMailBusiness = configMailBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

}
