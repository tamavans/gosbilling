package es.gossan.gosbilling.integration.mq.dto;

public class ErrorMQDTO {

    private Integer code;
    private String name;
    private String detail;

    public ErrorMQDTO() {
        this(null, null, null);
    }

    public ErrorMQDTO(Integer code, String name) {
        this(code, name, null);
    }

    public ErrorMQDTO(Integer code, String name, String detail) {
        this.code = code;
        this.name = name;
        this.detail = detail;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

}
