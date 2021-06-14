package es.gossan.gosbilling.integracion.tvplus.dto;

public class ParamValuesTVPlusDTO {

    private String code;
    private String name;

    // {"code":"inactivo","name":"Inactivo"}
    public ParamValuesTVPlusDTO() {
    }

    public ParamValuesTVPlusDTO(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
