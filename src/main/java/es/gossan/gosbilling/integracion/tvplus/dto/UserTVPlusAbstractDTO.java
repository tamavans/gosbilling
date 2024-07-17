package es.gossan.gosbilling.integracion.tvplus.dto;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserTVPlusAbstractDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6887028957877022147L;

    /**
     * { "username": "string", "name": "string", "email": "string", "password": "string", "DNI": "string", "postcode": "string", "city": "string",
     * "plan": "string", "planExpires": "string", "mobile": "string" }
     */

    @JsonProperty("_id")
    private String id;
    private String username;
    private String name;
    private String email;
    private String password;
    @JsonProperty("DNI")
    private String dni;
    private String postcode;
    private String city;
    private Date planExpires;
    private String mobile;
    private String status;

    public UserTVPlusAbstractDTO() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Date getPlanExpires() {
        return planExpires;
    }

    public void setPlanExpires(Date planExpires) {
        this.planExpires = planExpires;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
