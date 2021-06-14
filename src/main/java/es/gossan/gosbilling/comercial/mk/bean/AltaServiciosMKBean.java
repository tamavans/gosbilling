package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Date;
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
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioBIBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.facturas.bi.bean.ModoCobroEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

public class AltaServiciosMKBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2470167891526558935L;
    private static final Logger logger = Logger.getLogger(AltaServiciosMKBean.class);

    private IServiciosMKBusiness serviciosMKBusiness;
    private IProductoGEBusiness productoGEBusiness;
    private IGRPServicioBIBusiness grpServicioBIBusiness;
    private ServiciosMKDTO dto = null;

    private List<SelectItem> productos;
    private List<SelectItem> modoCobro;
    private List<SelectItem> tipoConcepto;
    private List<SelectItem> grupoServicio;

    private TreeNode rootServ;

    private String outcome = "";

    public void init() {
        try {
            // incicializar objeto, si id == null estamos en modo alta, en otro caso en modificacion
            dto = processRequest();
            if (dto != null && dto.getId() != null && dto.getId().longValue() > 0) {
                dto = serviciosMKBusiness.findById(dto);

                rootServ = new DefaultTreeNode("root", null);
                TreeNode nodo = new DefaultTreeNode(dto, rootServ);
                nodo.setExpanded(true);
                TreeNode aux = new DefaultTreeNode("document", dto.getConceptoCargo(), nodo);
                aux.setSelectable(false);
                aux = new DefaultTreeNode("document", dto.getConceptoCargoDevolucion(), nodo);
                aux.setSelectable(false);
                aux = new DefaultTreeNode("document", dto.getConceptoDescuento(), nodo);
                aux.setSelectable(false);
                aux = new DefaultTreeNode("document", dto.getConceptoDescuentoDevolucion(), nodo);
                aux.setSelectable(false);

            } else {
                dto = new ServiciosMKDTO();
                dto.setProducto(new ProductoGEDTO());
                dto.setFecDesde(new Date());
            }

            // inicializar combos
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
            grupoServicio = UtilsEnum.instance.parser2SelectItem(grpServicioBIBusiness.findAll(null));

            modoCobro = new ArrayList<SelectItem>();
            modoCobro.add(new SelectItem(ModoCobroEnum.ADELANTADO.getValor(), ModoCobroEnum.ADELANTADO.getMessage()));
            modoCobro.add(new SelectItem(ModoCobroEnum.VENCIDO.getValor(), ModoCobroEnum.VENCIDO.getMessage()));

            tipoConcepto = new ArrayList<SelectItem>();
            tipoConcepto.add(new SelectItem(TipoConcepto.CARGOS.getValue(), UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ALTA_SERVICIO_TIPO_SERVICIO
                            + String.valueOf(TipoConcepto.CARGOS.getValue()))));
            tipoConcepto.add(new SelectItem(TipoConcepto.DESCUENTO.getValue(), UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ALTA_SERVICIO_TIPO_SERVICIO
                            + String.valueOf(TipoConcepto.DESCUENTO.getValue()))));

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private ServiciosMKDTO processRequest() {
        ServiciosMKDTO servicio = null;

        String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        if (!StringUtils.isBlank(id)) {
            try {
                servicio = new ServiciosMKDTO();
                servicio.setId(Long.parseLong(id));
            } catch (Exception ex) {
                servicio = null;
            }
        }
        return servicio;
    }

    public void save(ActionEvent evt) {
        try {
            if (dto.getId() != null) {
                serviciosMKBusiness.modify(dto);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));

                outcome = StaticRed.MK_BUSCAR_SERVICIOS + StaticRed.JSF_STATIC_REDIRECT;
            } else {
                serviciosMKBusiness.create(dto);
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));
                outcome = StaticRed.MK_BUSCAR_SERVICIOS + StaticRed.JSF_STATIC_REDIRECT;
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

    public String redireccion() {
        return outcome;
    }

    /**
     * @return the serviciosMKBusiness
     */
    public IServiciosMKBusiness getServiciosMKBusiness() {
        return serviciosMKBusiness;
    }

    /**
     * @param serviciosMKBusiness
     *            the serviciosMKBusiness to set
     */
    public void setServiciosMKBusiness(IServiciosMKBusiness serviciosMKBusiness) {
        this.serviciosMKBusiness = serviciosMKBusiness;
    }

    /**
     * @return the dto
     */
    public ServiciosMKDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ServiciosMKDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the productoGEBusiness
     */
    public IProductoGEBusiness getProductoGEBusiness() {
        return productoGEBusiness;
    }

    /**
     * @param productoGEBusiness
     *            the productoGEBusiness to set
     */
    public void setProductoGEBusiness(IProductoGEBusiness productoGEBusiness) {
        this.productoGEBusiness = productoGEBusiness;
    }

    /**
     * @return the grpServicioBIBusiness
     */
    public IGRPServicioBIBusiness getGrpServicioBIBusiness() {
        return grpServicioBIBusiness;
    }

    /**
     * @param grpServicioBIBusiness
     *            the grpServicioBIBusiness to set
     */
    public void setGrpServicioBIBusiness(IGRPServicioBIBusiness grpServicioBIBusiness) {
        this.grpServicioBIBusiness = grpServicioBIBusiness;
    }

    /**
     * @return the productos
     */
    public List<SelectItem> getProductos() {
        return productos;
    }

    /**
     * @param productos
     *            the productos to set
     */
    public void setProductos(List<SelectItem> productos) {
        this.productos = productos;
    }

    /**
     * @return the modoCobro
     */
    public List<SelectItem> getModoCobro() {
        return modoCobro;
    }

    /**
     * @param modoCobro
     *            the modoCobro to set
     */
    public void setModoCobro(List<SelectItem> modoCobro) {
        this.modoCobro = modoCobro;
    }

    /**
     * @return the grupoServicio
     */
    public List<SelectItem> getGrupoServicio() {
        return grupoServicio;
    }

    /**
     * @param grupoServicio
     *            the grupoServicio to set
     */
    public void setGrupoServicio(List<SelectItem> grupoServicio) {
        this.grupoServicio = grupoServicio;
    }

    /**
     * @return the tipoConcepto
     */
    public List<SelectItem> getTipoConcepto() {
        return tipoConcepto;
    }

    /**
     * @param tipoConcepto
     *            the tipoConcepto to set
     */
    public void setTipoConcepto(List<SelectItem> tipoConcepto) {
        this.tipoConcepto = tipoConcepto;
    }

    /**
     * @return the rootServ
     */
    public TreeNode getRootServ() {
        return rootServ;
    }

    /**
     * @param rootServ
     *            the rootServ to set
     */
    public void setRootServ(TreeNode rootServ) {
        this.rootServ = rootServ;
    }

}
