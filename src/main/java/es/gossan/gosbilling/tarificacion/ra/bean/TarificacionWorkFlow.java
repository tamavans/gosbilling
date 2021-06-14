package es.gossan.gosbilling.tarificacion.ra.bean;

import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.wizard.BasicWorkFlow;

/**
 * @author jmsanchezmartagon
 * 
 */
public class TarificacionWorkFlow extends BasicWorkFlow {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8259340866455425717L;

    public static final String KEY_BEAN = "tarificacionWorkFlow";

    private PatDescuLlamMKRADTO patDescuento;

    @Override
    public void initwizard() {
        patDescuento = new PatDescuLlamMKRADTO();
    }

    /**
     * @return the patDescuento
     */
    public PatDescuLlamMKRADTO getPatDescuento() {
        return patDescuento;
    }

    /**
     * @param patDescuento
     *            the patDescuento to set
     */
    public void setPatDescuento(PatDescuLlamMKRADTO patDescuento) {
        this.patDescuento = patDescuento;
    }

}
