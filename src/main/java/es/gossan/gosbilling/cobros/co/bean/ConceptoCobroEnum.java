package es.gossan.gosbilling.cobros.co.bean;

public enum ConceptoCobroEnum {
    CARGO(1), ABONO(3);

    private long value;

    private ConceptoCobroEnum(long value) {
        this.value = value;
    }

    public long getValue() {
        return value;
    }
}
