package es.gossan.gosbilling.comercial.mk.bean;

import javax.faces.event.ComponentSystemEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.scope.GosFlashConextEnum;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class FinModificarDescuentoComercialBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2288425360915651958L;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private String message;

    @Override
    public void init() {
        if (ofertaComercialWorkFlow.isActivo()) {
            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));

            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setVisibleSiguiente(false);
            ofertaComercialWorkFlow.setVisibleAtras(false);
            ofertaComercialWorkFlow.setVisibleCancelar(false);

            ofertaComercialWorkFlow.addPaginaActual(StaticRed.FIN_MODIFICAR_DESCUENTO_COMERCIAL);

            ofertaComercialWorkFlow.setEstado(ofertaComercialWorkFlow.getNumPasos());

            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    GosFlashConextEnum.instance.getFlashMap().remove(OfertaComercialWorkFlow.KEY_BEAN);
                    return 0;
                }
            });

            message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_MODIFICAR_DESCUENTO_AGR_INFO,
                    ofertaComercialWorkFlow.getOferta().getName());
            // message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_FIN_MODIFICAR_SERVICIO_AVISO, serv);
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    /**
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param message
     *            the message to set
     */
    public void setMessage(String message) {
        this.message = message;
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

}
