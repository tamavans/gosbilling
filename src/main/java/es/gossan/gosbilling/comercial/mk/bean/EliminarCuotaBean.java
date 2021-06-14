package es.gossan.gosbilling.comercial.mk.bean;

import java.util.Date;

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
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Mostrar Cuota
 * 
 * // 1 Inicio, pantalla bienvenida
 * 
 * // 2 Seleccion Paquete,
 * 
 * // 3 Seleccion de servicios
 * 
 * // 4 Info cuota seleccionada
 * 
 * Ubicacion--->>
 * 
 * // 5 vigencia del baja <<<---
 * 
 * // 6 Pantalla finalización.
 * 
 * @author jmsanchezmartagon
 * 
 */

public class EliminarCuotaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -816227400805123058L;

    private static final Logger logger = Logger.getLogger(EliminarCuotaBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private Date fecBaja;
    private Integer valor;

    @Override
    public void init() {
        if (ofertaComercialWorkFlow.getOperacion() != null) {
            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELIMINAR_VIGENCIA));

            if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_PAQUETE.getValue()) {
                ofertaComercialWorkFlow.setEstado(ofertaComercialWorkFlow.getNumPasos() - 2);
            }
            ofertaComercialWorkFlow.addPaginaActual(StaticRed.ELIMINAR_CUOTA);
            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setVisibleSiguiente(false);

            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    return EliminarCuotaBean.this.finalizar();
                }
            });
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    private int finalizar() {
        int outcome = -1;

        if (valor == null) {
            // Es obligatorio seleccionar una opción
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELIMINAR_CUOTA_VAL_OBL)));
        } else {
            if (valor.intValue() == 0) {
                fecBaja = new Date();
            }

            if (fecBaja == null) {
                // Es obligatorio informa la fecha de baja.
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELIMINAR_CUOTA_VAL_FEC_BAJA)));
            } else {

                if (UtilsEnum.instance.compararFechas(fecBaja, new Date()) < 0) {
                    // La fecha de baja no puede ser inferior a la actual
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELIMINAR_CUOTA_VAL_INF)));
                } else {

                    try {
                        // TODO Ojo, No es transacccional
                        if (ofertaComercialWorkFlow.getServicio() != null && !ofertaComercialWorkFlow.getServicio().isEmpty()) {
                            for (PaqueteServicioMKDTO item : ofertaComercialWorkFlow.getServicio()) {
                                item.setFecHasta(fecBaja);
                                item.setFecOperacion(fecBaja);
                                paqueteServicioMKBusiness.delete(item);
                            }
                        }

                        outcome = 0;
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance()
                                .addMessage(
                                        null,
                                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e
                                                .getMessage())));
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    }
                }
            }
        }

        return outcome;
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

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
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

}
