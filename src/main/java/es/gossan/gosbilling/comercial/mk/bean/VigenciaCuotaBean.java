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
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Crear Cuota
 * 
 * // 1 Inicio, pantalla bienvenida
 * 
 * // 2 Seleccion Paquete,
 * 
 * // 3 Seleccion de servicios
 * 
 * // 4 Modificar cuota
 * 
 * Ubicacion--->>
 * 
 * // 5 Vigencia <<<---
 * 
 * // 5 Pantalla finalización.
 * 
 * @author jmsanchezmartagon
 */

public class VigenciaCuotaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3085651740824713840L;

    /**
     * serial uid
     */
    private static final Logger logger = Logger.getLogger(VigenciaCuotaBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private Date fechaVigencia;
    private Integer valor;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_CUOTA_P05_TITLE));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.VIGENCIA_CUOTA);
        ofertaComercialWorkFlow.setVisibleFinalizar(true);
        ofertaComercialWorkFlow.setVisibleSiguiente(false);

        ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
            @Override
            public int action() {
                return VigenciaCuotaBean.this.accionSiguiente();
            }
        });

    }

    public void onload(ComponentSystemEvent event) {
    }

    private int accionSiguiente() {
        int outcome = -1;

        if (valor == null) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_CUOTA_P05_VAL_OPC)));
        } else {
            if (valor.intValue() == 1 && fechaVigencia == null) {
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_CUOTA_P05_VALFECHA)));
            } else {

                for (PaqueteServicioMKDTO item : ofertaComercialWorkFlow.getServicio()) {
                    if (valor.intValue() == 1) {
                        item.setFecOperacion(fechaVigencia);
                    } else {
                        item.setFecOperacion(null);
                    }
                }

                try {
                    paqueteServicioMKBusiness.modifyAll(ofertaComercialWorkFlow.getServicio());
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
