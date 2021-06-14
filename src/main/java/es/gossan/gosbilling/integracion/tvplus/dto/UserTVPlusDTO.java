package es.gossan.gosbilling.integracion.tvplus.dto;

import java.io.Serializable;

public class UserTVPlusDTO extends UserTVPlusAbstractDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6887028957877022147L;

    /**
     * { "username": "string", "name": "string", "email": "string", "password": "string", "DNI": "string", "postcode": "string", "city": "string",
     * "plan": "string", "planExpires": "string", "mobile": "string" }
     */

    private String plan;
    private String carrier;// dominio gossan

    public UserTVPlusDTO() {
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getCarrier() {
        return carrier;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

}
