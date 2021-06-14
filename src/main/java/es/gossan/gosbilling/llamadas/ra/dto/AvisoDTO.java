package es.gossan.gosbilling.llamadas.ra.dto;

import java.io.Serializable;

public class AvisoDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -7410317215373437023L;
    private String msg;
    private String url;

    public AvisoDTO() {
    }

    public AvisoDTO(String msg, String url) {
        this.msg = msg;
        this.url = url;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

}
