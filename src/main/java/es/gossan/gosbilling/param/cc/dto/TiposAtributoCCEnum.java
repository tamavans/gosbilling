package es.gossan.gosbilling.param.cc.dto;

public enum TiposAtributoCCEnum {

    SI(1), NO(0), TODOS(0), ABONADOS(1), CLIENTES(2);

    private int value;

    private TiposAtributoCCEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }
}
