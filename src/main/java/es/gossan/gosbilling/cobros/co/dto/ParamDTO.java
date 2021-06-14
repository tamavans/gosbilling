package es.gossan.gosbilling.cobros.co.dto;

public class ParamDTO {
    private String key;
    private String value;

    public ParamDTO() {
        this(null, null);
    }

    public ParamDTO(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
