package es.gossan.gosbilling.integration.mq.dto;

public enum StatusMessageMQ {

    NO_READ(0)

    , READ(1)

    , ERROR(2);

    private int status;

    private StatusMessageMQ(int value) {
        this.status = value;
    }

    public int value() {
        return this.status;
    }

    public static StatusMessageMQ statusFromValue(int value) {
        for (StatusMessageMQ item : StatusMessageMQ.values()) {
            if (item.value() == value)
                return item;
        }
        return null;
    }
}
