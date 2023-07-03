package es.gossan.gosbilling.facturas.bi.dto;

public enum TipoPersonaEnum {
    FISICA("F"), JURIDICA("J");

    private String value;

    private TipoPersonaEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static TipoPersonaEnum fromValue(String value) {
        for (TipoPersonaEnum item : TipoPersonaEnum.values()) {
            if (item.getValue().equals(value))
                return item;
        }
        return null;
    }
}
