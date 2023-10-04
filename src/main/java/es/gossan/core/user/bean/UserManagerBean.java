/**
 * 
 */
package es.gossan.core.user.bean;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;

import javax.faces.application.ConfigurableNavigationHandler;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * 
 * Permite realizar la operacion de alta y baja de usuario.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class UserManagerBean extends BasicBean {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -8493740961698751989L;

    private static final Logger logger = Logger.getLogger(UserManagerBean.class);

    private static final String GOSSAN_USERNAME = "GOSSAN";

    /**
     * DAO
     */
    private GossanUserDetailsManager gossanUserDetailsManager;

    /**
     * Arbol de contenidos.
     */
    private TreeNode root;

    /**
     * filtros de búsqueda.
     */
    private UserNodeData filter;

    /**
     * Elemento seleccionado.
     */
    private TreeNode element;

    /**
     * indicador de lista de resultados vacía.
     */
    private boolean emptyList;

    /**
     * elemento seleccionado
     */
    private String itemSelect;

    private boolean userGossan = false;
    private GosUser gosuser = null;

    @Override
    public void init() {
        try {
            gosuser = JSFUtils.instance.getUser();

            if (gosuser == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No existe usuario identificado");
            }

            root = new DefaultTreeNode("root", null);
            filter = new UserNodeData();
            filter.setEnable(null);
            emptyList = true;

            userGossan = StringUtils.equalsIgnoreCase(GOSSAN_USERNAME, gosuser.getUsername());

            if (!userGossan) {
                filter.setAccess(gosuser.getSessionProfile().name());
            }

            initTableRoot(root, this.gossanUserDetailsManager.findUser(filter));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    /**
     * busca los usuarios.
     */
    public void search() {
        root = new DefaultTreeNode("root", null);
        if (filter.getEnteroEnable() != null && filter.getEnteroEnable().intValue() >= 0) {
            filter.setEnable(filter.getEnteroEnable().intValue() == 1);
        } else {
            filter.setEnable(null);
        }
        if (!userGossan) {
            filter.setAccess(gosuser.getSessionProfile().name());
        }
        initTableRoot(root, this.gossanUserDetailsManager.findUser(filter));
    }

    public void clean() {
        this.filter = new UserNodeData();
        this.filter.setEnable(null);
        root = new DefaultTreeNode("root", null);
    }

    /**
     * Elimina un usuario.
     */
    public void delete() {
        WrapperUserNode unode = (WrapperUserNode) element.getData();
        this.gossanUserDetailsManager.deleteUser(unode.getData().getName());
        element.getChildren().clear();
        element.getParent().getChildren().remove(element);
        element.setParent(null);
        element = null;
    }

    /**
     * Deshabilita al usuario.
     */
    public void disable() {
        enableDisable(false);
    }

    /**
     * Habilita al usuario.
     */
    public void enable() {
        enableDisable(true);
    }

    /**
     * habilita deshabilita usuarios.
     * 
     * @param enadis
     *            true habilita/activa false deshabilita.
     */
    private void enableDisable(boolean enadis) {
        WrapperUserNode unode = (WrapperUserNode) element.getData();

        GosUser gosUserBd = gossanUserDetailsManager.findUserByUserName(unode.getData().getName());

        GosUser gosUser = new GosUser(gosUserBd.getUsername(), gosUserBd.getPassword(), enadis, gosUserBd.isAccountNonExpired(),
                gosUserBd.isCredentialsNonExpired(), gosUserBd.isAccountNonLocked(), gosUserBd.getAuthorities());

        gosUser.setSessionProfile(gosUserBd.getSessionProfile());
        gosUser.setPersonalName(gosUserBd.getPersonalName());

        gossanUserDetailsManager.updateUser(gosUser);

        unode.getData().setEnable(enadis);
    }

    /**
     * Redirección a la operación alta. Marca el elementos seleccionado para su edición
     * 
     * @return MODIFY
     */
    public String createElement() {
        itemSelect = "";
        return JSFOutCome.CREATE.name();
    }

    /**
     * Redirección a la ooperación modificación. Marca el elementos seleccionado para su edición
     * 
     * @return MODIFY
     */
    public String editElement() {
        if (element != null && element.getData() != null) {
            itemSelect = ((WrapperUserNode) element.getData()).getData().getName();
            if (!StringUtils.isBlank(itemSelect)) {
                try {
                    return StaticRed.EDITAR_USUARIO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.NAME.name().toLowerCase() + "="
                            + URLEncoder.encode(itemSelect, StandardCharsets.UTF_8.name());
                } catch (UnsupportedEncodingException e) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                }
            }
        }
        return null;
    }

    public void onRowDblselect(SelectEvent event) {
        itemSelect = ((WrapperUserNode) element.getData()).getData().getName();
        if (itemSelect != null) {
            FacesContext context = FacesContext.getCurrentInstance();
            ConfigurableNavigationHandler handler = (ConfigurableNavigationHandler) context.getApplication().getNavigationHandler();

            handler.performNavigation(JSFOutCome.MODIFY.name());
        }
    }

    /**
     * Redirección a la gestión de permisos.
     * 
     * @return RULE
     */
    public String modifyProfile() {
        if (element != null) {
            WrapperUserNode node = (WrapperUserNode) element.getData();
            if (node != null) {
                itemSelect = node.getData().getName();
                if (!StringUtils.isBlank(itemSelect)) {
                    try {
                        return StaticRed.PERMISOS_USUARIO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.NAME.name().toLowerCase() + "="
                                + URLEncoder.encode(itemSelect, "UTF-8");
                    } catch (UnsupportedEncodingException e) {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                    }
                }
            }
        }
        return null;
    }

    /**
     * Redirección a la gestión de dominios.
     * 
     * @return RULE
     */
    public String modifyDomains() {
        if (element != null) {
            WrapperUserNode node = (WrapperUserNode) element.getData();
            if (node != null) {
                itemSelect = node.getData().getName();
                if (!StringUtils.isBlank(itemSelect)) {
                    try {
                        return StaticRed.DOMINIOS_USUARIO + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ELEMENT.name().toLowerCase() + "="
                                + URLEncoder.encode(itemSelect, "UTF-8");
                    } catch (UnsupportedEncodingException e) {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                    }
                }
            }
        }
        return null;
    }

    /**
     * Crea una jerarquía de nodos a partir del listado de datos.
     * 
     * @param root
     *            nodo raiz
     * @param elements
     *            datos.
     */
    private void initTableRoot(TreeNode root, List<UserNodeData> elements) {
        HashMap<String, TreeNode> usuarios = new HashMap<>();
        HashMap<String, TreeNode> grupos = new HashMap<>();

        TreeNode user = null;
        TreeNode group = null;

        emptyList = elements.isEmpty();

        for (UserNodeData item : elements) {

            if (!StringUtils.equalsIgnoreCase(item.getName(), GOSSAN_USERNAME)) {

                // comprobamos el usuario
                if (usuarios.containsKey(item.getName())) {
                    user = usuarios.get(item.getName());
                } else {
                    // Elementos raiz, cada uno de los usuarios.
                    user = new DefaultTreeNode(new WrapperUserNode(true, false, false, item), root);
                    usuarios.put(item.getName(), user);
                }

                // comprobamos si es un grupo o si es una autorización simple.
                // si es grupo comprobar si existe
                if (StringUtils.isBlank(item.getGroupName())) {
                    if (!StringUtils.isBlank(item.getPerm())) {
                        // Creamos el nodo hoja autorización
                        new DefaultTreeNode(new WrapperUserNode(false, false, true, item), user);
                        ((WrapperUserNode) user.getData()).addSumary(item.getPerm());
                    }
                } else {
                    // Se añade el grupo.
                    if (grupos.containsKey(item.getName() + item.getGroupName())) {
                        group = grupos.get(item.getName() + item.getGroupName());
                    } else {
                        // Sub-nodos
                        group = new DefaultTreeNode((new WrapperUserNode(false, true, false, item)), user);
                        grupos.put(item.getName() + item.getGroupName(), group);
                    }

                    // añadir las autorizaciones del grupo.
                    new DefaultTreeNode(new WrapperUserNode(false, false, true, item), group);
                    ((WrapperUserNode) user.getData()).addSumary(item.getPerm());
                }
            }
        }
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
     * @return the filtro
     */
    public UserNodeData getFilter() {
        return filter;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFilter(UserNodeData filtro) {
        this.filter = filtro;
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
     * @return the emptyList
     */
    public boolean isEmptyList() {
        return emptyList;
    }

    /**
     * @param emptyList
     *            the emptyList to set
     */
    public void setEmptyList(boolean emptyList) {
        this.emptyList = emptyList;
    }

    /**
     * @return the itemSelect
     */
    public String getItemSelect() {
        return itemSelect;
    }

    /**
     * @param itemSelect
     *            the itemSelect to set
     */
    public void setItemSelect(String itemSelect) {
        this.itemSelect = itemSelect;
    }

    /**
     * @return the userGossan
     */
    public boolean isUserGossan() {
        return userGossan;
    }

    /**
     * @param userGossan
     *            the userGossan to set
     */
    public void setUserGossan(boolean userGossan) {
        this.userGossan = userGossan;
    }

}
