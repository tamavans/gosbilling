package es.gossan.gosbilling.provision.pr.dto;

public enum PTVMovilServicioTipoEnum {

    BONO_VOZ, BONO_DATOS, TARIFA, BONO_EXTRA;

    private PTVMovilServicioTipoEnum() {

    }

    public static PTVMovilServicioTipoEnum of(Integer value) {
        if (value != null) {
            for (PTVMovilServicioTipoEnum action : PTVMovilServicioTipoEnum.values()) {
                if (action.ordinal() == value) {
                    return action;
                }
            }
        }
        return null;
    }
}
