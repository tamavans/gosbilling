package es.gossan.gosbilling.param.cc.dto;

public enum TipoCampoAtributoEnum {
    TEXTO(0), COMBO(1), FECHA(2);

    private int tipo;

    private TipoCampoAtributoEnum(int tipo) {
        this.tipo = tipo;
    }

    public final int getValor() {
        return this.tipo;
    }
}
