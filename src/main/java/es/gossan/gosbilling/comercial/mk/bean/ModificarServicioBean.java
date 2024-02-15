package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.facturas.bi.bean.ModoCobroEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;

/**
 * Proceso Crear Cuota
 * 
 * Proceso Crear Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ModificarServicioBean extends BasicBean {

    private static final String TOKEN_MONTH = "%MONTH%";
    private static final String TOKEN_MONTH3 = "%MONTH3%";
    private static final String TOKEN_TERMINAL = "%TXT_TERMINAL%";
    private static final String TOKEN = ", ";
    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    private static Logger logger = Logger.getLogger(ModificarServicioBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IServiciosMKBusiness serviciosMKBusiness;
    private IProductoGEBusiness productoGEBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;
    private IParamGSBusiness paramGSBusiness;

    private List<ServiciosMKDTO> list = null;

    private ParamGSDTO param = null;
    private List<SelectItem> productos;
    private List<SelectItem> modoCobro;
    private List<SelectItem> tipoConcepto;
    private List<SelectItem> grupoServicio; // lo necesita la patnalla por que se usa tanto para alta/modificación.

    @Override
    public void init() {

        List<PaqueteServicioMKDTO> pserv = null;
        ServiciosMKDTO servicio;

        ofertaComercialWorkFlow
                .setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_SERVICIO_TITLE));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.MODIFICAR_SERVICIO);

        if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_SERVICIOS.getValue()) {
            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setVisibleSiguiente(false);
            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    return ModificarServicioBean.this.accionSiguiente();
                }
            });
        } else {
            ofertaComercialWorkFlow.setVisibleFinalizar(false);
            ofertaComercialWorkFlow.setVisibleSiguiente(true);
            ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
                @Override
                public int action() {
                    return ModificarServicioBean.this.accionSiguiente();
                }
            });
        }

        list = new ArrayList<ServiciosMKDTO>();

        try {
            pserv = ofertaComercialWorkFlow.getServicio();
            if (pserv != null && !pserv.isEmpty()) {
                List<String> nombres = null;
                StringBuilder sbuild = null;
                for (PaqueteServicioMKDTO item : pserv) {
                    servicio = serviciosMKBusiness.findById(item.getServicio());
                    nombres = serviciosMKBusiness.obtenerPaquetes(servicio);

                    if (servicio.getConceptoCargo() != null && servicio.getConceptoCargo().getId() != null) {
                        try {
                            servicio.setConceptoCargo(conceptosBIBusiness.findById(servicio.getConceptoCargo()));
                            servicio.setConceptoCargoDevolucion(conceptosBIBusiness.findById(servicio.getConceptoCargoDevolucion()));
                            servicio.setConceptoDescuento(conceptosBIBusiness.findById(servicio.getConceptoDescuento()));
                            servicio.setConceptoDescuentoDevolucion(conceptosBIBusiness.findById(servicio.getConceptoDescuentoDevolucion()));
                        } catch (RuleException re) {
                            logger.debug(re.getMessage(), re);
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                        }
                    }

                    if (nombres != null && !nombres.isEmpty()) {
                        sbuild = new StringBuilder();
                        for (String ele : nombres) {
                            sbuild.append(ele).append(TOKEN);
                        }
                    }

                    if (sbuild != null && sbuild.length() > TOKEN.length()) {
                        servicio.setDescription(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_SERVICIO_AVISO,
                                        sbuild.substring(0, sbuild.length() - TOKEN.length())));
                        sbuild = null;
                    }

                    servicio.setAnadirEtiquetaMes(servicio.getConceptoCargo() != null && !StringUtils.isBlank(servicio.getConceptoCargo().getName())
                            && StringUtils.contains(servicio.getConceptoCargo().getName(), TOKEN_MONTH));

                    servicio.setAnadirEtiquetaTriMes(
                            servicio.getConceptoCargo() != null && !StringUtils.isBlank(servicio.getConceptoCargo().getName())
                                    && StringUtils.contains(servicio.getConceptoCargo().getName(), TOKEN_MONTH3));

                    servicio.setAnadirEtiquetaAbonado(
                            servicio.getConceptoCargo() != null && !StringUtils.isBlank(servicio.getConceptoCargo().getName())
                                    && StringUtils.contains(servicio.getConceptoCargo().getName(), TOKEN_TERMINAL));

                    if (servicio.getConceptoCargo() != null && servicio.getConceptoCargo().getIndAdelantado() != null) {
                        servicio.setIndAdelantado(servicio.getConceptoCargo().getIndAdelantado().intValue());
                    }

                    servicio.setOldName(servicio.getName());
                    list.add(servicio);
                }
            }

            // inicializar combos
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
            // grupoServicio = UtilsEnum.instance.parser2SelectItem(grpServicioBIBusiness.findAll(null));

            modoCobro = new ArrayList<SelectItem>();
            modoCobro.add(new SelectItem(ModoCobroEnum.ADELANTADO.getValor(), ModoCobroEnum.ADELANTADO.getMessage()));
            modoCobro.add(new SelectItem(ModoCobroEnum.VENCIDO.getValor(), ModoCobroEnum.VENCIDO.getMessage()));

            tipoConcepto = new ArrayList<SelectItem>();
            tipoConcepto.add(new SelectItem(TipoConcepto.CARGOS.getValue(), UtilsMessagesEnum.instance.getMessage(
                    FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ALTA_SERVICIO_TIPO_SERVICIO + String.valueOf(TipoConcepto.CARGOS.getValue()))));
            tipoConcepto.add(new SelectItem(TipoConcepto.DESCUENTO.getValue(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ALTA_SERVICIO_TIPO_SERVICIO
                            + String.valueOf(TipoConcepto.DESCUENTO.getValue()))));

            if (list != null && !list.isEmpty()) {
                GRPServicioConceptoDTO grpFiltro = new GRPServicioConceptoDTO();
                for (ServiciosMKDTO item : list) {
                    grpFiltro.setConcepto(item.getConceptoCargo());
                    item.getConceptoCargo().setGrpservicios(grpServicioConceptoBusiness.find(grpFiltro));
                }
                grpFiltro = null;
            }
            // dto.setConceptoCargo(conceptosBIBusiness.findById(dto.getConceptoCargo()));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CUENTA_CONTABLE_OBLIGATORIA);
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

        if (list != null && !list.isEmpty()) {
            boolean error = false;
            for (ServiciosMKDTO item : list) {
                if (!validarServicio(item)) {
                    error = true;
                }
            }
            if (!error) {
                try {
                    serviciosMKBusiness.modifyAll(list);
                    outcome = 0;
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
            }
        }
        return outcome;
    }

    private boolean validarServicio(ServiciosMKDTO dto) {
        if (dto == null || StringUtils.isBlank(dto.getName())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_NOMBRE)));
        } else {
            if (dto.getProducto() == null || dto.getProducto().getId() == null || dto.getProducto().getId() <= 0) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_PRODUCTO)));
            } else {
                if (dto.getFecDesde() == null) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_FEC_DESDE)));
                } else {
                    if (dto.getCodCtacontable() != null && param != null && !StringUtils.isBlank(param.getValor())) {
                        int max = 3;
                        try {
                            max = Integer.parseInt(param.getValor());
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                            max = 3;
                        }

                        if (dto.getCodCtacontable() == null || String.valueOf(dto.getCodCtacontable()).trim().length() < max) {
                            FacesContext.getCurrentInstance()
                                    .addMessage(null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                                    dto.getName() + ": "
                                                            + UtilsMessagesEnum.instance.getMessage(
                                                                    FinalKeyPropertiesEnum.BUSINESS_CONCEPTOS_FACTURACION_VAL_CTA_CONTABLE,
                                                                    String.valueOf(max))));
                            return false;
                        }
                    }
                    return true;
                }
            }
        }

        return false;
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
     * @return the list
     */
    public List<ServiciosMKDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ServiciosMKDTO> list) {
        this.list = list;
    }

    /**
     * @return the grpServicioConceptoBusiness
     */
    public IGRPServicioConceptoBusiness getGrpServicioConceptoBusiness() {
        return grpServicioConceptoBusiness;
    }

    /**
     * @param grpServicioConceptoBusiness
     *            the grpServicioConceptoBusiness to set
     */
    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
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
