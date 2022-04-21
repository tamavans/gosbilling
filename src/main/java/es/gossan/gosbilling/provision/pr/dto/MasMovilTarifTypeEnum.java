package es.gossan.gosbilling.provision.pr.dto;

public enum MasMovilTarifTypeEnum {

    BONO, TARIFA, PROMOCION;

    private MasMovilTarifTypeEnum() {

    }

    public static MasMovilTarifTypeEnum of(Integer value) {
        if (value != null) {
            for (MasMovilTarifTypeEnum action : MasMovilTarifTypeEnum.values()) {
                if (action.ordinal() == value) {
                    return action;
                }
            }
        }
        return null;
    }
}
