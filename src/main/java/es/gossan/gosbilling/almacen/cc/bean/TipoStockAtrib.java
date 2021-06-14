package es.gossan.gosbilling.almacen.cc.bean;

public enum TipoStockAtrib {
    ALL(1), REF(2), UNLOCK(3), LOCK(4);
    private int value;

    private TipoStockAtrib(int value) {
        this.value = value;
    }

    /**
     * @return the value
     */
    public int getValue() {
        return value;
    }

    public static final TipoStockAtrib inverse(int key) {
        TipoStockAtrib result = null;

        for (TipoStockAtrib item : TipoStockAtrib.values()) {
            if (item.getValue() == key) {
                result = item;
                break;
            }
        }

        return result;
    }

}
