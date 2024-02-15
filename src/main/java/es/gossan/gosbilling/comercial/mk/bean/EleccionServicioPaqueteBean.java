package es.gossan.gosbilling.comercial.mk.bean;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;

/**
 * Proceso Crear Paquete
 * 
 * @author jmsanchezmartagon
 * 
 */
public class EleccionServicioPaqueteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private Integer valor;
    private Boolean disabledValor2;

    @Override
    public void init() {
        disabledValor2 = false; // Se trata de un paquete sin servicios, deseeo finalizar.

        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_ELECCION_SERV_PAQ));
        ofertaComercialWorkFlow.setVisibleCancelar(true);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.ELECCION_SERVICIO_PAQUETE);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);

        if (ofertaComercialWorkFlow.getOperacion() != null) {
            if (ofertaComercialWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_PAQUETE.getValue()) {
                ofertaComercialWorkFlow.setEstado(3);
                disabledValor2 = true;
            } else {
                ofertaComercialWorkFlow.setEstado(2);
            }
        }

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return EleccionServicioPaqueteBean.this.accionSiguiente();
            }
        });
    }

    private int accionSiguiente() {
        int outcome = -1;
        if (valor == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_VALIDAR_OPCION)));
        } else {
            switch (valor.intValue()) {
                case 0:
                    // ALta
                    outcome = 0; // crear servicio
                    break;
                case 2:
                    // Confirmar paquete
                    outcome = 2;
                    break;

                default:
                    // buscar servicio
                    outcome = 1;
                    break;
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

    public Boolean getDisabledValor2() {
        return disabledValor2;
    }

    public void setDisabledValor2(Boolean disabledValor2) {
        this.disabledValor2 = disabledValor2;
    }

}
