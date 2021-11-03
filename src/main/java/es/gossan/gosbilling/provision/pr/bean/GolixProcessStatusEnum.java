package es.gossan.gosbilling.provision.pr.bean;

public enum GolixProcessStatusEnum {

    OK(0),

    ERROR(3),

    BACKGROUND_PROCESSING(5),

    ;

    private int v;

    private GolixProcessStatusEnum(int v) {
        this.v = v;
    }

    public int getValue() {
        return v;
    }

    public static GolixProcessStatusEnum inverse(int v) {
        for (GolixProcessStatusEnum p : GolixProcessStatusEnum.values()) {
            if (p.v == v)
                return p;
        }
        return null;
    }
}
