package es.gossan.gosbilling.ge.dto;

public enum MotivosOperEnum {
    BAJA_ABONADO(1l),

    REHABILITAR_ABONADO(2l),

    ALTA_SUSPENSION(3l);

    private long valor;

    private MotivosOperEnum(long valor) {
        this.valor = valor;
    }

    public long getValor() {
        return this.valor;
    }

    public static MotivosOperEnum fromValue(long value) {
        for (MotivosOperEnum item : MotivosOperEnum.values()) {
            if (item.getValor() == value)
                return item;
        }
        return null;
    }
}
