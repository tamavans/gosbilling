package es.gossan.gosbilling.clientes.cc.bean;

public enum TipoCliente {
    // -- PADRE
    CON_HIJOS(1),

    //
    SIN_HIJOS(0);

    private long value;

    private TipoCliente(long val) {
        this.value = val;
    }

    public long getValue() {
        return value;
    }
}
