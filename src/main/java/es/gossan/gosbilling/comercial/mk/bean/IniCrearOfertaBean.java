package es.gossan.gosbilling.comercial.mk.bean;

import javax.faces.event.ComponentSystemEvent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso Crear Cuota
 * 
 * Ubicacion--->>
 * 
 * // 1 Ini Crear Descuenot <<<---
 * 
 * // 2 Buscar Paquete,
 * 
 * // 3 Eleccion agrupacion descuento
 * 
 * // 4a.1 Crear Descuento
 * 
 * // 4a.2 EleccionAgrupCuadrante
 * 
 * // 4a.2.1 Buscar cuadrantes y seleccionar varios.
 * 
 * // 4a.2.2 Crear los nuevos cuadrantes
 * 
 * // 4b.1 Buscar descuento.
 * 
 * // 4b.2 seleccionar descuento.
 * 
 * // 5 Mostrar Oferta.
 * 
 * // Finalizar Oferta
 * 
 * @author jmsanchezmartagon
 * 
 */
public class IniCrearOfertaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;

    @Override
    public void init() {
        ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_INFORMACION));
        ofertaComercialWorkFlow.setVisibleAtras(false);
        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setVisibleCancelar(true);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);

        ofertaComercialWorkFlow.setNumPasos(8);
        ofertaComercialWorkFlow.setEstado(0);
        ofertaComercialWorkFlow.addPaginaActual(StaticRed.INI_CREAR_OFERTA);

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
