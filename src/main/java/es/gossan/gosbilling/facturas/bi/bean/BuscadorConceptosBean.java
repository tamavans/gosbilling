package es.gossan.gosbilling.facturas.bi.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.business.IConceptosCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.ConceptosCODTO;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

/**
 * Buscador para la gestión de los conceptos
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscadorConceptosBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2991698188309064497L;

    private static Logger logger = Logger.getLogger(BuscadorConceptosBean.class);

    private IConceptosBIBusiness conceptosBIBusiness;
    private IConceptosCOBusiness conceptosCOBusiness;
    private IProductoGEBusiness productoGEBusiness;

    private List<ConceptosBIDTO> list;

    private ConceptosBIDTO selected;
    private ConceptosBIDTO filtro = null;

    private List<SelectItem> productos;
    private List<SelectItem> tipo;
    private List<SelectItem> cobros;
    private List<SelectItem> cuentaContable;
    private List<SelectItem> activo;
    private List<SelectItem> cargoAbono;
    private List<SelectItem> moduloOrigen;
    private List<SelectItem> modoCargo;
    private int size = 0;

    @Override
    public void init() {
        filtro = new ConceptosBIDTO();
        filtro.setProducto(new ProductoGEDTO());
        filtro.setConceptoCobros(new ConceptosCODTO());
        try {
            cobros = UtilsEnum.instance.parser2SelectItem(conceptosCOBusiness.findAll(null));
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));

            // 1-Impuesto, 2-Descuento, 3- Cargo
            tipo = new ArrayList<SelectItem>();
            for (int i = 1; i <= 3; i++) {
                tipo.add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_TIPOS + i)));
            }

            activo = new ArrayList<SelectItem>();
            activo.add(new SelectItem(0l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO)));
            activo.add(new SelectItem(1l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI)));

            cargoAbono = new ArrayList<SelectItem>();
            cargoAbono.add(new SelectItem(0l,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_ABONO_CARGO + "0")));// 0 abono
            cargoAbono.add(new SelectItem(1l,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_ABONO_CARGO + "1")));// 1 cargo

            moduloOrigen = new ArrayList<SelectItem>();
            for (long i = 1; i <= 7; i++) {
                moduloOrigen.add(new SelectItem(i,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_MODULOS + String.valueOf(i))));
            }

            List<Long> cuentas = conceptosBIBusiness.obtenerCtaContables(null);
            cuentaContable = new ArrayList<SelectItem>();
            if (cuentas != null && !cuentas.isEmpty()) {
                for (Long cta : cuentas) {
                    cuentaContable.add(new SelectItem(cta, String.valueOf(cta)));
                }
            }

            modoCargo = new ArrayList<SelectItem>();
            modoCargo.add(
                    new SelectItem(0l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_MODO_CARGO + "0")));
            modoCargo.add(
                    new SelectItem(1l, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONCEPTOS_FACTURACION_MODO_CARGO + "1")));

        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void buscar(ActionEvent evt) {
        try {
            size = 0;
            if (!StringUtils.isBlank(filtro.getName())) {
                filtro.setName("%" + filtro.getName() + "%");
            } else {
                filtro.setName(null);
            }
            list = conceptosBIBusiness.find(filtro);
            if (list != null) {
                size = list.size();
            }
            if (size == 0) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
            }
        } catch (BusinessException e) {
            list = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar(ActionEvent evt) {
        if (selected != null && selected.getId() != null) {
            try {
                conceptosBIBusiness.delete(selected);
                list.remove(selected);
                if (size > 0) {
                    size--;
                }
            } catch (BusinessException e) {
                list = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public String redireccionar() {
        if (selected != null && selected.getId() != null) {
            return StaticRed.EDITAR_CONCEPTOS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + String.valueOf(selected.getId());
        }
        return null;
    }

    public void openNewTab() {
        if (selected != null)
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.EDITAR_CONCEPTOS
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + String.valueOf(selected.getId()));
    }

    /**
     * @return the conceptosBIBusiness
     */
    public IConceptosBIBusiness getConceptosBIBusiness() {
        return conceptosBIBusiness;
    }

    /**
     * @param conceptosBIBusiness
     *            the conceptosBIBusiness to set
     */
    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    /**
     * @return the conceptosCOBusiness
     */
    public IConceptosCOBusiness getConceptosCOBusiness() {
        return conceptosCOBusiness;
    }

    /**
     * @param conceptosCOBusiness
     *            the conceptosCOBusiness to set
     */
    public void setConceptosCOBusiness(IConceptosCOBusiness conceptosCOBusiness) {
        this.conceptosCOBusiness = conceptosCOBusiness;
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
     * @return the list
     */
    public List<ConceptosBIDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ConceptosBIDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public ConceptosBIDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(ConceptosBIDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the filtro
     */
    public ConceptosBIDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(ConceptosBIDTO filtro) {
        this.filtro = filtro;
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
     * @return the tipo
     */
    public List<SelectItem> getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(List<SelectItem> tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the cobros
     */
    public List<SelectItem> getCobros() {
        return cobros;
    }

    /**
     * @param cobros
     *            the cobros to set
     */
    public void setCobros(List<SelectItem> cobros) {
        this.cobros = cobros;
    }

    /**
     * @return the cuentaContable
     */
    public List<SelectItem> getCuentaContable() {
        return cuentaContable;
    }

    /**
     * @param cuentaContable
     *            the cuentaContable to set
     */
    public void setCuentaContable(List<SelectItem> cuentaContable) {
        this.cuentaContable = cuentaContable;
    }

    /**
     * @return the cargoAbono
     */
    public List<SelectItem> getCargoAbono() {
        return cargoAbono;
    }

    /**
     * @param cargoAbono
     *            the cargoAbono to set
     */
    public void setCargoAbono(List<SelectItem> cargoAbono) {
        this.cargoAbono = cargoAbono;
    }

    /**
     * @return the moduloOrigen
     */
    public List<SelectItem> getModuloOrigen() {
        return moduloOrigen;
    }

    /**
     * @param moduloOrigen
     *            the moduloOrigen to set
     */
    public void setModuloOrigen(List<SelectItem> moduloOrigen) {
        this.moduloOrigen = moduloOrigen;
    }

    /**
     * @return the activo
     */
    public List<SelectItem> getActivo() {
        return activo;
    }

    /**
     * @param activo
     *            the activo to set
     */
    public void setActivo(List<SelectItem> activo) {
        this.activo = activo;
    }

    /**
     * @return the modoCargo
     */
    public List<SelectItem> getModoCargo() {
        return modoCargo;
    }

    /**
     * @param modoCargo
     *            the modoCargo to set
     */
    public void setModoCargo(List<SelectItem> modoCargo) {
        this.modoCargo = modoCargo;
    }

    /**
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * @param size
     *            the size to set
     */
    public void setSize(int size) {
        this.size = size;
    }

}
