package es.gossan.gosbilling.facturas.bi.bean;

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
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.cobros.co.business.IConceptosCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.ConceptosCODTO;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

/**
 * buscador para popup de conceptos.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscarConceptos extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2673540427603168210L;
    private Logger logger = Logger.getLogger(BuscarConceptos.class);

    private IConceptosBIBusiness conceptosBIBusiness;
    private IProductoGEBusiness productoGEBusiness;
    private IConceptosCOBusiness conceptosCOBusiness;

    private List<SelectItem> conceptoCobros;
    private List<SelectItem> productos;

    private ConceptosBIDTO filtro;
    private ConceptosBIDTO selected;
    private List<ConceptosBIDTO> list;
    private CallBackAction cbAction;

    private boolean mostrar;
    private boolean bloquearConceptoCobro = false;

    @Override
    public void init() {
        filtro = new ConceptosBIDTO();
        filtro.setConceptoCobros(new ConceptosCODTO());
        filtro.setProducto(new ProductoGEDTO());
        mostrar = false;
        try {
            conceptoCobros = UtilsEnum.instance.parser2SelectItem(conceptosCOBusiness.findAll(null));
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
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

    public void abrir(CallBackAction cbAction) {
        mostrar = true;
        selected = null;
        this.cbAction = cbAction;
    }

    public void cerrar() {
        mostrar = false;
    }

    public void seleccionar(ActionEvent evt) {
        mostrar = false;
        if (cbAction != null) {
            cbAction.action();
        }
    }

    public void buscar(ActionEvent evt) {
        try {
            if (StringUtils.isBlank(filtro.getName())) {
                filtro.setName(null);
            } else {
                filtro.setName("%" + filtro.getName() + "%");
            }
            list = conceptosBIBusiness.find(filtro);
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
     * @return the logger
     */
    public Logger getLogger() {
        return logger;
    }

    /**
     * @param logger
     *            the logger to set
     */
    public void setLogger(Logger logger) {
        this.logger = logger;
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
     * @return the cbAction
     */
    public CallBackAction getCbAction() {
        return cbAction;
    }

    /**
     * @param cbAction
     *            the cbAction to set
     */
    public void setCbAction(CallBackAction cbAction) {
        this.cbAction = cbAction;
    }

    /**
     * @return the mostrar
     */
    public boolean isMostrar() {
        return mostrar;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(boolean mostrar) {
        this.mostrar = mostrar;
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
     * @return the conceptoCobros
     */
    public List<SelectItem> getConceptoCobros() {
        return conceptoCobros;
    }

    /**
     * @param conceptoCobros
     *            the conceptoCobros to set
     */
    public void setConceptoCobros(List<SelectItem> conceptoCobros) {
        this.conceptoCobros = conceptoCobros;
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
     * @return the bloquearConceptoCobro
     */
    public boolean isBloquearConceptoCobro() {
        return bloquearConceptoCobro;
    }

    /**
     * @param bloquearConceptoCobro
     *            the bloquearConceptoCobro to set
     */
    public void setBloquearConceptoCobro(boolean bloquearConceptoCobro) {
        this.bloquearConceptoCobro = bloquearConceptoCobro;
    }

}
