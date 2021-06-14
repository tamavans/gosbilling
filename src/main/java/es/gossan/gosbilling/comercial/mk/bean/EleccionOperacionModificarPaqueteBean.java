package es.gossan.gosbilling.comercial.mk.bean;

import java.util.Arrays;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Crear Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class EleccionOperacionModificarPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private static Logger logger = Logger.getLogger(EleccionOperacionModificarPaqueteBean.class);

    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private PaquetesMKDTO paquete;
    private PaqueteServicioMKDTO[] selected;
    private Integer valor;
    private boolean init = false;
    private String filtroIndVisible = "1";
    private List<PaqueteServicioMKDTO> list;
    private PaqueteServicioMKDTO filtro = new PaqueteServicioMKDTO();

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELECCION_OPERACION_MODIFICAR_PAQUETE_TITLE));

        ofertaComercialWorkFlow.setNumPasos(4);
        ofertaComercialWorkFlow.setEstado(2);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.ELECCION_OPERACION_MODIFICAR_PAQUETE);
        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return EleccionOperacionModificarPaqueteBean.this.accionSiguiente();
            }
        });

        try {
            paquete = ofertaComercialWorkFlow.getPaquete();
            paquete = paquetesMKBusiness.findById(paquete);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void buscar(ActionEvent evt) {
        try {
            if (StringUtils.isBlank(filtroIndVisible)) {
                filtro.setIndVisible(null);
            } else {
                filtro.setIndVisible(Integer.parseInt(filtroIndVisible));
            }

            list = paqueteServicioMKBusiness.find(filtro);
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

    private int accionSiguiente() {
        int outcome = -1;
        if (valor == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_VALIDAR_OPCION)));
        } else {
            if (valor.intValue() == 0) {
                ofertaComercialWorkFlow.setNumPasos(9);
                ofertaComercialWorkFlow.setPaquete(paquete);
                outcome = 0; // crear servicio
            } else {
                if (valor.intValue() == 1) {
                    ofertaComercialWorkFlow.setNumPasos(6);
                    if (selected != null && selected.length > 0) {
                        ofertaComercialWorkFlow.setPaquete(paquete);
                        ofertaComercialWorkFlow.setServicio(Arrays.asList(selected));
                        outcome = 1; // modificar servicios seleccionados servicio
                    } else {
                        outcome = -1;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELECCION_OPERACION_MODIFICAR_PAQUETE_VAL_MOD)));
                    }
                } else {
                    if (valor.intValue() == 2) {
                        ofertaComercialWorkFlow.setNumPasos(5);
                        if (selected != null && selected.length > 0) {
                            ofertaComercialWorkFlow.setPaquete(paquete);
                            ofertaComercialWorkFlow.setServicio(Arrays.asList(selected));
                            outcome = 2; // eliminar servicios
                        } else {
                            outcome = -1;
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                            FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELECCION_OPERACION_MODIFICAR_PAQUETE_VAL_ELIM)));
                        }
                    } else {
                        if (valor.intValue() == 3) {
                            ofertaComercialWorkFlow.setNumPasos(5);
                            ofertaComercialWorkFlow.setPaquete(paquete);
                            outcome = 3; // modificar datos del paquete
                        } else {
                            ofertaComercialWorkFlow.setNumPasos(5);
                            ofertaComercialWorkFlow.setPaquete(paquete);
                            outcome = 4; // modificar agrupación de descuento
                        }
                    }
                }
            }
        }
        return outcome;
    }

    public void onload(ComponentSystemEvent event) {
        if (!init) {
            init = true;
            try {
                filtro.setPaquete(paquete);

                if (StringUtils.isBlank(filtroIndVisible)) {
                    filtro.setIndVisible(null);
                } else {
                    filtro.setIndVisible(Integer.parseInt(filtroIndVisible));
                }

                filtro.setVigenteSoloEntreFecha(true);

                list = paqueteServicioMKBusiness.find(filtro);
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
     * @return the valor
     */
    public Integer getValor() {
        return valor;
    }

    /**
     * @param valor
     *            the valor to set
     */
    public void setValor(Integer valor) {
        this.valor = valor;
    }

    /**
     * @return the paquetesMKBusiness
     */
    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    /**
     * @param paquetesMKBusiness
     *            the paquetesMKBusiness to set
     */
    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    /**
     * @return the selected
     */
    public PaqueteServicioMKDTO[] getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(PaqueteServicioMKDTO[] selected) {
        this.selected = selected;
    }

    /**
     * @return the paquete
     */
    public PaquetesMKDTO getPaquete() {
        return paquete;
    }

    /**
     * @param paquete
     *            the paquete to set
     */
    public void setPaquete(PaquetesMKDTO paquete) {
        this.paquete = paquete;
    }

    public String getFiltroIndVisible() {
        return filtroIndVisible;
    }

    public void setFiltroIndVisible(String filtroIndVisible) {
        this.filtroIndVisible = filtroIndVisible;
    }

    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public List<PaqueteServicioMKDTO> getList() {
        return list;
    }

    public void setList(List<PaqueteServicioMKDTO> list) {
        this.list = list;
    }

    public final PaqueteServicioMKDTO getFiltro() {
        return filtro;
    }

    public final void setFiltro(PaqueteServicioMKDTO filtro) {
        this.filtro = filtro;
    }

}
