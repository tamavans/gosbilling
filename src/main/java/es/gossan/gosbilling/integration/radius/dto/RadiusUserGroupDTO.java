package es.gossan.gosbilling.integration.radius.dto;

import java.io.Serializable;

public class RadiusUserGroupDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -1396515461996370847L;

    private Long id;
    private String name;

    public RadiusUserGroupDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}