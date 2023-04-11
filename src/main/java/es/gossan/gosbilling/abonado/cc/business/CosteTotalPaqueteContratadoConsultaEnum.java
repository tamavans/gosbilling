package es.gossan.gosbilling.abonado.cc.business;

public enum CosteTotalPaqueteContratadoConsultaEnum {
    ACTUAL(1),

    ULTIMO_COD_SEC(2),

    ;

    private int value;

    private CosteTotalPaqueteContratadoConsultaEnum(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static CosteTotalPaqueteContratadoConsultaEnum fromValue(int value) {
        for (CosteTotalPaqueteContratadoConsultaEnum item : CosteTotalPaqueteContratadoConsultaEnum.values()) {
            if (item.getValue() == value)
                return item;
        }
        return null;
    }
}
