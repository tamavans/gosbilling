package es.gossan.gosbilling.facturas.bi.bean;

public enum TipoConcepto {
    IMPUESTO(1), DESCUENTO(2), CARGOS(3);

    long value;

    private TipoConcepto(long value) {
        this.value = value;
    }

    /**
     * @return the value
     */
    public long getValue() {
        return value;
    }

}
