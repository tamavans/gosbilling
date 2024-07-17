package es.gossan.gosbilling.integracion.tvplus.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginTVPlusDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -461927402464299820L;
    /*
     * { "_id": "5a1d4cb89fc07826782b4d84", "carrier": "5a14b01d455a5953cb882987",
     * 
     * "token":
     * "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6IjVhMWQ0Y2I4OWZjMDc4MjY3ODJiNGQ4NCIsImlhdCI6MTUxNDg5MDk2MiwiZXhwIjoxNTE3NDgyOTYyfQ.YBMrgR9gtFGSsXAODF9sevgT7ObksLfL4BHyhJj7MN8",
     * "updated": "2018-01-02T11:02:42.270Z", "created": "2017-11-22T22:23:24.452Z", "agreementCond": true, "channels": [], "favourites": [], "roles":
     * [ "carrier" ], "changePassword": true, "disabled": false }
     */
    @JsonProperty("_id")
    private String id;
    // private CarrierTVPlusDTO carrier;
    private String token;
    private List<String> roles;

    public LoginTVPlusDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // public CarrierTVPlusDTO getCarrier() {
    // return carrier;
    // }

    // public void setCarrier(CarrierTVPlusDTO carrier) {
    // this.carrier = carrier;
    // }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

}
