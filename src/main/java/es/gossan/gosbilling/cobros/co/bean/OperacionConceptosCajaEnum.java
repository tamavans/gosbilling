package es.gossan.gosbilling.cobros.co.bean;

public enum OperacionConceptosCajaEnum {
    CARGO(1l), ABONO(2l);

    private long codigo;

    private OperacionConceptosCajaEnum(long id) {
        this.codigo = id;
    }

    public long getValor() {
        return this.codigo;
    }
}
