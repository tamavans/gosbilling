package es.gossan.gosbilling.abonado.cc.dto;

public enum TipoDescuentoServicio {
    SIN_DESCUENTO(0), IMPORTE(1), PORCENTAJE(2);

    private int v;

    private TipoDescuentoServicio(int val) {
        this.v = val;
    }

    public int value() {
        return v;
    }

    public static TipoDescuentoServicio of(int val) {
        for (TipoDescuentoServicio e : TipoDescuentoServicio.values()) {
            if (e.v == val)
                return e;
        }
        return TipoDescuentoServicio.SIN_DESCUENTO;
    }
}
