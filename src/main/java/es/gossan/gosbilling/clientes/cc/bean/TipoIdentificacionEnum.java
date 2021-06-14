package es.gossan.gosbilling.clientes.cc.bean;

public enum TipoIdentificacionEnum {
    NIF(1), CIF(2), PASAPORTE(3), NIE(4), CLIENTE_PREFERENTE(5), DNI(6), DNI_SIN_VALIDAR(7), NO_IDENTIFICADO(0), TARJETA_RESIDENCIA(8);

    private long value;

    private TipoIdentificacionEnum(long value) {
        this.value = value;
    }

    /**
     * @return the value
     */
    public long getValue() {
        return value;
    }

    public static final TipoIdentificacionEnum inverse(long key) {
        TipoIdentificacionEnum result = NO_IDENTIFICADO;

        for (TipoIdentificacionEnum item : TipoIdentificacionEnum.values()) {
            if (item.getValue() == key) {
                result = item;
                break;
            }
        }

        return result;
    }
}
