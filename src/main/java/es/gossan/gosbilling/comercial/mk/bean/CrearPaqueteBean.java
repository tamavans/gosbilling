package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;

/**
 * Proceso Crear Cuota Proceso Crear Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CrearPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private static final Logger logger = Logger.getLogger(CrearPaqueteBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IProductoGEBusiness productoGEBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private IParamGSBusiness paramGSBusiness;
    private GossanUserDetailsManager userDetails;

    private boolean init = false;
    private List<SelectItem> productos;
    private List<SelectItem> impresiones;
    private List<SelectItem> dominios;
    private boolean tasaAutodeclaracionVisible;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P02A_PASO));
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.CREAR_PAQUETE);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearPaqueteBean.this.accionSiguiente();
            }
        });

        try {
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAQUETE_GRP_IMPRESION_ACTIVO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                impresiones = UtilsEnum.instance.parser2SelectItem(grpImpresionBusiness.findAll(null));
            }

            tasaAutodeclaracionVisible = paramGSBusiness
                    .obtenerParametro(FinalParamGSEnum.CREAR_MODIFICAR_PAQUETE_TASA_AUTODECLARACION_VISIBLE) != null;

            dominios = new ArrayList<>();
            List<DomainDTO> daux = userDetails.obtenerDominios();
            if (daux != null && !daux.isEmpty()) {
                for (DomainDTO d : daux) {
                    dominios.add(new SelectItem(d.getId(), d.getName()));
                }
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

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void onload(ComponentSystemEvent event) {
        if (!init) {
            ofertaComercialWorkFlow.setPaquete(new PaquetesMKDTO());
            ofertaComercialWorkFlow.getPaquete().setFecDesde(new Date());
            ofertaComercialWorkFlow.getPaquete().setProducto(new ProductoGEDTO());
            init = true;
        }
    }

    private int accionSiguiente() {
        int outcome = -1;
        if (ofertaComercialWorkFlow.getPaquete() == null || StringUtils.isBlank(ofertaComercialWorkFlow.getPaquete().getName())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P02A_VAL_NOMBRE)));
        } else {
            if (ofertaComercialWorkFlow.getPaquete().getFecDesde() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P02A_VAL_FDESDE)));
            } else {
                outcome = 0;
            }
        }

        return outcome;
    }

    public OfertaComercialWorkFlow getOfertaComercialWorkFlow() {
        return ofertaComercialWorkFlow;
    }

    public void setOfertaComercialWorkFlow(OfertaComercialWorkFlow ofertaComercialWorkFlow) {
        this.ofertaComercialWorkFlow = ofertaComercialWorkFlow;
    }

    public void setProductoGEBusiness(IProductoGEBusiness productoGEBusiness) {
        this.productoGEBusiness = productoGEBusiness;
    }

    public List<SelectItem> getProductos() {
        return productos;
    }

    public void setProductos(List<SelectItem> productos) {
        this.productos = productos;
    }

    public final void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public final List<SelectItem> getImpresiones() {
        return impresiones;
    }

    public final void setImpresiones(List<SelectItem> impresiones) {
        this.impresiones = impresiones;
    }

    public GossanUserDetailsManager getUserDetails() {
        return userDetails;
    }

    public void setUserDetails(GossanUserDetailsManager userDetails) {
        this.userDetails = userDetails;
    }

    public List<SelectItem> getDominios() {
        return dominios;
    }

    public void setDominios(List<SelectItem> dominios) {
        this.dominios = dominios;
    }

    public boolean isTasaAutodeclaracionVisible() {
        return tasaAutodeclaracionVisible;
    }

    public void setTasaAutodeclaracionVisible(boolean tasaAutodeclaracionVisible) {
        this.tasaAutodeclaracionVisible = tasaAutodeclaracionVisible;
    }

}
