package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.ConnectionProfileEnum;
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
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class CUUserBean extends BasicBean {

    private static final long serialVersionUID = 5162190060483592405L;
    private static final Logger logger = Logger.getLogger(CUUserBean.class);

    private static final String GOSSAN_USERNAME = "GOSSAN";

    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;
    private IRespaldoUsuariosBusiness respaldoUsuariosBusiness;
    private IParamGSBusiness paramGSBusiness;

    private GossanUserDetailsManager gossanUserDetailsManager;

    private UserNodeData dto = null;
    private GosUserDTO gosUser = null; // Usuario a modificar
    GosUserDTO userlogin = null;
    private boolean mode = true; // Indica el modo de la pantalla, si es false estamos en alta en otro caso modificación
    private String passd = "";

    private List<String> selectedAsig = null;
    private List<SelectItem> asignaciones = null;
    private Integer tipoAsignacion = 0;

    private boolean appDataBase = false;

    private List<SelectItem> datasources = new ArrayList<>();

    private boolean userLoggedIsSystemUser;
    private boolean userLoggedIsGossanUser;
    private boolean canEditUser = true;

    public CUUserBean() {
        // No hacemos nada
    }

    @Override
    public void init() {
        try {
            userlogin = JSFUtils.instance.getUser();

            if (userlogin == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No existe usuario identificado");
            }

            userLoggedIsSystemUser = userlogin.isSystemUser();
            userLoggedIsGossanUser = StringUtils.equalsIgnoreCase(userlogin.getUsername(), GOSSAN_USERNAME);

            String name = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.USUARIO_APP_DATA);
            appDataBase = false;
            if (param != null && "1".equals(param.getValor())) {
                appDataBase = true;
            }

            if (StringUtils.isBlank(name) || !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.ALTA.name().toLowerCase()))) {
                dto = new UserNodeData();
                dto.setEnable(true);
                mode = false;
            } else {
                findUserforEdition(name);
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
                for (ConnectionProfileEnum profile : ConnectionProfileEnum.values()) {
                    if (profile.isActive()) {
                        datasources.add(new SelectItem(profile.name(), profile.name().toLowerCase()));
                    }
                }

            } else {
                datasources.add(new SelectItem(userlogin.getConnectionProfile().name(), userlogin.getConnectionProfile().name().toLowerCase()));
            }
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }

        if (selectedAsig == null) {
            selectedAsig = new ArrayList<>();
        }

    }

    private void findUserforEdition(String name) throws BusinessException, RuleException {
        try {
            gosUser = gossanUserDetailsManager.findUserByUserName(name);

            if (checkIfUserCanBeEdited()) {
                setUserDataForEdition();
            } else {
                dto = null;
                canEditUser = false;
                logger.debug(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.UPDATE_USER_PERMISSION_DENIED));
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.UPDATE_USER_PERMISSION_DENIED));
            }
        } catch (UsernameNotFoundException e) {
            logger.debug(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }
    }

    private boolean checkIfUserCanBeEdited() {
        boolean userEditedIsSystemUser = gosUser.isSystemUser();
        boolean userEditedIsGossanUser = StringUtils.equalsIgnoreCase(gosUser.getUsername(), GOSSAN_USERNAME);
        boolean userEditedIsSameAsSessionUser = StringUtils.equalsIgnoreCase(gosUser.getUsername(), userlogin.getUsername());
        boolean userEditedProfileIsSameAsSessionUserProfile = StringUtils.equalsIgnoreCase(gosUser.getConnectionProfile().name(),
                userlogin.getConnectionProfile().name());

        // Solo el usuario gossan puede editar usuarios de otros perfiles
        if (!userLoggedIsGossanUser && !userEditedProfileIsSameAsSessionUserProfile) {
            return false;
        }
        // Solo el usuario gossan puede editarse a sí mismo
        if (!userLoggedIsGossanUser && userEditedIsGossanUser) {
            return false;
        }
        // Solo el usuario gossan puede editar usuarios de sistema
        if (!userLoggedIsGossanUser && userEditedIsSystemUser) {
            return false;
        }
        // Solo los usuarios que no sean de sistemas pueden editarse a sí mismos excepto Gossan
        if (!userLoggedIsGossanUser && userLoggedIsSystemUser && userEditedIsSameAsSessionUser) {
            return false;
        }
        return true;
    }

    private void setUserDataForEdition() throws BusinessException, RuleException {
        dto = new UserNodeData();
        dto.setAccess(gosUser.getConnectionProfile().name());
        dto.setEnable(gosUser.isEnabled());
        dto.setName(gosUser.getUsername());
        dto.setPersonalName(gosUser.getPersonalName());
        dto.setAuthAzureActiveDirectory(gosUser.isAuthAzureActiveDirectory());
        dto.setSystemUser(gosUser.isSystemUser());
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

    public String save() {
        String outcome = null;
        try {
            if (validate()) {
                if (this.gossanUserDetailsManager.userExists(this.dto.getName())) {

                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_USER_EXIST)));
                } else {
                    GosUserDTO gosUserCreate = new GosUserDTO(dto.getName(), //
                            dto.getPasswd(), //
                            dto.getEnable(), //
                            true, //
                            true, //
                            true, AuthorityUtils.NO_AUTHORITIES, ConnectionProfileEnum.inverse(dto.getAccess()), //
                            dto.getPersonalName());

                    gosUserCreate.setAuthAzureActiveDirectory(dto.getAuthAzureActiveDirectory());
                    gosUserCreate.setSystemUser(dto.isSystemUser());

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
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof BusinessException be) {
                setFacesMessageManagerException(be, logger);
            } else if (e.getCause() instanceof RuleException re) {
                setFacesMessageManagerException(re, logger);
            } else {
                setFacesMessageManagerException(e, logger);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
        return outcome;
    }

    public String update() {
        String outcome = null;
        try {
            if (StringUtils.isBlank(dto.getPasswd()) && StringUtils.isBlank(dto.getRepasswd())) {
                dto.setPasswd(passd);
                dto.setRepasswd(passd);
            }
            if (validate()) {
                GosUserDTO gosUserUpdate = new GosUserDTO(dto.getName(), //
                        dto.getPasswd(), //
                        dto.getEnable(), //
                        true, //
                        true, //
                        true, //
                        gosUser.getAuthorities(), //
                        ConnectionProfileEnum.inverse(dto.getAccess()), //
                        dto.getPersonalName());

                gosUserUpdate.setAuthAzureActiveDirectory(dto.getAuthAzureActiveDirectory());
                gosUserUpdate.setSystemUser(dto.isSystemUser());

                gossanUserDetailsManager.updateExtendsUser(gosUserUpdate);

                if (appDataBase) {
                    respaldoUsuariosBusiness.save(new UsuarioUSDTO(dto.getName(), dto.getPasswd()));
                }

                gestionarAsignaciones();
                FacesContext.getCurrentInstance().addMessage("messages", new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
                outcome = JSFOutCome.MANAGER.name();
            }
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof BusinessException be) {
                setFacesMessageManagerException(be, logger);
            } else if (e.getCause() instanceof RuleException re) {
                setFacesMessageManagerException(re, logger);
            } else {
                setFacesMessageManagerException(e, logger);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
        return outcome;
    }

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
            } catch (Exception e) {
                setFacesMessageManagerException(e, logger);
            }
        }
    }

    private boolean validate() {
        boolean valid = true;
        FacesMessage msg;

        if (StringUtils.isBlank(dto.getName())) {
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

        if (dto.getEnable() == null) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_ENABLE));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (StringUtils.isBlank(dto.getPasswd())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_PASS));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (!StringUtils.equals(dto.getPasswd(), dto.getRepasswd())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_REPASS));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        return valid;
    }

    public UserNodeData getDto() {
        return dto;
    }

    public void setDto(UserNodeData dto) {
        this.dto = dto;
    }

    public GossanUserDetailsManager getGossanUserDetailsManager() {
        return gossanUserDetailsManager;
    }

    public void setGossanUserDetailsManager(GossanUserDetailsManager gossanUserDetailsManager) {
        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

    public GosUserDTO getGosUser() {
        return gosUser;
    }

    public boolean isMode() {
        return mode;
    }

    public void setMode(boolean mode) {
        this.mode = mode;
    }

    public List<String> getSelectedAsig() {
        return selectedAsig;
    }

    public void setSelectedAsig(List<String> selectedAsig) {
        this.selectedAsig = selectedAsig;
    }

    public List<SelectItem> getAsignaciones() {
        return asignaciones;
    }

    public void setAsignaciones(List<SelectItem> asignaciones) {
        this.asignaciones = asignaciones;
    }

    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public Integer getTipoAsignacion() {
        return tipoAsignacion;
    }

    public void setTipoAsignacion(Integer tipoAsignacion) {
        this.tipoAsignacion = tipoAsignacion;
    }

    public IAsignacionesUsuariosSPBusiness getAsignacionesUsuariosSPBusiness() {
        return asignacionesUsuariosSPBusiness;
    }

    public void setAsignacionesUsuariosSPBusiness(IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness) {
        this.asignacionesUsuariosSPBusiness = asignacionesUsuariosSPBusiness;
    }

    public List<SelectItem> getDatasources() {
        return datasources;
    }

    public void setDatasources(List<SelectItem> datasources) {
        this.datasources = datasources;
    }

    public final IRespaldoUsuariosBusiness getRespaldoUsuariosBusiness() {
        return respaldoUsuariosBusiness;
    }

    public final void setRespaldoUsuariosBusiness(IRespaldoUsuariosBusiness respaldoUsuariosBusiness) {
        this.respaldoUsuariosBusiness = respaldoUsuariosBusiness;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final boolean getCanEditUser() {
        return canEditUser;
    }

    public boolean getUserLoggedIsGossanUser() {
        return userLoggedIsGossanUser;
    }
}
