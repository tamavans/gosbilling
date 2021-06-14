package es.gossan.gosbilling.facturas.bi.bean;

public enum TipoFacturaEnum {
    REAL(1), SIMULACION(0);

    private int value;

    private TipoFacturaEnum(int value) {
        this.value = value;
    }

    /**
     * @return the value
     */
    public int getValue() {
        return value;
    }

}
