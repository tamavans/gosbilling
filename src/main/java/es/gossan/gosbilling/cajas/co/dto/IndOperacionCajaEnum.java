package es.gossan.gosbilling.cajas.co.dto;

public enum IndOperacionCajaEnum {
    ENTRADA(1), SALIDA(0);

    private int value;

    private IndOperacionCajaEnum(int value) {
        this.value = value;
    }

    public int getValor() {
        return value;
    }

}
