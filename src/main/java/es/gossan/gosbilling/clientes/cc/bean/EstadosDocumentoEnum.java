package es.gossan.gosbilling.clientes.cc.bean;

public enum EstadosDocumentoEnum {
    ACTIVO(0), ELIMINADO(1), PDTE_DOCUMENTO(2);
    private int valor;

    private EstadosDocumentoEnum(int v) {
        this.valor = v;
    }

    public int getValor() {
        return valor;
    }

}
