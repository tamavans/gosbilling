package es.gossan.gosbilling.provision.pr.dto;

public enum ServicioMasmovilExternalClientPackageTypeEnum {

    RECURRENT(0),

    PUNCTUAL(1),

    ;

    private int status;

    private ServicioMasmovilExternalClientPackageTypeEnum(int value) {
        this.status = value;
    }

    public int value() {
        return this.status;
    }

    public static ServicioMasmovilExternalClientPackageTypeEnum fromValue(int value) {
        for (ServicioMasmovilExternalClientPackageTypeEnum item : ServicioMasmovilExternalClientPackageTypeEnum.values()) {
            if (item.value() == value)
                return item;
        }
        return null;
    }
}
