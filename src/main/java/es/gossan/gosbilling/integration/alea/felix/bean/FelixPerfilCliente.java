package es.gossan.gosbilling.integration.alea.felix.bean;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.alea.felix.rest.dto.CustomerDTO;
import es.gossan.alea.felix.rest.dto.DialContextDTO;
import es.gossan.alea.felix.rest.dto.LineDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageGroupDTO;
import es.gossan.alea.felix.rest.dto.ProductPackageTemplateDTO;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;

public class FelixPerfilCliente extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 4899209050600795592L;
    private static final Logger logger = Logger.getLogger(FelixPerfilCliente.class);

    private IAleaBusiness aleaBusiness;
    private IClienteCCBusiness clienteCCBusiness;

    private CustomerDTO dto = null;
    private ClienteCCDTO cliente = null;
    private List<ProductPackageGroupDTO> paquetes = null;
    private Collection<LineDTO> lineas = null;
    private ProductPackageTemplateDTO template = null;
    private boolean mostrarTemplate;
    private boolean mostrarLineas;
    private boolean mostrarActualizarDatosAdmin;
    private boolean mostrarEditarPaquete;
    private boolean mostrarEliminarPaquete;
    private ProductPackageGroupDTO pack; // paquete a editar.
    private Map<String, String> mapDialContect;
    private Map<String, String> mailBoxLang;
    private String connectionInfo = null;

    @Override
    public void init() {
        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (!StringUtils.isBlank(sid)) {
            // obtenemos cliente gossan
            try {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(sid)));
                if (!StringUtils.isBlank(cliente.getTxtNumtelf1())) {
                    cliente.setTxtNumtelf1(
                            StringUtils.replace(StringUtils.replace(StringUtils.replace(cliente.getTxtNumtelf1(), "-", ""), "(", ""), ")", ""));
                }
                if (!StringUtils.isBlank(cliente.getTxtNumtelf2())) {
                    cliente.setTxtNumtelf2(
                            StringUtils.replace(StringUtils.replace(StringUtils.replace(cliente.getTxtNumtelf2(), "-", ""), "(", ""), ")", ""));
                }
            } catch (BusinessException e) {
                sid = null;
                cliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                sid = null;
                cliente = null;
            }

            if (cliente != null) {
                try {
                    aleaBusiness.configure(cliente);
                    connectionInfo = aleaBusiness.connectionID();
                } catch (RuleException | BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                }

                try {
                    // obtenemos clientes felix
                    dto = aleaBusiness.obtenerCliente(sid);
                } catch (BusinessException e) {
                    dto = null;
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
                }

                if (dto != null && dto.getProduct_package_groups() != null && !dto.getProduct_package_groups().isEmpty()) {
                    paquetes = new ArrayList<ProductPackageGroupDTO>();
                    ProductPackageGroupDTO item = null;
                    for (String pack : dto.getProduct_package_groups()) {
                        try {
                            item = aleaBusiness.obtenerPaquete(pack);
                            paquetes.add(item);
                        } catch (BusinessException e) {
                            logger.error(e.getMessage(), e);
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_ERROR_OBTENER_SERVICIOS, pack)));
                        }
                    }

                    try {
                        mapDialContect = new java.util.HashMap<String, String>();
                        List<DialContextDTO> items = aleaBusiness.obtenerDialConext();
                        if (items != null && !items.isEmpty()) {
                            for (DialContextDTO ele : items) {
                                mapDialContect.put(ele.getId(), ele.getName());
                            }
                        }
                        items = null;

                        mailBoxLang = new HashMap<>();
                        for (WrapperDTO<String, String> ele : aleaBusiness.obtenerMailBoxLanguage()) {
                            mailBoxLang.put(ele.getDto(), ele.getValue());
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
                    }
                }
            }

        }
    }

    public void verPlantilla(ActionEvent evt) {
        ProductPackageDTO p = (ProductPackageDTO) evt.getComponent().getAttributes().get("ele");
        if (p != null && p.getTechnology() != null) {
            template = p.getTemplate();
            mostrarTemplate = true;
        }
    }

    public void verLineas(ActionEvent evt) {
        ProductPackageDTO p = (ProductPackageDTO) evt.getComponent().getAttributes().get("ele");
        if (p != null && p.getTechnology() != null) {
            lineas = p.getLines();
            if (lineas != null) {
                for (LineDTO l : lineas) {
                    if (mapDialContect.containsKey(l.getDial_context())) {
                        l.setDial_context(mapDialContect.get(l.getDial_context()));
                    }

                    if (mailBoxLang.containsKey(l.getLanguage())) {
                        l.setLanguage(mailBoxLang.get(l.getLanguage()));
                    }
                }
            }
            mostrarLineas = true;
        }
    }

    public void cerrarInfoTemplate(ActionEvent evt) {
        mostrarTemplate = false;
    }

    public void cerrarInfoLinea(ActionEvent evt) {
        mostrarLineas = false;
    }

    public void editarPaquete(ActionEvent evt) {
        pack = (ProductPackageGroupDTO) evt.getComponent().getAttributes().get("ele");
        if (pack != null) {
            mostrarEditarPaquete = true;
        }
    }

    public void cerrarEditarPaquete(ActionEvent evt) {
        mostrarEditarPaquete = false;
    }

    public void doEditarPaquete(ActionEvent evt) {

    }

    public void actualizarDatos(ActionEvent evt) {
        mostrarActualizarDatosAdmin = true;
    }

    public void cerrarActualizarDatos(ActionEvent evt) {
        mostrarActualizarDatosAdmin = false;
    }

    public void doActualizarDatos(ActionEvent evt) {
        try {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);
            dto = aleaBusiness.actualizarCliente(cliente);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FELIX_CLIENTE_INFO_ACTUALIZADO)));
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void prepararEliminarPaquete(ActionEvent evt) {
        pack = (ProductPackageGroupDTO) evt.getComponent().getAttributes().get("ele");
        if (pack != null) {
            mostrarEliminarPaquete = true;
        }
    }

    public void eliminarPaquete(ActionEvent evt) {
        if (pack != null) {
            mostrarEliminarPaquete = false;
            try {
                aleaBusiness.eliminarPaquete(cliente, pack);
                paquetes.remove(pack);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
            }
        }
    }

    public String eliminarCliente() {
        try {
            aleaBusiness.eliminarCliente(cliente);
            return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(cliente.getId());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
        }
        return null;
    }

    public String redireccionarEditarPaquete() {
        String outcome = null;
        if (pack != null && !StringUtils.isBlank(pack.getId())) {
            outcome = StaticRed.EDITAR_PAQUETE_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(cliente.getId()) + "&amp;" + AttributeEnum.COD_PAQUETE.name().toLowerCase() + "="
                    + StringUtils.substringAfterLast(pack.getId(), "/");
        }
        return outcome;
    }

    public String addPack() {
        return StaticRed.EDITAR_PAQUETE_ALEA_FELIX + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(cliente.getId());
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(cliente.getId());
    }

    /**
     * @return the aleaBusiness
     */
    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    /**
     * @param aleaBusiness
     *            the aleaBusiness to set
     */
    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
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
     * @return the dto
     */
    public CustomerDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(CustomerDTO dto) {
        this.dto = dto;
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

    /**
     * @return the paquetes
     */
    public List<ProductPackageGroupDTO> getPaquetes() {
        return paquetes;
    }

    /**
     * @param paquetes
     *            the paquetes to set
     */
    public void setPaquetes(List<ProductPackageGroupDTO> paquetes) {
        this.paquetes = paquetes;
    }

    /**
     * @return the template
     */
    public ProductPackageTemplateDTO getTemplate() {
        return template;
    }

    /**
     * @param template
     *            the template to set
     */
    public void setTemplate(ProductPackageTemplateDTO template) {
        this.template = template;
    }

    /**
     * @return the mostrarTemplate
     */
    public boolean isMostrarTemplate() {
        return mostrarTemplate;
    }

    /**
     * @param mostrarTemplate
     *            the mostrarTemplate to set
     */
    public void setMostrarTemplate(boolean mostrarTemplate) {
        this.mostrarTemplate = mostrarTemplate;
    }

    /**
     * @return the lineas
     */
    public Collection<LineDTO> getLineas() {
        return lineas;
    }

    /**
     * @param lineas
     *            the lineas to set
     */
    public void setLineas(Collection<LineDTO> lineas) {
        this.lineas = lineas;
    }

    /**
     * @return the mostrarLineas
     */
    public boolean isMostrarLineas() {
        return mostrarLineas;
    }

    /**
     * @param mostrarLineas
     *            the mostrarLineas to set
     */
    public void setMostrarLineas(boolean mostrarLineas) {
        this.mostrarLineas = mostrarLineas;
    }

    /**
     * @return the mostrarActualizarDatosAdmin
     */
    public boolean isMostrarActualizarDatosAdmin() {
        return mostrarActualizarDatosAdmin;
    }

    /**
     * @param mostrarActualizarDatosAdmin
     *            the mostrarActualizarDatosAdmin to set
     */
    public void setMostrarActualizarDatosAdmin(boolean mostrarActualizarDatosAdmin) {
        this.mostrarActualizarDatosAdmin = mostrarActualizarDatosAdmin;
    }

    /**
     * @return the mostrarEditarPaquete
     */
    public boolean isMostrarEditarPaquete() {
        return mostrarEditarPaquete;
    }

    /**
     * @param mostrarEditarPaquete
     *            the mostrarEditarPaquete to set
     */
    public void setMostrarEditarPaquete(boolean mostrarEditarPaquete) {
        this.mostrarEditarPaquete = mostrarEditarPaquete;
    }

    /**
     * @return the pack
     */
    public ProductPackageGroupDTO getPack() {
        return pack;
    }

    /**
     * @param pack
     *            the pack to set
     */
    public void setPack(ProductPackageGroupDTO pack) {
        this.pack = pack;
    }

    public boolean isMostrarEliminarPaquete() {
        return mostrarEliminarPaquete;
    }

    public void setMostrarEliminarPaquete(boolean mostrarEliminarPaquete) {
        this.mostrarEliminarPaquete = mostrarEliminarPaquete;
    }

    public String getConnectionInfo() {
        return connectionInfo;
    }

    public void setConnectionInfo(String connectionInfo) {
        this.connectionInfo = connectionInfo;
    }

}
