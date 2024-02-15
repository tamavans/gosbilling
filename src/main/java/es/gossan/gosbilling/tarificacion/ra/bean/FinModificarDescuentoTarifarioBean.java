package es.gossan.gosbilling.tarificacion.ra.bean;

import jakarta.faces.event.ComponentSystemEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.scope.GosFlashConextEnum;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class FinModificarDescuentoTarifarioBean extends BasicBean {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -896899909615150478L;
    private TarificacionWorkFlow tarificacionWorkFlow;

    private String msg;

    @Override
    public void init() {
        if (tarificacionWorkFlow.isActivo()) {

            tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));
            tarificacionWorkFlow.setVisibleFinalizar(true);
            tarificacionWorkFlow.setVisibleSiguiente(false);
            tarificacionWorkFlow.setVisibleAtras(false);
            tarificacionWorkFlow.setVisibleCancelar(false);
            tarificacionWorkFlow.addPaginaActual(StaticRed.FIN_MODIFICAR_DESCUENTO_TARIFARIO);

            tarificacionWorkFlow.setEstado(tarificacionWorkFlow.getNumPasos());

            tarificacionWorkFlow.setBotonFinalizar(new IAccionBotonMK() {
                @Override
                public int action() {
                    GosFlashConextEnum.instance.getFlashMap().remove(TarificacionWorkFlow.KEY_BEAN);
                    return 0;
                }
            });

            msg = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FIN_MODIFICAR_DESCUENTO_TARIFARIO, tarificacionWorkFlow
                    .getPatDescuento().getName());
        }
    }

    public void onload(ComponentSystemEvent event) {
    }

    /**
     * @return the tarificacionWorkFlow
     */
    public TarificacionWorkFlow getTarificacionWorkFlow() {
        return tarificacionWorkFlow;
    }

    /**
     * @param tarificacionWorkFlow
     *            the tarificacionWorkFlow to set
     */
    public void setTarificacionWorkFlow(TarificacionWorkFlow tarificacionWorkFlow) {
        this.tarificacionWorkFlow = tarificacionWorkFlow;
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
