package es.gossan.gosbilling.cajas.co.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;

/**
 * @author jmsanchezmartagon
 * 
 */
public class AsociarUsuariosCajasBean extends BasicBean {

    private static final String TIPO_USR = "usr";
    private static final String TIPO_CAJA = "caja";
    /**
     * serial uid
     */
    private static final long serialVersionUID = 7077739572640872322L;
    private static final Logger logger = Logger.getLogger(AsociarUsuariosCajasBean.class);

    /**
     * DAO
     */
    private GossanUserDetailsManager gossanUserDetailsManager;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private ICajasCOBusiness cajasCOBusiness;

    private List<SelectItem> usuarios;
    private String usrSel;
    private List<CajasCODTO> cajas;

    private TreeNode root;
    private TreeNode selectedNode;

    /*
     * (non-Javadoc)
     * 
     * @see es.gossan.core.bean.BasicBean#init()
     */
    @Override
    public void init() {
        try {
            // inicializar cajas
            refrescarArbol();

            // inicializar usuarios
            usuarios = new ArrayList<SelectItem>();
            List<GosUser> ulist = null;
            ulist = this.gossanUserDetailsManager.findAllUserNames();
            if (ulist != null && !ulist.isEmpty()) {
                for (GosUser item : ulist) {
                    usuarios.add(new SelectItem(item.getUsername(), item.getUsername()));
                }
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * @throws BusinessException
     * @throws RuleException
     */
    private void refrescarArbol() throws BusinessException, RuleException {
        cajas = cajasCOBusiness.findAll(null);
        if (cajas != null && !cajas.isEmpty()) {
            TreeNode nodo = null;
            root = new DefaultTreeNode("Root", null);
            for (CajasCODTO item : cajas) {
                nodo = new DefaultTreeNode(TIPO_CAJA, item, root);
                if (item.getCajasUsuarios() != null && !item.getCajasUsuarios().isEmpty()) {
                    for (CajasUsuariosCODTO usr : item.getCajasUsuarios()) {
                        if (!StringUtils.isBlank(usr.getTxtUsuario())) {
                            new DefaultTreeNode(TIPO_USR, usr, nodo);
                        }
                    }
                }
            }
        }
    }

    /**
     * Asocia a una caja un usuario.
     * 
     * @param evt
     */
    public void asociarUsuario(ActionEvent evt) {
        try {
            if (selectedNode != null) {

                if (StringUtils.equalsIgnoreCase(TIPO_USR, selectedNode.getType())) {
                    selectedNode = selectedNode.getParent();
                }

                if (StringUtils.equalsIgnoreCase(TIPO_CAJA, selectedNode.getType())) {
                    if (!StringUtils.isBlank(usrSel)) {
                        CajasCODTO ele = (CajasCODTO) selectedNode.getData();
                        CajasUsuariosCODTO caja = new CajasUsuariosCODTO();
                        caja.setCodCaja(ele.getId());
                        caja.setTxtUsuario(usrSel);
                        cajasUsuariosCOBusiness.create(caja);
                        new DefaultTreeNode(TIPO_USR, caja, selectedNode);

                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIO_INFO, usrSel, ele.getName())));
                        usrSel = null;
                    } else {
                        // debe seleccionar un usuario.
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_USUARIOS)));
                    }
                } else {
                    // Debe seleccionar un usuario de una caja del arbol.
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_ARBOL_CAJA)));

                }
            } else {
                // Debe seleccionar un usuario de una caja del arbol.
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_ARBOL_CAJA)));
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * eliminar el usuario
     * 
     * @param evt
     */
    public void eliminarUsuario(ActionEvent evt) {

        try {
            if (selectedNode != null && StringUtils.equalsIgnoreCase(TIPO_USR, selectedNode.getType())) {

                CajasUsuariosCODTO ele = (CajasUsuariosCODTO) selectedNode.getData();
                cajasUsuariosCOBusiness.delete(ele);

                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_DESVINCULAR_USUARIO_INFO, ele.getTxtUsuario(), ((CajasCODTO) selectedNode
                                        .getParent().getData()).getName())));

                if (selectedNode.getParent().getChildren().size() == 0) {
                    if (cajasCOBusiness.operacionesEnCurso(new CajasCODTO(ele.getCodCaja()))) {
                        CajasCODTO item = (CajasCODTO) selectedNode.getParent().getData();
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                        FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_CAJA_SIN_USR, item != null ? item.getName() : "")));
                    }

                }

                selectedNode.getChildren().clear();
                selectedNode.getParent().getChildren().remove(selectedNode);

                selectedNode.setParent(null);
                selectedNode = null;

            } else {
                // Debe seleccionar una usr del arbol.
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_ARBOL_USUARIOS)));
            }
        } catch (BusinessException e) {
            // Error de sistema
            FacesContext.getCurrentInstance().getMessageList().clear();
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            // Error de sistema
            FacesContext.getCurrentInstance().getMessageList().clear();
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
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
     * @return the cajasUsuariosCOBusiness
     */
    public ICajasUsuariosCOBusiness getCajasUsuariosCOBusiness() {
        return cajasUsuariosCOBusiness;
    }

    /**
     * @param cajasUsuariosCOBusiness
     *            the cajasUsuariosCOBusiness to set
     */
    public void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }

    /**
     * @return the cajasCOBusiness
     */
    public ICajasCOBusiness getCajasCOBusiness() {
        return cajasCOBusiness;
    }

    /**
     * @param cajasCOBusiness
     *            the cajasCOBusiness to set
     */
    public void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    /**
     * @return the usuarios
     */
    public List<SelectItem> getUsuarios() {
        return usuarios;
    }

    /**
     * @param usuarios
     *            the usuarios to set
     */
    public void setUsuarios(List<SelectItem> usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * @return the usrSel
     */
    public String getUsrSel() {
        return usrSel;
    }

    /**
     * @param usrSel
     *            the usrSel to set
     */
    public void setUsrSel(String usrSel) {
        this.usrSel = usrSel;
    }

    /**
     * @return the cajas
     */
    public List<CajasCODTO> getCajas() {
        return cajas;
    }

    /**
     * @param cajas
     *            the cajas to set
     */
    public void setCajas(List<CajasCODTO> cajas) {
        this.cajas = cajas;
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
     * @return the selectedNode
     */
    public TreeNode getSelectedNode() {
        return selectedNode;
    }

    /**
     * @param selectedNode
     *            the selectedNode to set
     */
    public void setSelectedNode(TreeNode selectedNode) {
        this.selectedNode = selectedNode;
    }

}
