package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioBIBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.facturas.bi.bean.ModoCobroEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Crear Cuota
 * 
 * Proceso Crear Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CrearServicioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    private static Logger logger = Logger.getLogger(CrearServicioBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IProductoGEBusiness productoGEBusiness;
    private IGRPServicioBIBusiness grpServicioBIBusiness;
    private ServiciosMKDTO dto = null;
    private IParamGSBusiness paramGSBusiness;

    private List<SelectItem> productos;
    private List<SelectItem> modoCobro;
    private List<SelectItem> tipoConcepto;
    private List<SelectItem> grupoServicio;

    private Integer minCtaContable = null;

    @Override
    public void init() {
        // ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
        // .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P01_TITLE));
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P04A_PASO));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.CREAR_SERVICIO);

        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearServicioBean.this.accionSiguiente();
            }
        });

        dto = new ServiciosMKDTO();
        dto.setIndFacturacion(1); // periodico
        dto.setProducto(new ProductoGEDTO());
        dto.setFecDesde(new Date());
        try {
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

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CTA_CONTABLE_DEFECTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    dto.setCodCtacontable(Long.parseLong(param.getValor()));
                } catch (Exception ex) {
                    dto.setCodCtacontable(null);
                    logger.warn(ex.getMessage());
                }
            }

            minCtaContable = null;
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CUENTA_CONTABLE_OBLIGATORIA);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    minCtaContable = Integer.parseInt(param.getValor());
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    minCtaContable = 3;
                }
            }
            param = null;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    /**
     * -1, no avanzar, 0+ acción
     * 
     * @return
     */
    private int accionSiguiente() {
        int outcome = -1;

        if (dto == null || StringUtils.isBlank(dto.getName())) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_NOMBRE)));
        } else {
            if (dto.getProducto() == null || dto.getProducto().getId() == null || dto.getProducto().getId() <= 0) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_PRODUCTO)));
            } else {
                if (dto.getFecDesde() == null) {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_FEC_DESDE)));
                } else {

                    if (minCtaContable != null
                            && (dto.getCodCtacontable() == null || String.valueOf(dto.getCodCtacontable()).trim().length() < minCtaContable)) {
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, dto.getName()
                                        + ": "
                                        + UtilsMessagesEnum.instance.getMessage(
                                                FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_CTA_CONTABLE,
                                                String.valueOf(minCtaContable))));
                    } else {
                        ofertaComercialWorkFlow.setServicio(new ArrayList<PaqueteServicioMKDTO>());
                        PaqueteServicioMKDTO pserv = new PaqueteServicioMKDTO();
                        pserv.setServicio(dto);
                        ofertaComercialWorkFlow.getServicio().add(pserv);
                        outcome = 0;
                    }
                }
            }
        }

        return outcome;
    }

    public void onload(ComponentSystemEvent event) {
    }

    /**
     * @return the ofertaComercialWorkFlow
     */
    public OfertaComercialWorkFlow getOfertaComercialWorkFlow() {
        return ofertaComercialWorkFlow;
    }

    /**
     * @param ofertaComercialWorkFlow
     *            the ofertaComercialWorkFlow to set
     */
    public void setOfertaComercialWorkFlow(OfertaComercialWorkFlow ofertaComercialWorkFlow) {
        this.ofertaComercialWorkFlow = ofertaComercialWorkFlow;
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
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
