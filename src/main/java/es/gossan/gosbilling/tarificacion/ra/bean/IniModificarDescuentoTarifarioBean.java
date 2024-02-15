package es.gossan.gosbilling.tarificacion.ra.bean;

import jakarta.faces.event.ComponentSystemEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

public class IniModificarDescuentoTarifarioBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1332870668960746210L;

    private TarificacionWorkFlow tarificacionWorkFlow;

    @Override
    public void init() {
        tarificacionWorkFlow.setTitulo(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INI_MODIFICAR_DESCUENTO_TARIFARIO));

        tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));

        tarificacionWorkFlow.setVisibleAtras(false);
        tarificacionWorkFlow.setVisibleSiguiente(true);
        tarificacionWorkFlow.setVisibleCancelar(true);
        tarificacionWorkFlow.setVisibleFinalizar(false);
        tarificacionWorkFlow.setWidth(1000);

        tarificacionWorkFlow.setNumPasos(5);
        tarificacionWorkFlow.setEstado(0);
        tarificacionWorkFlow.addPaginaActual(StaticRed.INI_MODIFICAR_DESCUENTO_TARIFARIO);

        tarificacionWorkFlow.setActivo(true);

        tarificacionWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return 0; // Continuar
            }
        });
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

}
