package es.gossan.gosbilling.integracion.tvplus.dto;

import java.io.Serializable;

public class UserTVPlusReadDTO extends UserTVPlusAbstractDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2420449295321940233L;

    private PlanTVPlusDTO plan;

    public UserTVPlusReadDTO() {
    }

    public PlanTVPlusDTO getPlan() {
        return plan;
    }

    public void setPlan(PlanTVPlusDTO plan) {
        this.plan = plan;
    }

}
