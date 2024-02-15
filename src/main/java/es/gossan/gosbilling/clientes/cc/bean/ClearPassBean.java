package es.gossan.gosbilling.clientes.cc.bean;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.apache.log4j.Logger;

import es.gossan.clear.pass.integration.FacadeClearPassImpl;
import es.gossan.clear.pass.integration.IFacadeClearPass;
import es.gossan.clear.pass.integration.dto.ClearPassDTO;
import es.gossan.clear.pass.integration.dto.ErrorDTO;
import es.gossan.clear.pass.integration.dto.RequestClearPassDTO;
import es.gossan.clear.pass.rest.exception.RESTClearPassException;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosSClientesDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class ClearPassBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6863958042916158798L;

    private static Logger logger = Logger.getLogger(ClearPassBean.class);

    // negocio
    private IParamGSBusiness paramGSBusiness;
    private IFacadeClearPass facadeClearPass;

    // gui
    private String urlBase;
    private int port;
    private String user;
    private String pass;

    private AbonadosSClientesDTO abonado; // aboando para edicion/ alta
    private ClearPassDTO dto;
    private ClearPassDTO selected;
    private List<ClearPassDTO> vinculables;

    private String userId; // lo usamos para buscar por aproximación
    private boolean visible; // inidica si está abierto el popup de alta edicion
    private boolean alta; // indica si es una operacion de alta o edicion.

    public ClearPassBean() {
    }

    @Override
    public void init() {
        ParamGSDTO param = null;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLEAR_PASS_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlBase = StringUtils.trim(param.getValor());
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLEAR_PASS_PUERTO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    port = Integer.parseInt(StringUtils.trim(param.getValor()));
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLEAR_PASS_USU);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        user = StringUtils.trim(param.getValor());
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLEAR_PASS_PASS);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            pass = StringUtils.trim(param.getValor());
                            facadeClearPass = new FacadeClearPassImpl();

                        }
                    }
                }
            }

        } catch (NumberFormatException e) {
            logger.error(e.getMessage(), e);
            dto = null;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            dto = null;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
        // catch (RuleException e) {
        // dto = null;
        // logger.debug(e.getMessage(), e);
        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        // }
    }

    public void abrirPopup(AbonadosSClientesDTO abonado, boolean alta) {
        this.alta = alta;
        if (abonado != null && abonado.getId() != null && facadeClearPass != null) {
            this.abonado = abonado;
            if (alta) {
                dto = new ClearPassDTO(abonado.getId());
                dto.setEnable(true);
                dto.setRoleName(abonado.getPaquete().getName());
                dto.setCodCliente(abonado.getCliente().getId());
                visible = true;
            } else {
                try {
                    dto = facadeClearPass.obtener(createRequest(abonado));
                    visible = dto != null;
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
                }
            }
        }
    }

    public void cerrar(ActionEvent event) {
        visible = false;
    }

    public void buscarVinculables(ActionEvent evt) {
        RequestClearPassDTO request = null;
        if (facadeClearPass != null && abonado != null) {
            request = createRequest(abonado);
            request.setDto(new ClearPassDTO());
            request.getDto().setUserid(userId);
            request.setTipoFiltro(1);

            try {
                vinculables = facadeClearPass.buscarUsuarios(request);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
            }
        }
    }

    public void vincular(ActionEvent evt) {
        RequestClearPassDTO request = null;
        if (selected != null) {
            selected.setCodAbonado(abonado.getId());
            selected.setCodCliente(abonado.getCliente().getCodCliente());
            request = createRequest(abonado);
            request.setDto(selected);
            try {
                ErrorDTO error = facadeClearPass.modificar(request);
                if (error != null) {
                    logger.error(error.getMessage());
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), error.getMessage()));
                } else {
                    visible = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VINCULADO)));
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FAIL_SELECT)));
        }
    }

    public void guardar(ActionEvent evt) {
        RequestClearPassDTO request = null;

        try {
            if (alta) {
                if (validarAlta()) {
                    request = createRequest(null);
                    request.setListDTO(Arrays.asList(dto));
                    ErrorDTO error = facadeClearPass.crear(request);
                    if (error != null) {
                        logger.error(error.getMessage());
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), error.getMessage()));
                    } else {
                        visible = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_INFO,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS),
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_GUARDADO)));
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                    }
                }
            } else {
                if (validarEditar()) {
                    request = createRequest(null);
                    request.setDto(dto);
                    ErrorDTO error = facadeClearPass.modificar(request);
                    if (error != null) {
                        logger.error(error.getMessage());
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), error.getMessage()));
                    } else {
                        visible = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_INFO,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS),
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_GUARDADO)));
                        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                    }
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage() + (dto != null ? dto.toString() : "DTO NULL"), ex));
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
        }

    }

    public void habilitar(AbonadosSClientesDTO abonado) {
        if (facadeClearPass != null && abonado != null && abonado.isClpExiste()) {

            try {
                ErrorDTO error = facadeClearPass.enable(createRequest(abonado));
                if (error != null) {
                    logger.error(error.getMessage());
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), error.getMessage()));
                } else {
                    abonado.setClpEnable(true);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_HABILITADO)));
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
            }
        }
    }

    public void deshabilitar(AbonadosSClientesDTO abonado) {
        if (facadeClearPass != null && abonado != null && abonado.isClpExiste()) {
            try {
                ErrorDTO error = facadeClearPass.disable(createRequest(abonado));
                if (error != null) {
                    logger.error(error.getMessage());
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), error.getMessage()));
                } else {
                    abonado.setClpEnable(false);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS),
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_DESHABILITADO)));
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
            }
        }
    }

    public void eliminarEndPoint(AbonadosSClientesDTO abonado) {
        if (facadeClearPass != null && abonado != null && abonado.isClpExiste()) {
            try {
                RequestClearPassDTO r = createRequest(null);
                r.getDto().setUserName(StringUtils.trim(StringUtils.replace(abonado.getTxtTerminal(), "PUNTO WIFI", "")));
                ErrorDTO error = facadeClearPass.eliminarEndPoint(r);
                if (error != null) {
                    logger.error(error.getMessage());
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), error.getMessage()));
                } else {
                    abonado.setMostrarEliminarEndPoint(false);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
            }
        }
    }

    public ClearPassDTO obtenerUsuario(AbonadosCCDTO abonado) {
        ClearPassDTO request = null;
        try {
            request = facadeClearPass.obtener(createRequest(abonado));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode()), ex.getMessage()));
        }
        return request;
    }

    private RequestClearPassDTO createRequest(AbonadosCCDTO abonado) {
        RequestClearPassDTO request = new RequestClearPassDTO();
        request.setPort(port);
        request.setUrlBase(urlBase);
        request.setUser(user);
        request.setPass(pass);
        if (abonado != null) {
            request.setDto(new ClearPassDTO(abonado.getId()));
            request.getDto().setCodCliente(abonado.getCliente().getId());
            request.getDto().setRoleName(abonado.getPaquete().getName());
        } else {
            request.setDto(new ClearPassDTO());
        }
        return request;
    }

    private boolean validarEditar() {
        boolean valido = true;
        // validar mac
        if (StringUtils.isBlank(dto.getMac())) {
            valido = false;
            // El campo MAC es obligatorio
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAC_OBL)));
        } else {
            if (!UtilsEnum.instance.validarMAC(dto.getMac())) {
                // La MAC no es válida
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAC_INVL)));
            }
        }
        return valido;
    }

    /**
     * @param valido
     * @return
     */
    private boolean validarAlta() {
        RequestClearPassDTO request = null;
        boolean valido = true;
        // validar mac
        if (StringUtils.isBlank(dto.getMac())) {
            valido = false;
            // El campo MAC es obligatorio
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAC_OBL)));
        } else {
            if (!UtilsEnum.instance.validarMAC(dto.getMac())) {
                // La MAC no es válida
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAC_INVL)));
            }
        }

        // validar usuario
        if (StringUtils.isBlank(dto.getUserName())) {
            // El campo usuario es obligatorio
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_USU_OBL)));
        } else {
            // El campo usuario no es válido, no puede contener caracteres especiales (ni acentos, ni ñ, ....)
            dto.setUserName(StringUtils.trim(dto.getUserName()));
            Pattern p = Pattern.compile("[0-9A-NO-Z_\\.\\s@]+");
            Matcher m = p.matcher(StringUtils.upperCase(dto.getUserName()));
            if (!m.matches()) {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_USU_VAL)));
            } else {
                // comprobar si ya existe en el sistema.
                request = createRequest(null);
                request.getDto().setUserName(dto.getUserName());
                request.setTipoBusqueda(1);
                try {
                    List<ClearPassDTO> userlist = facadeClearPass.buscarUsuarios(request);
                    if (userlist != null && !userlist.isEmpty()) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_USU_EXIST)));
                    }
                } catch (RESTClearPassException e) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode())));
                    valido = false;
                }
            }
        }

        // validar contraseña
        if (StringUtils.isBlank(dto.getPassword())) {
            // El campo usuario es obligatorio
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_PASS)));
        }

        // Validar correo
        if (StringUtils.isBlank(dto.getUserid())) {
            // El campo mail es obligatorio
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAIL_OBL)));
        } else {
            dto.setUserid(StringUtils.trim(dto.getUserid()));
            if (!EmailValidator.getInstance().isValid(dto.getUserid())) {
                // El correo no es válido.
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAIL_VALID)));
            } else {
                // Ya existe una cuenta de usuario con ese correo.
                request = createRequest(null);
                request.getDto().setUserid(dto.getUserid());
                List<ClearPassDTO> userlist;
                try {
                    userlist = facadeClearPass.buscarUsuarios(request);
                    if (userlist != null && !userlist.isEmpty()) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLEARPASS_VALID_MAIL_EXIST)));
                    }
                } catch (RESTClearPassException e) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_CLEARPASS.getCode())));
                    valido = false;
                }
            }
        }
        return valido;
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
     * @return the facadeClearPass
     */
    public IFacadeClearPass getFacadeClearPass() {
        return facadeClearPass;
    }

    /**
     * @param facadeClearPass
     *            the facadeClearPass to set
     */
    public void setFacadeClearPass(IFacadeClearPass facadeClearPass) {
        this.facadeClearPass = facadeClearPass;
    }

    /**
     * @return the port
     */
    public int getPort() {
        return port;
    }

    /**
     * @param port
     *            the port to set
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * @return the pass
     */
    public String getPass() {
        return pass;
    }

    /**
     * @param pass
     *            the pass to set
     */
    public void setPass(String pass) {
        this.pass = pass;
    }

    /**
     * @return the dto
     */
    public ClearPassDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ClearPassDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the selected
     */
    public ClearPassDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(ClearPassDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the vinculables
     */
    public List<ClearPassDTO> getVinculables() {
        return vinculables;
    }

    /**
     * @param vinculables
     *            the vinculables to set
     */
    public void setVinculables(List<ClearPassDTO> vinculables) {
        this.vinculables = vinculables;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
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
     * @return the userId
     */
    public String getUserId() {
        return userId;
    }

    /**
     * @param userId
     *            the userId to set
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

}
