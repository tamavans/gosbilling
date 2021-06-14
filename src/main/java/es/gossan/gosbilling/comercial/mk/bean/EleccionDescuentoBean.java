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

public class EleccionDescuentoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7892991514870195814L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private Integer valor;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_PASO_ELECCION_EXISTENTE));
        ofertaComercialWorkFlow.setVisibleCancelar(true);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.ELECCION_CUADRANTE);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return EleccionDescuentoBean.this.accionSiguiente();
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
