package es.gossan.gosbilling.almacen.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCATArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCATArticulosCCDTO;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.faces.model.SelectItem;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerIVArticulosCCBean extends CRUDBean<IVArticulosCCDTO, IIVArticulosCCBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;

    /**
     * log4classs
     */
    public static final Logger log = Logger.getLogger(ManagerIVArticulosCCBean.class);

    /**
     * Negocio acceso a los tipos de conceptos.
     */
    private IConceptosBIBusiness conceptosBIBusiness;
    private IGRPServicioBIBusiness grpServicioBIBusiness;
    private IProductoGEBusiness productoGEBusiness;
    private IIVCATArticulosCCBusiness ivCATArticulosCCBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<SelectItem> biConceptos;
    private List<IVArticulosCCDTO> filteredValue;
    private List<SelectItem> grupoServicio;
    private List<SelectItem> productos;
    private List<SelectItem> categorias;
    private long numAtributos = 1l;
    private Long codCtacontable;

    @Override
    public void init() {

        setList(new ArrayList<IVArticulosCCDTO>());
        try {
            biConceptos = UtilsEnum.instance.parser2SelectItem(conceptosBIBusiness.getComboConceptos());
            grupoServicio = UtilsEnum.instance.parser2SelectItem(grpServicioBIBusiness.findAll(null));
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
            categorias = UtilsEnum.instance.parser2SelectItem(ivCATArticulosCCBusiness.findAll(null));

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NUM_ATRIBUTOS_ARTICULOS_DEF);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    numAtributos = Long.parseLong(param.getValor());
                } catch (Exception e) {
                    numAtributos = 1;
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CTA_CONTABLE_DEFECTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    codCtacontable = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    codCtacontable = null;
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        clean(null);
        super.find();
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        setDto(new IVArticulosCCDTO());
        getDto().setCategoria(new IVCATArticulosCCDTO());
        getDto().setConcepto(new ConceptosBIDTO());
        getDto().setNumAtributos(numAtributos);
        getDto().setCodCtacontable(codCtacontable);

        setCriteria(new IVArticulosCCDTO());
    }

    public void handleConcepto() {
        if (getDto().getConcepto() != null && getDto().getConcepto().getId() != null) {
            getDto().setCodGrupoServicio(null);
            getDto().setCodProducto(null);
            getDto().setCodCtacontable(null);
        } else {
            getDto().setCodCtacontable(codCtacontable);
        }
    }

    @Override
    public void prepareModify() {
        super.prepareModify();

        if (getDto() != null) {
            if (getDto().getConcepto() == null) {
                getDto().setConcepto(new ConceptosBIDTO());
            }
            if (getDto().getCategoria() == null) {
                getDto().setCategoria(new IVCATArticulosCCDTO());
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        try {
            switch (ope) {
                case SAVE:
                case UPDATE:
                    biConceptos = UtilsEnum.instance.parser2SelectItem(conceptosBIBusiness.getComboConceptos());
                case DELETE:
                    setDto(new IVArticulosCCDTO());
                    getDto().setConcepto(new ConceptosBIDTO());
                    getDto().setCategoria(new IVCATArticulosCCDTO());
                    getDto().setNumAtributos(1l);
                    getDto().setCodCtacontable(codCtacontable);
                    find();
                    break;

                default:
                    break;
            }
        } catch (BusinessException e) {
            log.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            log.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    public void actualizarNombreConcepto(AjaxBehaviorEvent evt) {
        String name = getDto().getName();
        if (StringUtils.isBlank(name)) {
            name = "";
        }
        if (!StringUtils.isBlank(getDto().getTxtMarca())) {
            name += " " + StringUtils.trim(getDto().getTxtMarca());
        }
        if (!StringUtils.isBlank(getDto().getTxtModelo())) {
            name += " " + StringUtils.trim(getDto().getTxtModelo());
        }
        getDto().getConcepto().setName(StringUtils.substring(name, 0, 255));
    }

    public void handleIdentifAbonado() {
        if (getDto().isBidentificadorAbonado()) {
            getDto().setNumAtributos(1l);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return log;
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
     * @return the biConceptos
     */
    public List<SelectItem> getBiConceptos() {
        return biConceptos;
    }

    /**
     * @param biConceptos
     *            the biConceptos to set
     */
    public void setBiConceptos(List<SelectItem> biConceptos) {
        this.biConceptos = biConceptos;
    }

    /**
     * @return the filteredValue
     */
    public List<IVArticulosCCDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<IVArticulosCCDTO> filteredValue) {
        this.filteredValue = filteredValue;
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
     * @return the categorias
     */
    public List<SelectItem> getCategorias() {
        return categorias;
    }

    /**
     * @param categorias
     *            the categorias to set
     */
    public void setCategorias(List<SelectItem> categorias) {
        this.categorias = categorias;
    }

    /**
     * @return the ivCATArticulosCCBusiness
     */
    public IIVCATArticulosCCBusiness getIvCATArticulosCCBusiness() {
        return ivCATArticulosCCBusiness;
    }

    /**
     * @param ivCATArticulosCCBusiness
     *            the ivCATArticulosCCBusiness to set
     */
    public void setIvCATArticulosCCBusiness(IIVCATArticulosCCBusiness ivCATArticulosCCBusiness) {
        this.ivCATArticulosCCBusiness = ivCATArticulosCCBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
