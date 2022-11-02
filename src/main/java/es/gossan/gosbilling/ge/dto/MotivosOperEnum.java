package es.gossan.gosbilling.ge.dto;

public enum MotivosOperEnum {
    BAJA_ABONADO(1l),

    REHABILITAR_ABONADO(2l),

    ALTA_SUSPENSION(3l);

    private long value;

    private MotivosOperEnum(long value) {
        this.value = value;
    }

    public long getValue() {
        return this.value;
    }

    public static MotivosOperEnum fromValue(long value) {
        for (MotivosOperEnum item : MotivosOperEnum.values()) {
            if (item.getValue() == value)
                return item;
        }
        return null;
    }
}
