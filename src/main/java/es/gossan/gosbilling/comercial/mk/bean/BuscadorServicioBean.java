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
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;

/**
 * Proceso Crear Cuota
 * 
 * Proceso Crear Paquete
 * 
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscadorServicioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;
    private static Logger logger = Logger.getLogger(BuscadorServicioBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IProductoGEBusiness productoGEBusiness;
    private IServiciosMKBusiness serviciosMKBusiness;

    private List<ServiciosMKDTO> list = null;
    private List<ServiciosMKDTO> selected = null;
    private ServiciosMKDTO filtro = null;

    private List<SelectItem> productos;
    private boolean init = false;

    @Override
    public void init() {
        if (ofertaComercialWorkFlow.getOperacion() != null) {

            filtro = new ServiciosMKDTO();
            filtro.setProducto(new ProductoGEDTO());
            // Setear el titulo
            switch (ofertaComercialWorkFlow.getOperacion()) {
                case CREAR_PAQUETE:
                case MODIFICAR_PAQUETE:
                    filtro.setNoPaquete(ofertaComercialWorkFlow.getPaquete().getId());
                    filtro.setVigencia(Boolean.TRUE);
                    break;
                default:
                    filtro.setPaquete(ofertaComercialWorkFlow.getPaquete().getId());
            }

            ofertaComercialWorkFlow
                    .setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P04B_PASO));

            ofertaComercialWorkFlow.addPaginaActual(StaticRed.BUSCAR_SERVICIO);

            ofertaComercialWorkFlow.setVisibleFinalizar(false);
            ofertaComercialWorkFlow.setVisibleSiguiente(true);
            ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
                @Override
                public int action() {
                    return BuscadorServicioBean.this.accionSiguiente();
                }
            });

            try {
                // inicializar combos
                productos = UtilsEnum.instance.parser2SelectItem(productoGEBusiness.findAll(null));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }

    }

    public void onload(ComponentSystemEvent event) {
        if (!init) {
            init = true;
            try {
                ServiciosMKDTO serv = new ServiciosMKDTO();
                switch (ofertaComercialWorkFlow.getOperacion()) {
                    case CREAR_PAQUETE:
                    case MODIFICAR_PAQUETE:
                        serv.setNoPaquete(ofertaComercialWorkFlow.getPaquete().getId());
                        serv.setVigencia(Boolean.TRUE);
                        break;
                    default:
                        serv.setPaquete(ofertaComercialWorkFlow.getPaquete().getId());
                        break;
                }

                list = serviciosMKBusiness.find(serv);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private int accionSiguiente() {
        int outcome = -1;
        try {
            if (selected == null || selected.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P04B_VAL)));
            } else {
                boolean encontrado = false;

                String nombreServicio = null;
                if (ofertaComercialWorkFlow.getPaquete().getServicios() != null) {
                    for (PaqueteServicioMKDTO item : ofertaComercialWorkFlow.getPaquete().getServicios()) {
                        for (ServiciosMKDTO serv : selected) {
                            if (item.getServicio() != null && item.getServicio().getId() != null && item.getServicio().getId().equals(serv.getId())) {
                                encontrado = true;
                                nombreServicio = serv.getName();
                                break;
                            }
                        }
                        if (encontrado) {
                            break;
                        }
                    }
                }

                if (!encontrado) {

                    if (ofertaComercialWorkFlow.getPaquete().getId() != null) {
                        List<PaqueteServicioMKDTO> plist = null;
                        PaqueteServicioMKDTO filtro = null;
                        boolean error = false;

                        ofertaComercialWorkFlow.setServicio(new ArrayList<PaqueteServicioMKDTO>());

                        for (ServiciosMKDTO item : selected) {

                            filtro = new PaqueteServicioMKDTO();
                            filtro.setPaquete(ofertaComercialWorkFlow.getPaquete());
                            filtro.setServicio(new ServiciosMKDTO());
                            filtro.getServicio().setId(item.getId());
                            filtro.setFiltrarBaja(true);// no contamos con aquellos servicios que estan dados de baja.
                            plist = paqueteServicioMKBusiness.find(filtro);

                            if (plist == null || plist.isEmpty()) {
                                filtro = new PaqueteServicioMKDTO();
                                filtro.setServicio(item);
                                ofertaComercialWorkFlow.getServicio().add(filtro);
                                filtro = null;
                            } else {
                                error = true;
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                                FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P04B_VALEXISTE, item.getName())));
                            }
                        }

                        if (error) {
                            ofertaComercialWorkFlow.getServicio().clear();
                            outcome = -1;
                        } else {
                            outcome = 0;
                        }

                    } else {
                        ofertaComercialWorkFlow.setServicio(new ArrayList<PaqueteServicioMKDTO>());
                        PaqueteServicioMKDTO pserv = null;
                        for (ServiciosMKDTO item : selected) {
                            pserv = new PaqueteServicioMKDTO();
                            pserv.setServicio(item);
                            ofertaComercialWorkFlow.getServicio().add(pserv);
                        }
                        outcome = 0;
                    }
                } else {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_CUOTA_P04B_VALEXISTE, nombreServicio)));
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

        return outcome;
    }

    public void buscar(ActionEvent evt) {
        try {
            if (StringUtils.isBlank(filtro.getName())) {
                filtro.setName(null);
            } else {
                filtro.setName("%" + filtro.getName() + "%");
            }
            list = serviciosMKBusiness.find(filtro);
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
     * @return the selected
     */
    public List<ServiciosMKDTO> getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(List<ServiciosMKDTO> selected) {
        this.selected = selected;
    }

    /**
     * @return the filtro
     */
    public ServiciosMKDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(ServiciosMKDTO filtro) {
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
     * @return the init
     */
    public boolean isInit() {
        return init;
    }

    /**
     * @param init
     *            the init to set
     */
    public void setInit(boolean init) {
        this.init = init;
    }

    /**
     * @return the paqueteServicioMKBusiness
     */
    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    /**
     * @param paqueteServicioMKBusiness
     *            the paqueteServicioMKBusiness to set
     */
    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

}
