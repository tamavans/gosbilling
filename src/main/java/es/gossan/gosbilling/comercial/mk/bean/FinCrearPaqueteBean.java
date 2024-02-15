package es.gossan.gosbilling.comercial.mk.bean;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.scope.GosFlashConextEnum;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;
import jakarta.faces.event.ComponentSystemEvent;

public class FinCrearPaqueteBean extends BasicBean {

    private static final String TOKEN = ", ";
    /**
     * serial uid
     */
    private static final long serialVersionUID = -2288425360915651958L;
    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    private String msg;

    @Override
    public void init() {
        if (ofertaComercialWorkFlow.isActivo()) {

            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));
            ofertaComercialWorkFlow.setVisibleFinalizar(true);
            ofertaComercialWorkFlow.setVisibleSiguiente(false);
            ofertaComercialWorkFlow.setVisibleAtras(false);
            ofertaComercialWorkFlow.setVisibleCancelar(false);
            ofertaComercialWorkFlow.addPaginaActual(StaticRed.FIN_CREAR_PAQUETE);

            ofertaComercialWorkFlow.setEstado(ofertaComercialWorkFlow.getNumPasos());

            ofertaComercialWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    GosFlashConextEnum.instance.getFlashMap().remove(OfertaComercialWorkFlow.KEY_BEAN);
                    return 0;
                }
            });

            StringBuilder sbuild = new StringBuilder();
            String servicios = "";
            if (ofertaComercialWorkFlow.getPaquete().getServicios() != null && !ofertaComercialWorkFlow.getPaquete().getServicios().isEmpty()) {

                for (PaqueteServicioMKDTO dto : ofertaComercialWorkFlow.getPaquete().getServicios()) {
                    sbuild.append(dto.getServicio().getName() + TOKEN);
                }
                if (sbuild.length() > TOKEN.length()) {
                    servicios = sbuild.substring(0, sbuild.length() - TOKEN.length());
                }
            }

            msg = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_FIN_CREAR_PAQUERE_INFO,
                    ofertaComercialWorkFlow.getPaquete().getName(), servicios);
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
