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
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public class GroupManagerBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3927963773924859364L;

    /**
     * dao para acceder a los datos de permisos y grupos.
     */
    private GossanUserDetailsManager gossanUserDetailsManager;

    private static final String TYPE_GROUP = "group";
    private static final String TYPE_PERM = "perm";

    /**
     * Nodo raiz
     */
    private TreeNode root;

    /**
     * elemento seleccionado
     */
    private TreeNode element;

    /**
     * nombre del grupo a crear
     */
    private String nameGroup;

    /**
     * nombre de al autorización a crear.
     */
    private String nameAuthority;

    /**
     * autorización
     */
    private List<SelectItem> allAuthorization;
    private List<SelectItem> authorization;
    private String[] selectedAutorization;

    @Override
    public void init() {
        root = new DefaultTreeNode("root", null);
        refresh(this.gossanUserDetailsManager.findAllGroupsWithAuthorization());
        initCombos();
    }

    /**
     * crea un grupo.
     */
    public void save() {
        if (validateGrp()) {
            // Comprobar que el grupo no exista previamente
            this.gossanUserDetailsManager.createGroup(StringUtils.upperCase(StringUtils.trim(nameGroup)), AuthorityUtils.NO_AUTHORITIES);
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
            nameGroup = null;
            refresh(this.gossanUserDetailsManager.findAllGroupsWithAuthorization());
        }
    }

    /**
     * Añade una autorización al grupo indicado.
     */
    public void addAuthority(ActionEvent event) {
        element = (TreeNode) JSFUtils.instance.getSessionAttribute(AttributeEnum.ELEMENT.name());
        GroupDTO group = (GroupDTO) element.getData();

        if (selectedAutorization != null && selectedAutorization.length > 0) {
            for (String item : selectedAutorization) {
                if (validateAuthority(group.getGroup(), item)) {
                    // Comprobar si existe el permiso ya en el grupo.

                    this.gossanUserDetailsManager.addGroupAuthority(group.getGroup(),
                            AuthorityUtils.createAuthorityList(StringUtils.upperCase(StringUtils.trim(item))).get(0));
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
                    selectedAutorization = null;
                    refresh(this.gossanUserDetailsManager.findAllGroupsWithAuthorization());
                }
            }
        }
        if (!StringUtils.isBlank(this.nameAuthority)) {

            if (validateAuthority(group.getGroup(), nameAuthority)) {
                // Comprobar si existe el permiso ya en el grupo.

                this.gossanUserDetailsManager.addGroupAuthority(group.getGroup(),
                        AuthorityUtils.createAuthorityList(StringUtils.upperCase(StringUtils.trim(this.nameAuthority))).get(0));
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
                nameAuthority = null;
                refresh(this.gossanUserDetailsManager.findAllGroupsWithAuthorization());
            }
        }
    }

    public void delete() {
        element = (TreeNode) JSFUtils.instance.getSessionAttribute(AttributeEnum.ELEMENT.name());

        GroupDTO group = (GroupDTO) element.getData();

        if (StringUtils.equals(TYPE_GROUP, element.getType())) {
            this.gossanUserDetailsManager.deleteGroup(group.getGroup());
            deleteNode();
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
            refresh(this.gossanUserDetailsManager.findAllGroupsWithAuthorization());
        } else {
            if (StringUtils.equals(TYPE_PERM, element.getType())) {
                this.gossanUserDetailsManager.removeGroupAuthority(group.getGroup(), AuthorityUtils.createAuthorityList(group.getAuthority()).get(0));
                deleteNode();
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
                refresh(this.gossanUserDetailsManager.findAllGroupsWithAuthorization());
            }
        }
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
    private void refresh(List<GroupDTO> list) {
        TreeNode group = null;

        GroupDTO select = null;
        TreeNode aux = (TreeNode) JSFUtils.instance.getSessionAttribute(AttributeEnum.ELEMENT.name());

        if (aux != null) {
            select = (GroupDTO) aux.getData();
        }

        HashMap<Long, TreeNode> grupos = new HashMap<Long, TreeNode>();

        root = new DefaultTreeNode("root", null);

        if (list != null && !list.isEmpty()) {
            for (GroupDTO item : list) {

                if (grupos.containsKey(item.getId())) {
                    group = grupos.get(item.getId());
                } else {
                    // Sub-nodos
                    group = new DefaultTreeNode(TYPE_GROUP, item, root);
                    if (select != null && StringUtils.equalsIgnoreCase(item.getGroup(), select.getGroup())) {
                        group.setExpanded(true);
                    }
                    grupos.put(item.getId(), group);
                }

                if (!StringUtils.isBlank(item.getAuthority())) {
                    // añadir las autorizaciones del grupo.
                    new DefaultTreeNode(TYPE_PERM, item, group);
                }
            }
        }
    }

    /**
     * Inicializa los combos para la selección de permisos y grupos.
     */
    private void initCombos() {
        // List<String> elist = null;
        allAuthorization = new ArrayList<SelectItem>();

        // inicializar autorizaciones
        // elist = this.gossanUserDetailsManager.findAllAuthorization();
        // if (elist != null && !elist.isEmpty()) {
        // for (String item : elist) {
        // authorization.add(new SelectItem(item, item));
        // }
        // }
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
            allAuthorization.add(new SelectItem(item.name(), item.name()));
        }
    }

    private boolean validateAuthority(String grpName, String aname) {
        boolean valid = true;
        List<GrantedAuthority> list;

        if (StringUtils.isBlank(aname)) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GROUP_VAL_CREATE_AUTH)));
        }

        if (StringUtils.contains(aname.trim(), " ")) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GROUP_VAL_CREATE_NAME)));
        }

        list = this.gossanUserDetailsManager.findGroupAuthorities(grpName);

        if (list != null && !list.isEmpty()) {
            for (GrantedAuthority item : list) {
                if (StringUtils.equals(item.getAuthority(), aname)) {
                    valid = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_GROUP_VAL_REPEAT_AUTH, grpName, aname)));
                    break;
                }
            }
        }

        return valid;

    }

    public void loadCombo(ActionEvent evt) {

        if (element != null) {
            GroupDTO group = (GroupDTO) element.getData();
            List<GrantedAuthority> list = this.gossanUserDetailsManager.findGroupAuthorities(group.getGroup());
            if (list != null && !list.isEmpty()) {
                authorization = new ArrayList<SelectItem>();
                boolean encontrado = false;
                for (SelectItem item : allAuthorization) {
                    encontrado = false;
                    for (GrantedAuthority ele : list) {
                        if (StringUtils.equalsIgnoreCase(ele.getAuthority(), (String) item.getValue())) {
                            encontrado = true;
                            break;
                        }
                    }
                    if (!encontrado) {
                        authorization.add(item);
                    }
                }
            } else {
                authorization = allAuthorization;
            }
        }
    }

    /**
     * valida que el grupo no exista.
     * 
     * @return true valido, false en caso contrario.
     */
    private boolean validateGrp() {
        boolean valid = true;
        List<String> list = null;

        if (StringUtils.isBlank(nameGroup)) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GROUP_VAL_CREATE_GRP)));
        }

        if (valid) {
            list = this.gossanUserDetailsManager.findAllGroups();
            if (list != null && !list.isEmpty()) {
                for (String key : list) {
                    if (StringUtils.equalsIgnoreCase(key, nameGroup)) {
                        valid = false;
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_GROUP_VAL_REPEAT_GRP)));
                        break;
                    }
                }
            }
        }

        return valid;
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
        if (element != null && element.getData() != null) {
            JSFUtils.instance.setSessionAttribute(AttributeEnum.ELEMENT.name(), element);
        }
    }

    /**
     * @return the nameGroup
     */
    public String getNameGroup() {
        return nameGroup;
    }

    /**
     * @param nameGroup
     *            the nameGroup to set
     */
    public void setNameGroup(String nameGroup) {
        this.nameGroup = nameGroup;
    }

    /**
     * @return the nameAuthority
     */
    public String getNameAuthority() {
        return nameAuthority;
    }

    /**
     * @param nameAuthority
     *            the nameAuthority to set
     */
    public void setNameAuthority(String nameAuthority) {
        this.nameAuthority = nameAuthority;
    }

    /**
     * @return the authorization
     */
    public List<SelectItem> getAuthorization() {
        return authorization;
    }

    /**
     * @param authorization
     *            the authorization to set
     */
    public void setAuthorization(List<SelectItem> authorization) {
        this.authorization = authorization;
    }

    /**
     * @return the selectedAutorization
     */
    public String[] getSelectedAutorization() {
        return selectedAutorization;
    }

    /**
     * @param selectedAutorization
     *            the selectedAutorization to set
     */
    public void setSelectedAutorization(String[] selectedAutorization) {
        this.selectedAutorization = selectedAutorization;
    }

}
