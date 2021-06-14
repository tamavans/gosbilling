package es.gossan.gosbilling.query.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class ActionGEDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = 4077189000843138442L;

    private String url;
    private Integer type;
    private Integer timeout;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

}
