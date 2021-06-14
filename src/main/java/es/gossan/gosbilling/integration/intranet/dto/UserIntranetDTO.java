package es.gossan.gosbilling.integration.intranet.dto;

import es.gossan.core.dto.BasicDTO;

public class UserIntranetDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 2906897635893036163L;

    private String username;
    private String datasource;

    public UserIntranetDTO() {

    }

    public UserIntranetDTO(String username) {
        this.setUsername(username);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDatasource() {
        return datasource;
    }

    public void setDatasource(String datasource) {
        this.datasource = datasource;
    }
}
