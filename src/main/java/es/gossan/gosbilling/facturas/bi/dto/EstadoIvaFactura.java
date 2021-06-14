package es.gossan.gosbilling.facturas.bi.dto;

public enum EstadoIvaFactura {

    NO_ENVIADO(0),

    ENVIADO_340(1),

    ENVIADO_SII(2),

    MODIFICADO_SII(3)

    ;

    private int valor;

    private EstadoIvaFactura(int v) {
        this.valor = v;
    }

    public int getValor() {
        return valor;
    }
}
