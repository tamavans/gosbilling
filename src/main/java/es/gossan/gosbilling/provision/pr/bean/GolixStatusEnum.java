package es.gossan.gosbilling.provision.pr.bean;

public enum GolixStatusEnum {

    RESERVATION_OK(0),

    CONFIRMED_OK(1),

    RGW_OK(2),

    ERROR(3),

    RESERVATION_EMPTY(4),

    PROCESSING_RESERVATION(5);

    private int v;

    private GolixStatusEnum(int v) {
        this.v = v;
    }

    public int getValue() {
        return v;
    }

    public static GolixStatusEnum inverse(int v) {
        for (GolixStatusEnum p : GolixStatusEnum.values()) {
            if (p.v == v)
                return p;
        }
        return null;
    }
}
