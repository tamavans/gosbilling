package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * View que ayuda al usuario a configurar una oferta a partir de los servicios del paquete.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CrearOfertaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -9011078074933652533L;
    private static final Logger logger = Logger.getLogger(CrearOfertaBean.class);

    private IServiciosMKBusiness serviciosMKBusiness;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    private AgrupacionesMKDTO oferta;
    private List<ServiciosMKDTO> list;
    private ServiciosMKDTO[] selected;

    private Date fechaVigencia;

    private Long numCiclos; // cuando se aplica
    private boolean cuandoAplica; // true - cada ciclo numCiclos = 1, false - cada x

    private Long numCiclosAplicar; // numero de ciclos
    private boolean tiempoAplicacion; // true - siempre numCiclosAplicar = null; false- duarante ...

    private boolean inicializar = false;

    @Override
    public void init() {

        inicializar = false;

        ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_NUEVA));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.CREAR_AGRUPACION_DESCUENTO);

        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearOfertaBean.this.accionSiguiente();
            }
        });

        tiempoAplicacion = true;
        cuandoAplica = true;
        numCiclosAplicar = null;
        numCiclos = 1l;
        GregorianCalendar gc = new GregorianCalendar();
        gc.add(GregorianCalendar.YEAR, -1);
        gc.set(GregorianCalendar.MONTH, GregorianCalendar.JANUARY);
        gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
        fechaVigencia = gc.getTime();
        oferta = new AgrupacionesMKDTO();
    }

    public void onload(ComponentSystemEvent event) {
        PaquetesMKDTO paq = ofertaComercialWorkFlow.getPaquete();
        ServiciosMKDTO filtro = new ServiciosMKDTO();
        filtro.setPaquete(paq.getId());
        if (!inicializar) {
            inicializar = true;
            try {
                list = serviciosMKBusiness.find(filtro);
            } catch (BusinessException e) {
                list = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public int accionSiguiente() {
        int outcome = -1; // -1 no navega por error.

        // TODO: la fecha vigente debe ser igual o superior al fecha actual??
        if (StringUtils.isBlank(oferta.getName())) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.BUSINESS_AGRUPACION_NAME_OBL)));
        } else {
            if (selected == null || selected.length == 0) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_VAL_SERV)));
            } else {
                if (!cuandoAplica && (numCiclos == null || numCiclos.intValue() < 1)) {
                    // Error
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_VAL_NUM_CICLOS)));
                } else {
                    if (!tiempoAplicacion && (numCiclosAplicar == null || numCiclosAplicar.intValue() < 1)) {
                        // Error
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_VAL_NUM_CICLOS_APLICAR)));
                    } else {

                        if (cuandoAplica) {
                            numCiclos = 1l;
                        }

                        if (tiempoAplicacion) {
                            numCiclosAplicar = null;
                        }

                        List<AgrupacionesDescuentosMKDTO> descuentos = new ArrayList<AgrupacionesDescuentosMKDTO>();
                        AgrupacionesDescuentosMKDTO agrdesc = null;
                        for (ServiciosMKDTO serv : selected) {
                            agrdesc = new AgrupacionesDescuentosMKDTO();
                            agrdesc.setAgrupacion(oferta);
                            agrdesc.setCuadrante(new CuadrantesDescuentoMKDTO());
                            agrdesc.getCuadrante().setServicio(serv);
                            agrdesc.setFecDesde(fechaVigencia);
                            agrdesc.getCuadrante().setFecDesde(fechaVigencia);
                            agrdesc.setNumCiclosAplicar(numCiclosAplicar);
                            agrdesc.setNumCiclosDesc(numCiclos);
                            descuentos.add(agrdesc);
                        }

                        this.oferta.setDescuentos(descuentos);
                        ofertaComercialWorkFlow.setOferta(oferta);
                        outcome = 0;
                    }
                }
            }
        }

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
     * @return the oferta
     */
    public AgrupacionesMKDTO getOferta() {
        return oferta;
    }

    /**
     * @param oferta
     *            the oferta to set
     */
    public void setOferta(AgrupacionesMKDTO oferta) {
        this.oferta = oferta;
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
    public ServiciosMKDTO[] getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(ServiciosMKDTO[] selected) {
        this.selected = selected;
    }

    /**
     * @return the fechaVigencia
     */
    public Date getFechaVigencia() {
        return fechaVigencia;
    }

    /**
     * @param fechaVigencia
     *            the fechaVigencia to set
     */
    public void setFechaVigencia(Date fechaVigencia) {
        this.fechaVigencia = fechaVigencia;
    }

    /**
     * @return the numCiclos
     */
    public Long getNumCiclos() {
        return numCiclos;
    }

    /**
     * @param numCiclos
     *            the numCiclos to set
     */
    public void setNumCiclos(Long numCiclos) {
        this.numCiclos = numCiclos;
    }

    /**
     * @return the cuandoAplica
     */
    public boolean isCuandoAplica() {
        return cuandoAplica;
    }

    /**
     * @param cuandoAplica
     *            the cuandoAplica to set
     */
    public void setCuandoAplica(boolean cuandoAplica) {
        this.cuandoAplica = cuandoAplica;
    }

    /**
     * @return the numCiclosAplicar
     */
    public Long getNumCiclosAplicar() {
        return numCiclosAplicar;
    }

    /**
     * @param numCiclosAplicar
     *            the numCiclosAplicar to set
     */
    public void setNumCiclosAplicar(Long numCiclosAplicar) {
        this.numCiclosAplicar = numCiclosAplicar;
    }

    /**
     * @return the tiempoAplicacion
     */
    public boolean isTiempoAplicacion() {
        return tiempoAplicacion;
    }

    /**
     * @param tiempoAplicacion
     *            the tiempoAplicacion to set
     */
    public void setTiempoAplicacion(boolean tiempoAplicacion) {
        this.tiempoAplicacion = tiempoAplicacion;
    }

}
