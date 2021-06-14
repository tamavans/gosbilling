package es.gossan.gosbilling.abonado.cc.dto;

public enum AbonadoLockStatus {

    NO_LOCK(0),

    NO_PAYMENT(1),

    LOST_PHONE(2),

    MIGRATING(3);

    private int id;

    private AbonadoLockStatus(int value) {
        this.id = value;
    }

    public int value() {
        return id;
    }

    public static AbonadoLockStatus of(Integer value) {
        if (value != null)
            for (AbonadoLockStatus item : AbonadoLockStatus.values())
                if (item.id == value.intValue())
                    return item;
        return NO_LOCK;
    }

}
