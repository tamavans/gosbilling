/**
 * 
 */
package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

public class AuthorityUserBean extends BasicBean {

    private static final long serialVersionUID = -4699949826800435440L;
    private static final Logger logger = Logger.getLogger(AuthorityUserBean.class);

    private static final String TYPE_PERM = "perm";
    private static final String TYPE_GROUP = "group";
    private static final String GOSSAN_USERNAME = "GOSSAN";
    private TreeNode root;
    private TreeNode element;
    private GossanUserDetailsManager gossanUserDetailsManager;

    private GosUserDTO gosUser = null; // Usuario a modificar
    GosUserDTO userlogin = null;
    private List<String> groups; // Listado de grupos disponibles.
    private List<String> authorization; // Listado de autorizaciones
    private List<SelectItem> groupsUser; // Listado de grupos disponibles no asignados al usuario
    private List<SelectItem> authorizationUser;
    private String groupSelected;
    private String authoSelected;

    private String descripcion;

    private boolean userLoggedIsSystemUser;
    private boolean userLoggedIsGossanUser;
    private boolean canEditUser = true;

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

            findUserforEdition(name);

            userLoggedIsSystemUser = gosUser.isSystemUser();
            userLoggedIsGossanUser = StringUtils.equalsIgnoreCase(gosUser.getUsername(), GOSSAN_USERNAME);
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    private void findUserforEdition(String name) throws RuleException {
        try {
            gosUser = this.gossanUserDetailsManager.findUserByUserName(name);

            if (checkIfUserCanBeEdited()) {
                refresh(this.gossanUserDetailsManager.findUser(new UserNodeData(gosUser.getUsername(), gosUser.isEnabled(), null)));
                initCombos();
            } else {
                canEditUser = false;
                logger.debug(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.UPDATE_USER_PERMISSION_DENIED));
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.UPDATE_USER_PERMISSION_DENIED));
            }
        } catch (UsernameNotFoundException e) {
            gosUser = null;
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

    /**
     * Persiste la información en bbdd. Asigna al usuario un grupo y/o autorización. <errores> - no ha seleccionado nada. - ya tiene asignado el
     * permiso. - ya tiene asignado el grupo.
     */
    public void save() {
        if (StringUtils.isBlank(authoSelected) && StringUtils.isBlank(groupSelected)) {
            // Debe informar algún campo
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AUTH_VAL_PERM_GROUP)));

        } else {
            if (!StringUtils.isBlank(authoSelected)) {
                this.gossanUserDetailsManager.addAutorization(gosUser.getUsername(), authoSelected);
            }

            if (!StringUtils.isBlank(groupSelected)) {
                this.gossanUserDetailsManager.addUserToGroup(gosUser.getUsername(), groupSelected);
            }

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
            // reiniciamos el arbol de permisos
            this.refresh(this.gossanUserDetailsManager.findUser(new UserNodeData(gosUser.getUsername(), gosUser.isEnabled(), null)));
        }

        filtrarPermisosGruposUsuario();
        authoSelected = null;
        descripcion = null;
        groupSelected = null;
    }

    public void handleAuthority() {
        descripcion = "";
        if (!StringUtils.isBlank(authoSelected)) {
            for (GosPermisosEnum item : GosPermisosEnum.values()) {
                if (StringUtils.equalsIgnoreCase(item.name(), authoSelected)) {
                    descripcion = item.getDescripcion();
                    break;
                }
            }
        }
    }

    public void delete() {

        if (StringUtils.equals(TYPE_GROUP, element.getType())) {
            this.gossanUserDetailsManager.removeUserFromGroup(this.gosUser.getUsername(), (String) element.getData());
            deleteNode();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
        } else {
            if (StringUtils.equals(TYPE_PERM, element.getType())) {
                this.gossanUserDetailsManager.removeUserFromAutorization(this.gosUser.getUsername(), (String) element.getData());
                deleteNode();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
            }
        }
        filtrarPermisosGruposUsuario();
    }

    /**
     * borra el nodo seleccionado.
     */
    private void deleteNode() {
        element.getChildren().clear();
        element.getParent().getChildren().remove(element);
        element.setParent(null);
        element = null;
    }

    /**
     * refresca el arbol de permisos
     */
    private void refresh(List<UserNodeData> list) {
        TreeNode userNode = null;
        TreeNode group = null;
        TreeNode aux = null;

        HashMap<String, TreeNode> grupos = new HashMap<>();

        root = new DefaultTreeNode("root", null);
        userNode = new DefaultTreeNode("user", gosUser.getUsername() + " (" + gosUser.getPersonalName() + ")", root);
        userNode.setExpanded(true);
        userNode.setSelectable(false);

        if (list != null && !list.isEmpty()) {
            for (UserNodeData item : list) {

                if (StringUtils.equalsIgnoreCase(gosUser.getUsername(), item.getName())) {
                    // comprobamos si es un grupo o si es una autorización simple.
                    // si es grupo comprobar si existe
                    if (StringUtils.isBlank(item.getGroupName())) {
                        if (!StringUtils.isBlank(item.getPerm())) {
                            // Creamos el nodo hoja autorización
                            new DefaultTreeNode(TYPE_PERM, item.getPerm(), userNode);
                        }
                    } else {
                        // Se añade el grupo.
                        if (grupos.containsKey(item.getGroupName())) {
                            group = grupos.get(item.getGroupName());
                        } else {
                            // Sub-nodos
                            group = new DefaultTreeNode(TYPE_GROUP, item.getGroupName(), userNode);
                            group.setExpanded(true);
                            grupos.put(item.getGroupName(), group);
                        }

                        // añadir las autorizaciones del grupo.
                        aux = new DefaultTreeNode(TYPE_PERM, item.getPerm(), group);
                        aux.setSelectable(false);
                    }
                }
            }
        }
    }

    public String back() {
        return JSFOutCome.MANAGER.name();
    }

    private void initCombos() {
        List<String> elist = this.gossanUserDetailsManager.findAllGroups();
        groups = new ArrayList<>();
        authorization = new ArrayList<>();
        // inicializar grupos
        if (elist != null && !elist.isEmpty()) {
            for (String item : elist) {
                groups.add(item);
            }
        }

        Comparator<GosPermisosEnum> comp = new Comparator<GosPermisosEnum>() {

            @Override
            public int compare(GosPermisosEnum o1, GosPermisosEnum o2) {
                if (o1 == o2) {
                    return 0;
                }
                if (o1 != null && o2 == null) {
                    return 1;
                }
                if (o1 == null && o2 != null) {
                    return -1;
                }
                return o1.name().compareTo(o2.name());
            }
        };
        GosPermisosEnum[] list = GosPermisosEnum.values();
        Arrays.sort(list, comp);

        for (GosPermisosEnum item : list) {
            authorization.add(item.name());
        }
        filtrarPermisosGruposUsuario();
    }

    private void filtrarPermisosGruposUsuario() {
        authorizationUser = new ArrayList<>();
        groupsUser = new ArrayList<>();

        List<String> lgrp = new ArrayList<>();
        List<String> laut = new ArrayList<>();

        for (TreeNode n : root.getChildren().get(0).getChildren()) {
            if (TYPE_GROUP.equalsIgnoreCase(n.getType())) {
                lgrp.add((String) n.getData());
                for (TreeNode tn : n.getChildren()) {
                    laut.add((String) tn.getData());
                }
            } else {
                laut.add((String) n.getData());
            }
        }

        for (String ele : groups) {
            if (!lgrp.contains(ele)) {
                groupsUser.add(new SelectItem(ele, ele));
            }
        }

        for (String ele : authorization) {
            if (!laut.contains(ele)) {
                authorizationUser.add(new SelectItem(ele, ele));
            }
        }

    }

    public TreeNode getRoot() {
        return root;
    }

    public void setRoot(TreeNode root) {
        this.root = root;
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

    public TreeNode getElement() {
        return element;
    }

    public void setElement(TreeNode element) {
        this.element = element;
    }

    public String getGroupSelected() {
        return groupSelected;
    }

    public void setGroupSelected(String groupSelected) {
        this.groupSelected = groupSelected;
    }

    public String getAuthoSelected() {
        return authoSelected;
    }

    public void setAuthoSelected(String authoSelected) {
        this.authoSelected = authoSelected;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<SelectItem> getGroupsUser() {
        return groupsUser;
    }

    public void setGroupsUser(List<SelectItem> groupsUser) {
        this.groupsUser = groupsUser;
    }

    public List<SelectItem> getAuthorizationUser() {
        return authorizationUser;
    }

    public void setAuthorizationUser(List<SelectItem> authorizationUser) {
        this.authorizationUser = authorizationUser;
    }

    public final boolean getCanEditUser() {
        return canEditUser;
    }
}
