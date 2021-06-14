package es.gossan.gosbilling.param.sp.bean;

public enum EstadosSPEnum {
    INICIAL(1), FINAL(2);

    private long value;

    private EstadosSPEnum(long key) {
        this.value = key;
    }

    public long getValue() {
        return this.value;
    }
}
