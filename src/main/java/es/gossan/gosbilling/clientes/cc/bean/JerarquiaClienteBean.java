package es.gossan.gosbilling.clientes.cc.bean;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.NodeSelectEvent;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.TreeNode;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class JerarquiaClienteBean extends BasicBean {

    private Logger logger = Logger.getLogger(JerarquiaClienteBean.class);

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3469492380307910272L;

    private IClienteCCBusiness clienteCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private TreeNode root;
    private ClienteCCDTO dto;
    // cache para almacenar los objetos que nos traemos de bbdd al pulsar en un nodo.
    private Map<Long, ClienteCCDTO> cache;
    private String fieldNameCalsificacion = "";
    private String fieldNameNDVencimiento = "";
    private Long codCliente = null;
    private List<ClienteAtributoCCDTO> atributosHistoricos;

    @Override
    public void init() {
        ClienteCCDTO cliente = null;
        root = null;
        dto = null;
        int pos = 0; // nodo a precargar

        cache = new HashMap<Long, ClienteCCDTO>();
        cliente = processRequest();
        if (cliente != null && cliente.getId() != null) {
            codCliente = cliente.getId();
            try {
                List<ClienteCCDTO> list = null;

                String modo = JSFUtils.instance.getParameter(AttributeEnum.MODO_JERARQUIA.name().toLowerCase());
                if (!StringUtils.isBlank(modo)) {
                    list = clienteCCBusiness.obtenerJerarquiaTotal(cliente);
                    pos = 0;// precargamos el primero que será el padre de todos.
                } else {
                    list = clienteCCBusiness.obtenerHijos(cliente);
                    pos = 1; // precargamos el segundo por que el primero será el nodo del cliente actual.
                }

                if (list != null && !list.isEmpty()) {
                    // inicializar el árbol
                    inicializarArbol(list);
                    // inicializar los datos del cliente a visualizar.
                    if (list.size() > 1) {
                        dto = clienteCCBusiness.findById(list.get(pos));
                        ClienteAtributoCCDTO filtro = new ClienteAtributoCCDTO();
                        filtro.setCliente(dto);
                        dto.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(filtro));
                    } else {
                        dto = clienteCCBusiness.findById(list.get(0));
                        ClienteAtributoCCDTO filtro = new ClienteAtributoCCDTO();
                        filtro.setCliente(dto);
                        dto.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(filtro));
                    }
                }

                fieldNameCalsificacion = UtilsMessagesEnum.instance
                        .getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_CLASIFICACION));
                fieldNameNDVencimiento = UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_NDVENC));
            } catch (BusinessException e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException re) {
                dto = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
            }
        }
    }

    private ClienteCCDTO processRequest() {
        ClienteCCDTO cliente = null;
        String sid = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());

        try {
            if (!StringUtils.isBlank(sid)) {
                cliente = new ClienteCCDTO();
                cliente.setId(Long.parseLong(sid));
            }
        } catch (Exception ex) {
            cliente = null;
        }

        return cliente;
    }

    private void inicializarArbol(List<ClienteCCDTO> clientes) {
        // auxiliar para montar la jerarquía
        Map<Long, TreeNode> map = new HashMap<Long, TreeNode>();
        TreeNode nodo = null;
        TreeNode aux = null;

        root = new DefaultTreeNode("root", null);
        root.setSelectable(false);
        root.setSelected(false);

        for (ClienteCCDTO item : clientes) {
            if (item.getCodClienteP() == null) {
                // se añade al root
                nodo = new DefaultTreeNode("cliente", item, root);
                nodo.setSelectable(true);
                nodo.setExpanded(true);
                map.put(item.getId(), nodo);
            } else {
                // el arbol se procesa en orden descendiente ya que así lo devuelve la consulta, por tanto cuando un hijo pregunta por el padre
                // siempre va a existir.
                aux = (TreeNode) map.get(item.getCodClienteP());
                nodo = new DefaultTreeNode("cliente", item, aux != null ? aux : root);
                nodo.setSelectable(true);
                nodo.setExpanded(true);
                map.put(item.getId(), nodo);
            }
        }
    }

    public void seleccionarNodo(NodeSelectEvent event) {
        TreeNode nodo = (TreeNode) event.getTreeNode();
        if (nodo != null && nodo.getData() != null) {
            ClienteCCDTO cliente = (ClienteCCDTO) nodo.getData();
            if (cache.containsKey(cliente.getId())) {
                dto = cache.get(cliente.getId());
            } else {
                try {
                    dto = clienteCCBusiness.findById(cliente);
                    ClienteAtributoCCDTO filtro = new ClienteAtributoCCDTO();
                    filtro.setCliente(dto);
                    dto.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(filtro));
                    cache.put(dto.getId(), dto);
                } catch (BusinessException e) {
                    dto = null;
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException re) {
                    dto = null;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
                }

            }
        }
    }

    public void cargarHistoricoAtributo(ActionEvent evt) {
        ClienteAtributoCCDTO atributo = (ClienteAtributoCCDTO) evt.getComponent().getAttributes().get("ele");
        if (atributo != null) {
            try {
                atributo.setCliente(dto);
                atributosHistoricos = clienteAtributoCCBusiness.obtenerHistoricoAtributosCliente(atributo);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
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
     * @return the dto
     */
    public ClienteCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ClienteCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the fieldNameCalsificacion
     */
    public String getFieldNameCalsificacion() {
        return fieldNameCalsificacion;
    }

    /**
     * @param fieldNameCalsificacion
     *            the fieldNameCalsificacion to set
     */
    public void setFieldNameCalsificacion(String fieldNameCalsificacion) {
        this.fieldNameCalsificacion = fieldNameCalsificacion;
    }

    /**
     * @return the atributosHistoricos
     */
    public List<ClienteAtributoCCDTO> getAtributosHistoricos() {
        return atributosHistoricos;
    }

    /**
     * @param atributosHistoricos
     *            the atributosHistoricos to set
     */
    public void setAtributosHistoricos(List<ClienteAtributoCCDTO> atributosHistoricos) {
        this.atributosHistoricos = atributosHistoricos;
    }

    /**
     * @return the clienteAtributoCCBusiness
     */
    public IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    /**
     * @param clienteAtributoCCBusiness
     *            the clienteAtributoCCBusiness to set
     */
    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    /**
     * @return the fieldNameNDVencimiento
     */
    public String getFieldNameNDVencimiento() {
        return fieldNameNDVencimiento;
    }

    /**
     * @param fieldNameNDVencimiento
     *            the fieldNameNDVencimiento to set
     */
    public void setFieldNameNDVencimiento(String fieldNameNDVencimiento) {
        this.fieldNameNDVencimiento = fieldNameNDVencimiento;
    }

}
