package es.gossan.gosbilling.abonado.cc.dto;

public enum AbonadoObsOperacionEnum {
    BAJA("BAJA"),

    REHABILITAR("REHABILITAR"),

    ;

    private String value;

    private AbonadoObsOperacionEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static AbonadoObsOperacionEnum fromValue(String value) {
        for (AbonadoObsOperacionEnum item : AbonadoObsOperacionEnum.values()) {
            if (item.getValue().equals(value))
                return item;
        }
        return null;
    }
}
