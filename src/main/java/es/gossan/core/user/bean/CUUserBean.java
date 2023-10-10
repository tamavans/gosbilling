package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.authority.AuthorityUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesUsuariosSPDTO;
import es.gossan.gosbilling.servicios.usuario.business.IRespaldoUsuariosBusiness;
import es.gossan.gosbilling.servicios.usuario.dto.UsuarioUSDTO;

/**
 * 
 * Create update user.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CUUserBean extends BasicBean {

    private static final String GOSSAN_USERNAME = "GOSSAN";

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5162190060483592405L;

    private static final Logger logger = Logger.getLogger(CUUserBean.class);

    /**
     * business
     */
    private IAsignacionesSPBusiness asignacionesSPBusiness;

    private IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;

    private IRespaldoUsuariosBusiness respaldoUsuariosBusiness;
    private IParamGSBusiness paramGSBusiness;

    /**
     * dao gossanUserDetailsManager
     */
    private GossanUserDetailsManager gossanUserDetailsManager;

    /**
     * dto con los datos del usuario.
     */
    private UserNodeData dto;

    /**
     * Usuario a modificar
     */
    private GosUser gosUser = null;

    /**
     * Indica el modo de la pantalla, si es false estamos en alta en otro caso modificación
     */
    private boolean mode = false;

    private String passd = "";

    private List<String> selectedAsig;
    private List<SelectItem> asignaciones;
    private Integer tipoAsignacion;

    private boolean appDataBase = false;

    private List<SelectItem> datasources = new ArrayList<>();

    /**
     * CUUser
     */
    public CUUserBean() {
        // No hacemos nada
    }

    /**
     * Metodo que inicializa el bean.
     */
    public void init() {
        try {
            GosUser userlogin = JSFUtils.instance.getUser();

            if (userlogin == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No existe usuario identificado");
            }

            tipoAsignacion = 0;
            selectedAsig = null;
            asignaciones = null;

            dto = new UserNodeData();

            String name = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.USUARIO_APP_DATA);
            appDataBase = false;
            if (param != null && "1".equals(param.getValor())) {
                appDataBase = true;
            }

            if (StringUtils.isBlank(name) || !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.ALTA.name().toLowerCase()))) {
                dto.setEnable(true);
            } else {
                gosUser = gossanUserDetailsManager.findUserByUserName(name);

                // comprobamos q no se editen otros perfiles salvo que sea el usaurio gossan.
                if (!StringUtils.equalsIgnoreCase(userlogin.getUsername(), GOSSAN_USERNAME)
                        && !StringUtils.equalsIgnoreCase(gosUser.getSessionProfile().name(), userlogin.getSessionProfile().name())) {
                    dto = null;
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
                }

                // comprobamos que no se edite a gossan salvo que userlogin sea gossan.
                if (StringUtils.equalsIgnoreCase(gosUser.getUsername(), GOSSAN_USERNAME)
                        && !StringUtils.equalsIgnoreCase(userlogin.getUsername(), GOSSAN_USERNAME)) {
                    dto = null;
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
                }

                dto.setAccess(gosUser.getSessionProfile().name());
                dto.setEnable(gosUser.isEnabled());
                dto.setName(gosUser.getUsername());
                dto.setPersonalName(gosUser.getPersonalName());
                dto.setAuthAzureActiveDirectory(gosUser.getAuthAzureActiveDirectory());
                passd = gosUser.getPassword();
                mode = true;

                // recuperamos los asignados si fuera necesario
                List<AsignacionesSPDTO> elist = null;
                elist = asignacionesSPBusiness.find(new AsignacionesSPDTO());
                if (elist != null && !elist.isEmpty()) {
                    asignaciones = new ArrayList<>();
                    selectedAsig = new ArrayList<>();
                    tipoAsignacion = 2;
                    for (AsignacionesSPDTO item : elist) {
                        asignaciones.add(new SelectItem(item.getId(), item.getName()));
                    }

                    List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness.find(new AsignacionesUsuariosSPDTO(null, dto.getName()));
                    if (asigusu != null && !asigusu.isEmpty()) {
                        for (AsignacionesUsuariosSPDTO item : asigusu) {
                            selectedAsig.add(String.valueOf(item.getAsignacion().getId()));
                        }
                    }
                }

            }

            if (asignaciones == null) {
                List<AsignacionesSPDTO> elist = null;
                elist = asignacionesSPBusiness.find(new AsignacionesSPDTO());
                asignaciones = new ArrayList<>();
                if (elist != null && !elist.isEmpty()) {

                    for (AsignacionesSPDTO item : elist) {
                        // El problema de SelectItem y el objeto clave!! selectItem usa object por lo que puede ser cualquier objeto pero al
                        // transformar devuelve un String, por eso forzmos a usar Strign
                        asignaciones.add(new SelectItem(String.valueOf(item.getId()), item.getName()));
                    }
                }
            }

            // Ordenamos
            if (asignaciones != null && !asignaciones.isEmpty()) {
                Collections.sort(asignaciones, new Comparator<SelectItem>() {

                    @Override
                    public int compare(SelectItem o1, SelectItem o2) {
                        if (o1 == o2) {
                            return 0;
                        } else {
                            if (o1 != null && o1.getLabel() != null) {
                                if (o2 != null && o2.getLabel() != null) {
                                    return StringUtils.upperCase(o1.getLabel()).compareTo(StringUtils.upperCase(o2.getLabel()));
                                } else {
                                    return -1;
                                }
                            } else {
                                return 1;
                            }
                        }

                    }

                });
            }

            datasources = new ArrayList<>();

            if (StringUtils.equalsIgnoreCase(GOSSAN_USERNAME, userlogin.getUsername())) {
                for (SessionProfileEnum profile : SessionProfileEnum.values()) {
                    if (profile.isActive()) {
                        datasources.add(new SelectItem(profile.name(), profile.name().toLowerCase()));
                    }
                }

            } else {
                datasources.add(new SelectItem(userlogin.getSessionProfile().name(), userlogin.getSessionProfile().name().toLowerCase()));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

        if (selectedAsig == null) {
            selectedAsig = new ArrayList<>();
        }

    }

    /**
     * Crea un usuario en el sistema
     */
    public String save() {
        String outcome = null;
        if (validate()) {
            if (this.gossanUserDetailsManager.userExists(this.dto.getName())) {

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_USER_EXIST)));
            } else {
                GosUser gosUserCreate = new GosUser(dto.getName(), dto.getPasswd(), dto.getEnable(), true, true, true, AuthorityUtils.NO_AUTHORITIES);

                gosUserCreate.setSessionProfile(SessionProfileEnum.inverse(dto.getAccess()));
                gosUserCreate.setPersonalName(dto.getPersonalName());
                gosUserCreate.setAuthAzureActiveDirectory(dto.getAuthAzureActiveDirectory());

                gossanUserDetailsManager.createUser(gosUserCreate);

                gestionarAsignaciones();

                if (appDataBase) {
                    respaldoUsuariosBusiness.save(new UsuarioUSDTO(dto.getName(), dto.getPasswd()));
                }

                FacesContext.getCurrentInstance().addMessage("messages", new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));

                outcome = JSFOutCome.MANAGER.name();
            }
        }
        return outcome;
    }

    /**
     * Actualiza el usuario
     */
    public String update() {
        String outcome = null;

        if (StringUtils.isBlank(dto.getPasswd()) && StringUtils.isBlank(dto.getRepasswd())) {
            dto.setPasswd(passd);
            dto.setRepasswd(passd);
        }
        if (validate()) {
            GosUser gosUserUpdate = new GosUser(dto.getName(), dto.getPasswd(), dto.getEnable(), true, true, true, gosUser.getAuthorities());

            gosUserUpdate.setSessionProfile(SessionProfileEnum.inverse(dto.getAccess()));
            gosUserUpdate.setPersonalName(dto.getPersonalName());
            gosUserUpdate.setAuthAzureActiveDirectory(dto.getAuthAzureActiveDirectory());

            gossanUserDetailsManager.updateExtendsUser(gosUserUpdate);

            if (appDataBase) {
                respaldoUsuariosBusiness.save(new UsuarioUSDTO(dto.getName(), dto.getPasswd()));
            }

            gestionarAsignaciones();
            FacesContext.getCurrentInstance().addMessage("messages", new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
            outcome = JSFOutCome.MANAGER.name();
        }
        return outcome;
    }

    /**
     * 
     */
    private void gestionarAsignaciones() {
        if (tipoAsignacion != null) {
            try {
                AsignacionesSPDTO crear = null;
                switch (tipoAsignacion) {
                    case 2:
                        // actualizamos
                        List<AsignacionesUsuariosSPDTO> originales = asignacionesUsuariosSPBusiness
                                .find(new AsignacionesUsuariosSPDTO(null, dto.getName()));

                        // 1 eliminamos los que no están
                        if (originales != null && !originales.isEmpty()) {
                            boolean encontrado = false;
                            for (AsignacionesUsuariosSPDTO item : originales) {
                                encontrado = false;
                                if (selectedAsig != null && !selectedAsig.isEmpty()) {
                                    for (String sid : selectedAsig) {
                                        if (item.getAsignacion().getId().longValue() == Long.parseLong(sid)) {
                                            encontrado = true;
                                            break;
                                        }
                                    }
                                }
                                if (!encontrado) {
                                    asignacionesUsuariosSPBusiness.delete(item);
                                }
                            }
                        }

                        // 2 añadimos los que falten
                        if (selectedAsig != null && !selectedAsig.isEmpty()) {
                            boolean encontrado = false;
                            long id = 0;
                            for (String sid : selectedAsig) {
                                encontrado = false;
                                id = Long.parseLong(sid);
                                if (originales != null && !originales.isEmpty()) {
                                    for (AsignacionesUsuariosSPDTO item : originales) {
                                        if (item.getAsignacion().getId().longValue() == id) {
                                            encontrado = true;
                                            break;
                                        }
                                    }
                                }
                                if (!encontrado) {
                                    asignacionesUsuariosSPBusiness.create(new AsignacionesUsuariosSPDTO(new AsignacionesSPDTO(id), dto.getName()));
                                }
                            }
                        }
                        break;
                    case 1:
                        // creamos el nuevo registro
                        crear = new AsignacionesSPDTO();
                        crear.setName(dto.getName());
                        asignacionesSPBusiness.create(crear);
                        asignacionesUsuariosSPBusiness.create(new AsignacionesUsuariosSPDTO(crear, dto.getName()));
                        break;

                    case 0:
                        // si estamos en edición borramos
                        if (mode) {
                            List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness
                                    .find(new AsignacionesUsuariosSPDTO(null, dto.getName()));
                            if (asigusu != null && !asigusu.isEmpty()) {
                                for (AsignacionesUsuariosSPDTO item : asigusu) {
                                    asignacionesUsuariosSPBusiness.delete(item);
                                }
                            }
                        }
                        break;
                    default:
                        break;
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
    }

    /**
     * valida dto
     * 
     * @return true si es valido, false en caso contrario.
     */
    private boolean validate() {
        boolean valid = true;
        FacesMessage msg;

        if (StringUtils.isBlank(dto.getName()) || !dto.getName().matches("[\\d\\w\\.@-]+")) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_NAME));
            FacesContext.getCurrentInstance().addMessage(null, msg);

        }

        if (StringUtils.isBlank(dto.getAccess())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_DATA_SOURCE));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (StringUtils.isBlank(dto.getPersonalName())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_PERSONAL_NAME));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (dto.getEnable() == null) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_ENABLE));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (valid) {
            valid = validPasswd();
        }

        return valid;
    }

    /**
     * Valida la contraseña.
     * 
     * @return true si es valido, false en caso contrario.
     */
    private boolean validPasswd() {
        boolean valid = true;
        FacesMessage msg;

        if (StringUtils.isBlank(dto.getPasswd())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_PASS));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (valid && !StringUtils.equals(dto.getPasswd(), dto.getRepasswd())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_REPASS));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        return valid;
    }

    /**
     * @return the dto
     */
    public UserNodeData getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(UserNodeData dto) {
        this.dto = dto;
    }

    /**
     * @return the gossanUserDetailsManager
     */
    public GossanUserDetailsManager getGossanUserDetailsManager() {
        return gossanUserDetailsManager;
    }

    /**
     * @param gossanUserDetailsManager
     *            the gossanUserDetailsManager to set
     */
    public void setGossanUserDetailsManager(GossanUserDetailsManager gossanUserDetailsManager) {
        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

    /**
     * @return the gosUser
     */
    public GosUser getGosUser() {
        return gosUser;
    }

    /**
     * @return the mode
     */
    public boolean isMode() {
        return mode;
    }

    /**
     * @param mode
     *            the mode to set
     */
    public void setMode(boolean mode) {
        this.mode = mode;
    }

    /**
     * @return the selectedAsig
     */
    public List<String> getSelectedAsig() {
        return selectedAsig;
    }

    /**
     * @param selectedAsig
     *            the selectedAsig to set
     */
    public void setSelectedAsig(List<String> selectedAsig) {
        this.selectedAsig = selectedAsig;
    }

    /**
     * @return the asignaciones
     */
    public List<SelectItem> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public void setAsignaciones(List<SelectItem> asignaciones) {
        this.asignaciones = asignaciones;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    /**
     * @return the tipoAsignacion
     */
    public Integer getTipoAsignacion() {
        return tipoAsignacion;
    }

    /**
     * @param tipoAsignacion
     *            the tipoAsignacion to set
     */
    public void setTipoAsignacion(Integer tipoAsignacion) {
        this.tipoAsignacion = tipoAsignacion;
    }

    /**
     * @return the asignacionesUsuariosSPBusiness
     */
    public IAsignacionesUsuariosSPBusiness getAsignacionesUsuariosSPBusiness() {
        return asignacionesUsuariosSPBusiness;
    }

    /**
     * @param asignacionesUsuariosSPBusiness
     *            the asignacionesUsuariosSPBusiness to set
     */
    public void setAsignacionesUsuariosSPBusiness(IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness) {
        this.asignacionesUsuariosSPBusiness = asignacionesUsuariosSPBusiness;
    }

    /**
     * @return the datasources
     */
    public List<SelectItem> getDatasources() {
        return datasources;
    }

    /**
     * @param datasources
     *            the datasources to set
     */
    public void setDatasources(List<SelectItem> datasources) {
        this.datasources = datasources;
    }

    /**
     * @return the respaldoUsuariosBusiness
     */
    public final IRespaldoUsuariosBusiness getRespaldoUsuariosBusiness() {
        return respaldoUsuariosBusiness;
    }

    /**
     * @param respaldoUsuariosBusiness
     *            the respaldoUsuariosBusiness to set
     */
    public final void setRespaldoUsuariosBusiness(IRespaldoUsuariosBusiness respaldoUsuariosBusiness) {
        this.respaldoUsuariosBusiness = respaldoUsuariosBusiness;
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

}
