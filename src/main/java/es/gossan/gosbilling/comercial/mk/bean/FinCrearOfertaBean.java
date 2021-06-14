package es.gossan.gosbilling.comercial.mk.bean;

import javax.faces.event.ComponentSystemEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.scope.GosFlashConextEnum;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class FinCrearOfertaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2288425360915651958L;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    private String msg;

    @Override
    public void init() {
        if (ofertaComercialWorkFlow.isActivo()) {
            ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));
            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setVisibleSiguiente(false);
            ofertaComercialWorkFlow.setVisibleAtras(false);
            ofertaComercialWorkFlow.setVisibleCancelar(false);

            ofertaComercialWorkFlow.addPaginaActual(StaticRed.FIN_CREAR_OFERTA);

            ofertaComercialWorkFlow.setEstado(ofertaComercialWorkFlow.getNumPasos());

            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    GosFlashConextEnum.instance.getFlashMap().remove(OfertaComercialWorkFlow.KEY_BEAN);
                    return 0;
                }
            });
            msg = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_FIN_CREAR_MENSAJE, ofertaComercialWorkFlow
                    .getOferta().getName(), ofertaComercialWorkFlow.getPaquete().getName());
        }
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
     * @return the msg
     */
    public String getMsg() {
        return msg;
    }

    /**
     * @param msg
     *            the msg to set
     */
    public void setMsg(String msg) {
        this.msg = msg;
    }

}
