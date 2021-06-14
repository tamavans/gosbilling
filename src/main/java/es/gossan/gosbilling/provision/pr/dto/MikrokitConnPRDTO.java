package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class MikrokitConnPRDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -8613686571522928566L;

    private String host;
    private Integer connTLS;
    private Integer port;
    private String user;
    private String pass;
    private Integer indAutoConn;

    public MikrokitConnPRDTO() {
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getConnTLS() {
        return connTLS;
    }

    public void setConnTLS(Integer connTLS) {
        this.connTLS = connTLS;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public Integer getIndAutoConn() {
        return indAutoConn;
    }

    public void setIndAutoConn(Integer indAutoConn) {
        this.indAutoConn = indAutoConn;
    }

}
