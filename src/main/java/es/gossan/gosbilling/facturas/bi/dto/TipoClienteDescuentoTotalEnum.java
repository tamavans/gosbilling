package es.gossan.gosbilling.facturas.bi.dto;

public enum TipoClienteDescuentoTotalEnum {
    IMPORTE(0), PORCENTAJE(1);

    private int value;

    private TipoClienteDescuentoTotalEnum(int value) {
        this.value = value;
    }

    /**
     * @return the value
     */
    public int getValue() {
        return value;
    }

}
