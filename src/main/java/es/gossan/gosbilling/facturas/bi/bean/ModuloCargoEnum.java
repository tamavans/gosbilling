package es.gossan.gosbilling.facturas.bi.bean;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public enum ModuloCargoEnum {
    NA(-1), VENTAS(1), TARIFICACION(2), MARKETING(3), FACTURACION(4), COBROS(5), GESTION(6), GENERAL(7);

    int value;

    private ModuloCargoEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
