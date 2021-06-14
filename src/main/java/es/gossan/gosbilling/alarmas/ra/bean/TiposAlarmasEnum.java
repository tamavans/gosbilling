package es.gossan.gosbilling.alarmas.ra.bean;

public enum TiposAlarmasEnum {

    NOTIFICACION(1000l);

    private long value;

    private TiposAlarmasEnum(long v) {
        value = v;
    }

    public long getValue() {
        return value;
    }

}
