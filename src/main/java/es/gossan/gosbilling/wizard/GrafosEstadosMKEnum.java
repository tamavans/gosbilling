package es.gossan.gosbilling.wizard;

public enum GrafosEstadosMKEnum {
    // ojo! --> los codigos de los estados se usan en los menu, no modificar sin modificar el xhtml
    // pAQUETES
    CREAR_PAQUETE(0), MODIFICAR_PAQUETE(1), ELIMINAR_PAQUETE(2),
    // dESCUENTOS
    CREAR_OFERTA(3), MODIFICAR_DESCUENTO_COMERCIAL(9),
    // SERVICIOS
    CREAR_SERVICIOS(4), MODIFICAR_SERVICIOS(5), ELIMINAR_SERVICIOS(6),
    // DESCUENTOS TARIFARIOS
    CREAR_DESCUENTO_TARIFARIO(7), MODIFICAR_DESCUENTO_TARIFARIO(8);

    private int value;

    private GrafosEstadosMKEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static GrafosEstadosMKEnum inverse(int key) {
        GrafosEstadosMKEnum item = null;
        for (GrafosEstadosMKEnum ele : GrafosEstadosMKEnum.values()) {
            if (ele.getValue() == key) {
                item = ele;
                break;
            }
        }
        return item;
    }

}
