package es.gossan.gosbilling.cobros.co.dto;

import java.util.List;

public class PayDTO {
    private String type;
    private String action;
    private List<ParamDTO> params;

    public PayDTO() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public List<ParamDTO> getParams() {
        return params;
    }

    public void setParams(List<ParamDTO> params) {
        this.params = params;
    }

}
