package es.gossan.gosbilling.alarmas.ra.dto;

public enum AlarmaBoolEjecutadoEnum {
    SIN_PROCESAR(0),

    PROCESADA(1),

    COMUNICACION_DEVOLUCIONES(3),

    SIN_PROCESAR_ALARMA_CLIENTE(5),

    ENVIO_SMS_CLIENTE(9);

    private int value;

    private AlarmaBoolEjecutadoEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static AlarmaBoolEjecutadoEnum fromValue(int value) {
        for (AlarmaBoolEjecutadoEnum item : AlarmaBoolEjecutadoEnum.values()) {
            if (item.getValue() == value)
                return item;
        }
        return null;
    }
}
