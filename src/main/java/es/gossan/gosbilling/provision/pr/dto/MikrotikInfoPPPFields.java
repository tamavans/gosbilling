package es.gossan.gosbilling.provision.pr.dto;

public enum MikrotikInfoPPPFields {

    LIMIT_BYTES_IN("limit-bytes-in"),

    LIMIT_BYTES_OUT("limit-bytes-out"),

    ADDRESS("address"),

    CALLER_ID("caller-id"),

    SERVICE("service"),

    ENCODING("encoding"),

    RADIUS("radius"),

    UPTIME("uptime"),

    SESSION_ID("session-id");

    private String label;

    private MikrotikInfoPPPFields(String name) {
        this.label = name;
    }

    public String label() {
        return label;
    }
}
