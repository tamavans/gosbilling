package es.gossan.gosbilling.almacen.cc.bean;

public enum TipoOrdenesEnum {
    PROVEEDOR_ALMACEN(1), ALMACEN_CLIENTE(2), ALMACEN_ALMACEN(3), ALMACEN_BASURA(4), CLIENTE_ALMACEN(5);

    private int value;

    private TipoOrdenesEnum(int id) {
        value = id;
    }

    public final int getValue() {
        return value;
    }

    public static final TipoOrdenesEnum inverse(int key) {
        TipoOrdenesEnum result = null;

        for (TipoOrdenesEnum item : TipoOrdenesEnum.values()) {
            if (item.getValue() == key) {
                result = item;
                break;
            }
        }

        return result;
    }
}
