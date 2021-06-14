package es.gossan.gosbilling.integracion.tvplus.dto;

import java.io.Serializable;

public class PlanTVPlusDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 8051813338899365319L;

    // @JsonProperty("_id")
    private String id;
    private String code;
    private String name;
    private String description;

    /*
     * sample: { "_id": "5a152a43d4d5c06145a708f7", "updated": "2017-11-22T07:41:55.555Z", "code": "premium_total", "name": "TV+ Premium Total",
     * "description": "", "__v": 0, "created": "2017-11-22T07:41:55.431Z" }
     */
    public PlanTVPlusDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
