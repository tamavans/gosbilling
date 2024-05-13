package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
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
import es.gossan.gosbilling.comercial.mk.business.IPaqueteGRPImpresionMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteGRPImpresionMKDTO;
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
 * Proceso Modificar paquete
 */

public class EditarDatosPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 498585576972187111L;
    private static final Logger logger = Logger.getLogger(EditarDatosPaqueteBean.class);

    private IProductoGEBusiness productoGEBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    private GossanUserDetailsManager userDetails;

    private PaquetesMKDTO paquete;
    private List<SelectItem> productos;
    private List<SelectItem> impresiones;
    private List<SelectItem> dominios = null;
    private boolean tasaAutodeclaracionVisible;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_DATOS_PAQUETES_TITLE));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.MODIFICAR_DATOS_PAQUETE);

        ofertaComercialWorkFlow.setVisibleFinalizar(true);
        ofertaComercialWorkFlow.setVisibleSiguiente(false);
        ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
            @Override
            public int action() {
                return EditarDatosPaqueteBean.this.accionFinalizar();
            }
        });
        ofertaComercialWorkFlow.setEstado(ofertaComercialWorkFlow.getNumPasos() - 2);
        paquete = ofertaComercialWorkFlow.getPaquete();
        if (paquete.getProducto() == null) {
            paquete.setProducto(new ProductoGEDTO());
        }
        try {
            productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAQUETE_GRP_IMPRESION_ACTIVO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                impresiones = UtilsEnum.instance.parser2SelectItem(grpImpresionBusiness.findAll(null));
                obtenerDatosGRPImpresion();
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
        } catch (Exception ex) {
            logger.error(ex);
            productos = null;
        }
    }

    private void obtenerDatosGRPImpresion() throws BusinessException, RuleException {
        if (paquete != null && paquete.getId() != null) {
            List<PaqueteGRPImpresionMKDTO> list = paqueteGRPImpresionMKBusiness.find(new PaqueteGRPImpresionMKDTO().setCodPaquete(paquete.getId()));
            if (list != null) {
                List<Long> idgrpimp = new ArrayList<>();
                for (PaqueteGRPImpresionMKDTO i : list) {
                    idgrpimp.add(i.getCodGRPImpresion());
                }

                if (!idgrpimp.isEmpty()) {
                    paquete.setImpresiones(idgrpimp.toArray(new Long[] {}));
                } else {
                    paquete.setImpresiones(null);
                }
            }
        }
    }

    public void onload(ComponentSystemEvent event) {
        // Método utilizados para realizar operaciones después de la carga de la pantalla.
    }

    private int accionFinalizar() {
        int value = -1;

        if (validarPaquete(paquete)) {
            try {
                paquetesMKBusiness.modify(paquete);
                value = 0;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return value;
    }

    private boolean validarPaquete(PaquetesMKDTO dto) {
        boolean valido = true;

        if (StringUtils.isBlank(dto.getName())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_DATOS_PAQUETES_VALIDAR_NOMBRE)));
        }

        if (dto.getProducto() == null || dto.getProducto().getId() == null) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_DATOS_PAQUETES_VALIDAR_PRODUCTO)));
        }

        return valido;
    }

    public OfertaComercialWorkFlow getOfertaComercialWorkFlow() {
        return ofertaComercialWorkFlow;
    }

    public void setOfertaComercialWorkFlow(OfertaComercialWorkFlow ofertaComercialWorkFlow) {
        this.ofertaComercialWorkFlow = ofertaComercialWorkFlow;
    }

    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public final IProductoGEBusiness getProductoGEBusiness() {
        return productoGEBusiness;
    }

    public final void setProductoGEBusiness(IProductoGEBusiness productoGEBusiness) {
        this.productoGEBusiness = productoGEBusiness;
    }

    public final void setProductos(List<SelectItem> productos) {
        this.productos = productos;
    }

    public final List<SelectItem> getProductos() {
        return productos;
    }

    public final IGRPImpresionBusiness getGrpImpresionBusiness() {
        return grpImpresionBusiness;
    }

    public final void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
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

    public final IPaqueteGRPImpresionMKBusiness getPaqueteGRPImpresionMKBusiness() {
        return paqueteGRPImpresionMKBusiness;
    }

    public final void setPaqueteGRPImpresionMKBusiness(IPaqueteGRPImpresionMKBusiness paqueteGRPImpresionMKBusiness) {
        this.paqueteGRPImpresionMKBusiness = paqueteGRPImpresionMKBusiness;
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
