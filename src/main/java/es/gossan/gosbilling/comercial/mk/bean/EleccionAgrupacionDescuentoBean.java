package es.gossan.gosbilling.comercial.mk.bean;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Crear Cuota
 * 
 * // 1 Ini Alta Descuento
 * 
 * // 2 Buscar Paquete,
 * 
 * // 3 Buscar Servicio
 * 
 * // 4 Mostrar Cuota
 * 
 * Ubicacion--->>
 * 
 * // 5 Elegir Crear Descuento o buscar <<<---
 * 
 * // 5a Crear Descuento
 * 
 * // 5b Buscar agrupacion
 * 
 * // Finalizar Descuento
 * 
 * @author jmsanchezmartagon
 * 
 */
public class EleccionAgrupacionDescuentoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private Integer valor;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_PASO_ELECCION_EXISTENTE));
        ofertaComercialWorkFlow.setVisibleCancelar(true);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.ELECCION_AGRUPACION_DESCUENTO);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);

        ofertaComercialWorkFlow.setEstado(2);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return EleccionAgrupacionDescuentoBean.this.accionSiguiente();
            }
        });
    }

    private int accionSiguiente() {
        int outcome = -1;
        if (valor == null) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_PASO_ELECCION_EXISTENTE_VAL)));
        } else {
            if (valor.intValue() == 0) {
                // ALta
                outcome = 0; // Nueva oferta
            } else {
                // busqueda
                outcome = 1; // Oferta (Agrupación) existente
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
