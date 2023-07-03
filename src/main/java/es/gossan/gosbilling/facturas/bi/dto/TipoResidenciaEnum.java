package es.gossan.gosbilling.facturas.bi.dto;

public enum TipoResidenciaEnum {
    EXTRANJERO("E"), RESIDENTE("R"), RESIDENTE_UE("U");

    private String value;

    private TipoResidenciaEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    public static TipoResidenciaEnum fromValue(String value) {
        for (TipoResidenciaEnum item : TipoResidenciaEnum.values()) {
            if (item.getValue().equals(value))
                return item;
        }
        return null;
    }
}
