package es.gossan.gosbilling.integracion.tvplus.dto;

import java.util.List;

public class ParamTVPlusDTO {
    private String id;
    private String name;
    private List<ParamValuesTVPlusDTO> values;
    // {"id":"5bbb7eec92c813513c731de1","name":"statusUser","values":[{"code":"inactivo","name":"Inactivo"},{"code":"activo","name":"Activo"},{"code":"suspendido","name":"Suspendido"},{"code":"baja","name":"Baja"},{"code":"incidencia","name":"Incidencia"}]}

    public ParamTVPlusDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ParamValuesTVPlusDTO> getValues() {
        return values;
    }

    public void setValues(List<ParamValuesTVPlusDTO> values) {
        this.values = values;
    }

}
