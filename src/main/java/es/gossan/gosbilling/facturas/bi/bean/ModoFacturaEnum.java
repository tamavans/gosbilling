package es.gossan.gosbilling.facturas.bi.bean;

/**
 * si cambian los valores, será necesario revisar el messages.
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum ModoFacturaEnum {
    SIMULACION(1), PROFORMA(2), INMEDIATA(0), NO_FACTURABLE(3);

    private int value;

    private ModoFacturaEnum(int value) {
        this.value = value;
    }

    /**
     * @return the value
     */
    public int getValue() {
        return value;
    }

}
