package es.gossan.gosbilling.incidencias.sp.bean;

public enum TipoAtributosIncidencias {

    TEXT(1),

    BOOL(2),

    COMBO(3),

    DATE(4)

    ;

    private int valor;

    private TipoAtributosIncidencias(int v) {
        this.valor = v;
    }

    public int getValor() {
        return valor;
    }

}
