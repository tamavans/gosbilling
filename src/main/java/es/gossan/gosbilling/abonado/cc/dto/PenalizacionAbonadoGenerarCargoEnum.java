package es.gossan.gosbilling.abonado.cc.dto;

public enum PenalizacionAbonadoGenerarCargoEnum {
    FACTURA_INMEDIATA(1),

    CARGO_EXTRA(2),

    ;

    private int value;

    private PenalizacionAbonadoGenerarCargoEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static PenalizacionAbonadoGenerarCargoEnum fromValue(int value) {
        for (PenalizacionAbonadoGenerarCargoEnum item : PenalizacionAbonadoGenerarCargoEnum.values()) {
            if (item.getValue() == value)
                return item;
        }
        return null;
    }
}
