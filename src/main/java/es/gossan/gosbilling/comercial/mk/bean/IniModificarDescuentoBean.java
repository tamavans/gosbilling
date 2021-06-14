package es.gossan.gosbilling.comercial.mk.bean;

import javax.faces.event.ComponentSystemEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Modifica un descuento comercial
 * 
 * @author jmsanchezmartagon
 * 
 */
public class IniModificarDescuentoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INI_MODIFICAR_DESCUENTO_TITLE));

        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));
        ofertaComercialWorkFlow.setVisibleAtras(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setVisibleCancelar(true);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);

        ofertaComercialWorkFlow.setNumPasos(5);
        ofertaComercialWorkFlow.setEstado(0);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.INI_MODIFICAR_DESCUENTO_COMERCIAL);

        ofertaComercialWorkFlow.setActivo(true);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return 0; // Continuar
            }
        });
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

}
