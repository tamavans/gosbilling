/**
 * 
 */
package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

/**
 * 
 * Gestiona la asignación de permisos al usuario seleccioando.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class AuthorityUserBean extends BasicBean {

    private static final String TYPE_PERM = "perm";
    private static final String TYPE_GROUP = "group";

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4699949826800435440L;
    /**
     * Arbol de permisos
     */
    private TreeNode root;

    /**
     * Elemento seleccionado
     */
    private TreeNode element;

    /**
     * dao gossanUserDetailsManager
     */
    private GossanUserDetailsManager gossanUserDetailsManager;

    /**
     * usuario logado
     */
    private GosUser gosUser = null;

    /**
     * Listado de grupos disponibles.
     */
    private List<String> groups;

    /**
     * Listado de autorizaciones
     */
    private List<String> authorization;

    /**
     * Listado de grupos disponibles no asignados al usuario
     */
    private List<SelectItem> groupsUser;

    /**
     * Listado de autorizaciones no asignados al usuario
     */
    private List<SelectItem> authorizationUser;

    /**
     * Grupo seleccionado.
     */
    private String groupSelected;

    /**
     * Autorización seleccionado.
     */
    private String authoSelected;

    private String descripcion;

    @Override
    public void init() {
        String name = JSFUtils.instance.getParameter(AttributeEnum.NAME.name().toLowerCase());

        if (!StringUtils.isBlank(name)) {
            gosUser = (GosUser) this.gossanUserDetailsManager.findUserByUserName(name);
            refresh(this.gossanUserDetailsManager.findUser(new UserNodeData(gosUser.getUsername(), gosUser.isEnabled(), null)));
            initCombos();
        }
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

        HashMap<String, TreeNode> grupos = new HashMap<String, TreeNode>();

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

    /**
     * Inicializa los combos para la selección de permisos y grupos.
     */
    private void initCombos() {
        List<String> elist = this.gossanUserDetailsManager.findAllGroups();
        groups = new ArrayList<String>();
        authorization = new ArrayList<String>();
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
        //
        // // inicializar autorizaciones
        // elist = this.gossanUserDetailsManager.findAllAuthorization();
        // if (elist != null && !elist.isEmpty()) {
        // for (String item : elist) {
        // authorization.add(new SelectItem(item, item));
        // }
        // }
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

    /**
     * @return the root
     */
    public TreeNode getRoot() {
        return root;
    }

    /**
     * @param root
     *            the root to set
     */
    public void setRoot(TreeNode root) {
        this.root = root;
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
     * @return the element
     */
    public TreeNode getElement() {
        return element;
    }

    /**
     * @param element
     *            the element to set
     */
    public void setElement(TreeNode element) {
        this.element = element;
    }

    /**
     * @return the groupSelected
     */
    public String getGroupSelected() {
        return groupSelected;
    }

    /**
     * @param groupSelected
     *            the groupSelected to set
     */
    public void setGroupSelected(String groupSelected) {
        this.groupSelected = groupSelected;
    }

    /**
     * @return the authoSelected
     */
    public String getAuthoSelected() {
        return authoSelected;
    }

    /**
     * @param authoSelected
     *            the authoSelected to set
     */
    public void setAuthoSelected(String authoSelected) {
        this.authoSelected = authoSelected;
    }

    /**
     * @return the descripcion
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * @param descripcion
     *            the descripcion to set
     */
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

}
