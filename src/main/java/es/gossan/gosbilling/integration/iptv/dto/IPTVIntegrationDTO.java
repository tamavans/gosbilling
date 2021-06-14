package es.gossan.gosbilling.integration.iptv.dto;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class IPTVIntegrationDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2343170843613239232L;

    private Long userid;
    private String name;
    private String lastName;
    private String username;
    private String pass;
    private String packId;

    private String codAbonado;
    private List<Long> services = null;

    public IPTVIntegrationDTO() {
    }

    public IPTVIntegrationDTO(String abonadoTXTTerminal) {
        this.codAbonado = abonadoTXTTerminal;
    }

    public String getTxtTerminal() {
        return "STB" + (StringUtils.isBlank(username) ? "" : username);
    }

    /**
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * @param name
     *            the name to set
     */
    public final void setName(String name) {
        this.name = name;
    }

    /**
     * @return the lastName
     */
    public final String getLastName() {
        return lastName;
    }

    /**
     * @param lastName
     *            the lastName to set
     */
    public final void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * @return the username
     */
    public final String getUsername() {
        return username;
    }

    /**
     * @param username
     *            the username to set
     */
    public final void setUsername(String username) {
        this.username = username;
    }

    /**
     * @return the pass
     */
    public final String getPass() {
        return pass;
    }

    /**
     * @param pass
     *            the pass to set
     */
    public final void setPass(String pass) {
        this.pass = pass;
    }

    /**
     * @return the packId
     */
    public final String getPackId() {
        return packId;
    }

    /**
     * @param packId
     *            the packId to set
     */
    public final void setPackId(String packId) {
        this.packId = packId;
    }

    /**
     * @return the services
     */
    public final List<Long> getServices() {
        return services;
    }

    /**
     * @param services
     *            the services to set
     */
    public final void setServices(List<Long> services) {
        this.services = services;
    }

    /**
     * @return the userid
     */
    public final Long getUserid() {
        return userid;
    }

    /**
     * @param userid
     *            the userid to set
     */
    public final void setUserid(Long userid) {
        this.userid = userid;
    }

    /**
     * @return the codAbonado
     */
    public final String getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public final void setCodAbonado(String codAbonado) {
        this.codAbonado = codAbonado;
    }

}
